package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.entity.VUsrInfo;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.order.dto.PayOrderRespDto;
import com.sunyard.woopay.service.order.dto.PublicOrderDto;
import com.sunyard.woopay.service.order.entity.OrderLogPay;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.OrdLog;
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


	@Autowired
	private WoopayOrderFeign orderServiceFeign;      //调用订单中心存表和更新内容

	@Autowired
	private TokenService tokenService;

	@Autowired
	private RedisServiceImpl redisService;

	@Autowired
	private TxnBaseFeign txnBaseFeign;       //商户支付权限检查

	@Autowired
	private IntoFeign intoFeign;    //调用用户进件状态查询



	@Override
	public void bizValidate(ApiReqDto request, PrecreatePayOrderReqDto reqContentDto, Map<String, Object> context) {
		//校验业务系统信息
		verifySourceId(request.getSourceId(), reqContentDto, context);
		//验证主单请求订单号是否存在
		log.debug("=================》请求订单服务查询主订单信息：【请求源编号：{},外部订单号：{}】", request.getSourceId(), reqContentDto.getOutOrderId());
		ResponseDto<OrdLog> responseDto =
				orderServiceFeign.findOneByReq(request.getSourceId(), reqContentDto.getOutOrderId());
		log.debug("=================》收到订单服务返回的主订单信息：【{}】", JSON.toJSON(responseDto));
		if (responseDto == null) {
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		OrdLog ordLog = responseDto.getBizContent();
		//订单号已存在
		if (null != ordLog) {
			throw new OrderPayDealException(OrderPayDealError.OUT_ORDER_ID_IS_REPEAT);
		}
		//支付方式权限检查，内部接口未定，需后续修改
	}

	/**
	 * 业务系统校验
	 *
	 * @param sourceId
	 * @param reqContentDto
	 */
	private void verifySourceId(String sourceId, PrecreatePayOrderReqDto reqContentDto, Map<String, Object> context) {
		//根据sourceId查询请求源的状态，内部接口未定，需后续修改
		R result = txnBaseFeign.searchBizSysInfo(sourceId);
		if (result.getData() == null) {
			throw new OrderPayDealException(OrderPayDealError.SOURCE_Id_NO_ERROR);
		}
		//后续sourceId的状态检查，内部接口未定，需后续修改

		//查询并校验商户和客户的进件结果（客户不存在则不校验）
		validateUserAuth(reqContentDto);

		//查询商户名称、授信额度、可用额度、是否可分期信息

		//去核心查询商户风控（如果客户存在也查询客户风控），商户风控不通过，直接报错
	}

	/**
	 * 校验用户号进件状态
	 *
	 * @param reqContentDto
	 */
	private void validateUserAuth(PrecreatePayOrderReqDto reqContentDto) {
		//1. 校验客户信息，校验信息是否异常以及是否进件，内部接口未定，需后续处理
		if(reqContentDto.getCustomerId() != null){
			validateUserInfo(reqContentDto.getCustomerId(),"C");
		}

		//2. 校验商户信息，校验信息是否异常以及是否进件，内部接口未定，需后续处理
		validateUserInfo(reqContentDto.getOrderInfoDto().getMerchantId(),"M");

	}

	/**
	 * 调内部系统校验用户进件状态
	 *
	 * @param userId
	 */
	private void validateUserInfo(String userId, String userType) {
		ResponseDto<VUsrInfo> vUsrInfoResponseDto = intoFeign.queryUserInfo(userId,userType);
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
		//封装请求参数
		PublicOrderDto publicOrderDto = createReqDto(request, reqContentDto);
		//调用订单服务下单,订单服务下单这块还没开发，需后续修改
		log.debug("=================》请求订单服务创建支付订单信息：{}", JSON.toJSON(publicOrderDto));
		ResponseDto<PayOrderRespDto> response = orderServiceFeign.createOrder(publicOrderDto);
		log.debug("=================》收到订单服务的响应信息：{}", JSON.toJSON(response));
		if (!response.isSuccess()) {
			//封装失败结果
			throw new OrderPayDealException(response.getSubCode(), response.getSubMsg());
		}

		//token处理
		TokenUserInfo tokenUserInfo = createTokenUserInfo(request, reqContentDto, publicOrderDto);
		TokenCreateResult result = tokenService.sign(tokenUserInfo);
		String token = "";
		String bizSysId = request.getSourceId();
		String reqOrdId = reqContentDto.getOutOrderId();
		if (!result.isResult()) {
			log.error("token生成异常！");
			throw new OrderPayDealException(OrderPayDealError.CREATE_TOKEN_ERROR);
		}

		String cashierUrl = "";   //收银台地址，规则还未知，需后续修改

		//获取token
		token = result.getToken();
		//组装存放tokenInfo信息，以便存放到redis中
		TokenInfo tokenInfo = createTokenInfo(result, tokenUserInfo);
		//将token存放到redis中
		String tokenKey = bizSysId + "|" + reqOrdId;
		redisService.set(tokenKey, tokenInfo, tokenInfo.getActiveTime());
		//创建data信息
		String data = createPrecreateOrderData(response,reqContentDto,token);
		//返回成功拼装收银台地址
		String url = cashierUrl + "?data=" + data;
		PayOrderRespDto payOrderRespDto = response.getBizContent();
		payOrderRespDto.setCashierUrl(url);
		response.setBizContent(payOrderRespDto);
		return ApiRespDto.success(response);
	}

	/**
	 * 组装data信息以及BASE64转码
	 */
	private String createPrecreateOrderData(ResponseDto<PayOrderRespDto> response, PrecreatePayOrderReqDto reqContentDto,String token) {
		PrecreatePayOrderDataDto precreateOrderDataDto = new PrecreatePayOrderDataDto();
		precreateOrderDataDto.setOrderId(response.getBizContent().getPayOrdId());//平台订单号
		precreateOrderDataDto.setOutOrderId(reqContentDto.getOutOrderId());//外部订单号
		precreateOrderDataDto.setMerchantId(reqContentDto.getOrderInfoDto().getMerchantId());//商户编号
		//商户名称，授信额度，可用额度，是否可分期，描述
		precreateOrderDataDto.setToken(token);//token
		//组装data
		String dataTxt = JSON.toJSONString(precreateOrderDataDto);
		//BASE64转码
		String data = Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
		return data;
	}


	/**
	 * 封装内部服务请求参数
	 *
	 * @param request
	 * @param reqContentDto
	 */
	private PublicOrderDto createReqDto(ApiReqDto request, PrecreatePayOrderReqDto reqContentDto) {
		PublicOrderDto publicOrderDto = new PublicOrderDto();
		String payOrderOvertime = getPayEndTime(StringUtils.isEmpty(reqContentDto.getOverTime()) ? "30" : reqContentDto.getOverTime());
		OrderLogPay orderLogPay = getOrderLogPay(reqContentDto, payOrderOvertime);
		//订单中心的封装代码还没写，需后续修改
		return publicOrderDto;
	}

	/**
	 * 获取订单超时时间
	 *
	 * @param overTime
	 * @return
	 */
	private String getPayEndTime(String overTime) {
		Date payEnd = new Date(System.currentTimeMillis() + 1000L * Integer.parseInt(overTime) * 60);
		SimpleDateFormat sdf = new SimpleDateFormat(DateUtils.STYLE_YYYYMMDDHHMMSS_24);
		return sdf.format(payEnd);
	}

	/**
	 * 封装主订单流水
	 *
	 * @param reqContentDto
	 * @return
	 */
	private OrderLogPay getOrderLogPay(PrecreatePayOrderReqDto reqContentDto, String payOrderOvertime) {
		OrderLogPay ordLogpay = new OrderLogPay();
		ordLogpay.setOutOrderId(reqContentDto.getOutOrderId());//外部订单号
		ordLogpay.setBizChannel(reqContentDto.getBizChannel());//业务渠道
		ordLogpay.setRequestTime(LocalDateTime.now());//请求时间
		ordLogpay.setBizScenes(reqContentDto.getBizScenes());//支付场景
		ordLogpay.setMerchantId(reqContentDto.getOrderInfoDto().getMerchantId());//商户编号
		ordLogpay.setCustomerId(reqContentDto.getCustomerId());//客户编号
		ordLogpay.setSubject(reqContentDto.getScenesInfoDto().getStoreId());//门店编号
		ordLogpay.setSubject(reqContentDto.getScenesInfoDto().getStoreName());//门店名称
		ordLogpay.setSubject(reqContentDto.getOrderInfoDto().getSubject());//订单标题
		ordLogpay.setCurrency("CNY");//币种
		ordLogpay.setOrderSumAmt(reqContentDto.getOrderInfoDto().getSumAmt());//订单总金额
		ordLogpay.setPayOrderOvertime(payOrderOvertime);//订单超时时间
		ordLogpay.setDescription(reqContentDto.getOrderInfoDto().getDescription());//商品描述
		ordLogpay.setMerchantRemark(reqContentDto.getMerchantRemark());//商户备用字段
		ordLogpay.setDevcInfo(reqContentDto.getDevcInfo());//ip及其他设备信息
		ordLogpay.setCreatedTime(LocalDateTime.now());//创建时间
		return ordLogpay;
	}

	/**
	 * token的User信息生成,用于生成token的用户信息没改，需后续修改
	 */
	private TokenUserInfo createTokenUserInfo(ApiReqDto request, PrecreatePayOrderReqDto reqContentDto, PublicOrderDto publicOrderDto) {
		TokenUserInfo tokenUserInfo = new TokenUserInfo();
		tokenUserInfo.setBizSysId(request.getSourceId());
		tokenUserInfo.setUserId(reqContentDto.getCustomerId());
		tokenUserInfo.setDeviceIp(reqContentDto.getDevcInfo());
		tokenUserInfo.setCreateTime(DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
		tokenUserInfo.setActiveTime(Integer.parseInt(publicOrderDto.getOrdLog().getOverTime()));
		tokenUserInfo.setOrdLogId(reqContentDto.getOutOrderId());
		tokenUserInfo.setAppType(reqContentDto.getBizScenes());
		tokenUserInfo.setTerminalType(reqContentDto.getBizChannel());
		return tokenUserInfo;
	}


	/**
	 * tokenInfo信息组装,tokenInfo信息内容没改，需后续修改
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
