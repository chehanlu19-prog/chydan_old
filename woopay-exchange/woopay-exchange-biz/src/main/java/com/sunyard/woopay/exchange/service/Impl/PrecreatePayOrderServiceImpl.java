package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.entity.VUsrInfo;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @Description 支付订单预创建
 * @Author : zyf
 * @Date : 2021/11/22 15:27
 * @Version : 1.0
 */
@Slf4j
@Service("precreatePayOrderService")
public class PrecreatePayOrderServiceImpl extends AbstractCommonReqService<PrecreatePayOrderReqDto> {


	@Autowired(required = false)
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired(required = false)
	private OrderLogPayMapper orderLogPayMapper;

	@Autowired(required = false)
	private CoreCustomerInfMapper coreCustomerInfMapper;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private RedisServiceImpl redisService;

	@Autowired(required = false)
	private IntoFeign intoFeign;



	@Override
	public void bizValidate(ApiReqDto request, PrecreatePayOrderReqDto reqContentDto, Map<String, Object> context) {
		//校验业务系统信息
		verifySourceId(request.getSourceId(), reqContentDto, context);
		//验证主单请求订单号是否存在
		log.debug("=================》请求订单服务查询主订单信息：【外部订单号：{}】", reqContentDto.getOutOrderId());
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("OutOrderId",reqContentDto.getOutOrderId());
		List<OrderLogPay> orderLogPayList = orderLogPayMapper.selectByMap(map);
		log.debug("=================》收到订单服务返回的订单信息条数：【{}】", orderLogPayList.size());
		//外部订单号已存在
		if (orderLogPayList.size() != 0) {
			throw new OrderPayDealException(OrderPayDealError.OUT_ORDER_ID_IS_REPEAT);
		}
	}

	/**
	 * 业务系统校验
	 *
	 * @param sourceId
	 * @param reqContentDto
	 */
	private void verifySourceId(String sourceId, PrecreatePayOrderReqDto reqContentDto, Map<String, Object> context) {
		//查询并校验商户和客户的进件结果（客户不存在则不校验）
		validateUserAuth(reqContentDto);
		//查询授信额度、可用额度、是否可分期信息
		// TODO: 2021/11/26  
		//去核心查询商户风控（如果客户存在也查询客户风控），商户风控不通过，直接报错
		// TODO: 2021/11/26
	}

	/**
	 * 校验用户号进件状态
	 *
	 * @param reqContentDto
	 */
	private void validateUserAuth(PrecreatePayOrderReqDto reqContentDto) {
		//1. 校验客户进件状态
		if(reqContentDto.getCustomerId() != null){
			validateUserInfo(reqContentDto.getCustomerId(),"C");
		}
		//2. 校验商户进件状态
		validateUserInfo(reqContentDto.getOrderInfoDto().getMerchantId(),"M");
	}

	/**
	 * 调内部系统校验用户进件状态
	 *
	 * @param userId
	 */
	private void validateUserInfo(String userId, String userType) {
//		ResponseDto<VUsrInfo> vUsrInfoResponseDto = intoFeign.queryUserInfo(userId,userType);
		ResponseDto<VUsrInfo> vUsrInfoResponseDto = null;
		if(vUsrInfoResponseDto == null){
			throw new OrderPayDealException(OrderPayDealError.INTO_SERVICE_ERROR);
		}
		if(!vUsrInfoResponseDto.isSuccess()){
			throw new OrderPayDealException(vUsrInfoResponseDto.getSubCode(),vUsrInfoResponseDto.getSubMsg());
		}
		if(!UserApplyEnum.APPLY_SUCCESS.getCode().equals(vUsrInfoResponseDto.getBizContent().getApplyFlag())){
			throw new OrderPayDealException("40001047","用户号为{"+userId+"}，用户类型为{"+userType+"}的进件结果状态异常！,当前状态为：{"+vUsrInfoResponseDto.getBizContent().getApplyFlag()+"}");
		}
	}



	/**
	 * 支付订单预创建主流程
	 */
	@Override
	public ApiRespDto doBiz(ApiReqDto request, PrecreatePayOrderReqDto reqContentDto, Map<String, Object> context) {
		log.info("支付订单预创建业务正在处理==============================================");
		//生成订单信息
		OrderLogPay orderLogPay = getOrderLogPay(reqContentDto);
		log.debug("=================》请求订单服务创建支付订单信息：{}", JSON.toJSON(orderLogPay));
		//订单信息存表
		Integer i = orderLogPayMapper.insert(orderLogPay);
		if(1 != i){
			throw new OrderPayDealException(OrderPayDealError.ORDER_DATA_INSERT_ERROR);
		}
		//token处理
		TokenUserInfo tokenUserInfo = createTokenUserInfo(request, reqContentDto, orderLogPay);
		TokenCreateResult result = tokenService.sign(tokenUserInfo);
		String token = "";
		String bizSysId = request.getSourceId();
		String reqOrdId = reqContentDto.getOutOrderId();
		if (!result.isResult()) {
			log.error("token生成异常！");
			throw new OrderPayDealException(OrderPayDealError.CREATE_TOKEN_ERROR);
		}

		// TODO: 2021/11/25
		//收银台地址，规则还未知，需后续修改
		String cashierUrl = "";   

		//获取token
		token = result.getToken();
		//组装存放tokenInfo信息，以便存放到redis中
		TokenInfo tokenInfo = createTokenInfo(result, tokenUserInfo);
		//将token存放到redis中
		String tokenKey = bizSysId + "|" + reqOrdId;
		redisService.set(tokenKey, tokenInfo, tokenInfo.getActiveTime());
		//创建data信息
		String data = createPrecreateOrderData(orderLogPay,token);
		//拼装收银台地址
		String url = cashierUrl + "?data=" + data;
		//返回成功信息
		PrecreatePayOrderRespDto precreatePayOrderRespDto = new PrecreatePayOrderRespDto();
		precreatePayOrderRespDto.setResult("S");
		precreatePayOrderRespDto.setResultMsg("通过");
		// TODO: 2021/11/25  
		//woopay的APPID，取值方式未定，需后续修改
		precreatePayOrderRespDto.setAppId("");
		precreatePayOrderRespDto.setUrl(url);
		return ApiRespDto.success(ResponseDto.successResp(precreatePayOrderRespDto));
	}

	/**
	 * 组装data信息以及BASE64转码
	 */
	private String createPrecreateOrderData(OrderLogPay orderLogPay,String token) {
		PrecreatePayOrderDataDto precreateOrderDataDto = new PrecreatePayOrderDataDto();
		precreateOrderDataDto.setOrderId(orderLogPay.getOrderId());//平台订单号
		precreateOrderDataDto.setOutOrderId(orderLogPay.getOutOrderId());//外部订单号
		precreateOrderDataDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		precreateOrderDataDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		//授信额度，可用额度，是否可分期，描述
		// TODO: 2021/11/26
		precreateOrderDataDto.setToken(token);//token
		//组装data
		String dataTxt = JSON.toJSONString(precreateOrderDataDto);
		//BASE64转码
		String data = Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
		return data;
	}



	/**
	 * 封装主订单流水
	 *
	 * @param reqContentDto
	 * @return
	 */
	private OrderLogPay getOrderLogPay(PrecreatePayOrderReqDto reqContentDto) {
		OrderLogPay ordLogPay = new OrderLogPay();
		//平台订单号,生成规则没写，需后续补充
		// TODO: 2021/11/25
		ordLogPay.setOrderId("");

		ordLogPay.setOutOrderId(reqContentDto.getOutOrderId());//外部订单号
		ordLogPay.setBizChannel(reqContentDto.getBizChannel());//业务渠道
		ordLogPay.setRequestTime(LocalDateTime.now());//请求时间
		ordLogPay.setBizScenes(reqContentDto.getBizScenes());//支付场景
		ordLogPay.setMerchantId(reqContentDto.getOrderInfoDto().getMerchantId());//商户编号

		//根据商户号查询商户信息
		CoreOrganInfo coreOrganInfo = coreOrganInfoMapper.selectById(reqContentDto.getOrderInfoDto().getMerchantId());
		ordLogPay.setMerchantId(coreOrganInfo.getName());//商户名称
		ordLogPay.setInAcctNo(reqContentDto.getOrderInfoDto().getInAcctNo());//商户收款账簿号

		if(reqContentDto.getCustomerId() != null){
			ordLogPay.setCustomerId(reqContentDto.getCustomerId());//客户编号
			//根据用户号查询客户信息
			CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(reqContentDto.getCustomerId());
			ordLogPay.setCustomerId(customerInf.getCustomerName());//客户名称
		}

		ordLogPay.setSubject(reqContentDto.getScenesInfoDto().getStoreId());//门店编号
		ordLogPay.setSubject(reqContentDto.getScenesInfoDto().getStoreName());//门店名称
		ordLogPay.setSubject(reqContentDto.getOrderInfoDto().getSubject());//订单标题
		ordLogPay.setCurrency("CNY");//币种
		ordLogPay.setOrderSumAmt(reqContentDto.getOrderInfoDto().getSumAmt());//订单总金额

		String overTime = StringUtils.isEmpty(reqContentDto.getOverTime()) ? "30" : reqContentDto.getOverTime();
		Date payEnd = new Date(System.currentTimeMillis() + 1000L * Integer.parseInt(overTime) * 60);
		SimpleDateFormat sdf = new SimpleDateFormat(DateUtils.STYLE_YYYYMMDDHHMMSS_24);
		String payOrderOvertime = sdf.format(payEnd);
		ordLogPay.setPayOrderOvertime(payOrderOvertime);//订单超时时间

		ordLogPay.setDescription(reqContentDto.getOrderInfoDto().getDescription());//商品描述
		ordLogPay.setMerchantRemark(reqContentDto.getMerchantRemark());//商户备用字段
		ordLogPay.setDevcInfo(reqContentDto.getDevcInfo());//ip及其他设备信息
		ordLogPay.setCreatedTime(LocalDateTime.now());//创建时间
		return ordLogPay;
	}

	/**
	 * token的User信息生成
	 */
	private TokenUserInfo createTokenUserInfo(ApiReqDto request, PrecreatePayOrderReqDto reqContentDto, OrderLogPay orderLogPay) {
		TokenUserInfo tokenUserInfo = new TokenUserInfo();
		tokenUserInfo.setBizSysId(request.getSourceId());
		tokenUserInfo.setUserId(reqContentDto.getCustomerId());
		tokenUserInfo.setDeviceIp(reqContentDto.getDevcInfo().toString());
		tokenUserInfo.setCreateTime(DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
		tokenUserInfo.setActiveTime(Integer.parseInt(orderLogPay.getPayOrderOvertime()));
		tokenUserInfo.setOrdLogId(reqContentDto.getOutOrderId());
		tokenUserInfo.setAppType(reqContentDto.getBizScenes());
		tokenUserInfo.setTerminalType(reqContentDto.getBizChannel());
		return tokenUserInfo;
	}


	/**
	 * tokenInfo信息组装
	 */
	private TokenInfo createTokenInfo(TokenCreateResult result, TokenUserInfo tokenUserInfo) {
		TokenInfo tokenInfo = new TokenInfo();
		tokenInfo.setActiveTime(tokenUserInfo.getActiveTime());
		tokenInfo.setExpireTime(result.getTokenInfo().getExpireTime());
		tokenInfo.setBizSysId(tokenUserInfo.getBizSysId());
		tokenInfo.setCreateTime(tokenUserInfo.getCreateTime());
		tokenInfo.setOrdLogId(tokenUserInfo.getOrdLogId());
		tokenInfo.setUserId(tokenUserInfo.getUserId());
		tokenInfo.setToken(result.getToken());
		return tokenInfo;
	}


}
