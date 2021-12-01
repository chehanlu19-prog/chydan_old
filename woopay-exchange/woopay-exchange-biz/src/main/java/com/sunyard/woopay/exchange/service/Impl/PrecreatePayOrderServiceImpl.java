package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CreditQuotaQueryReqDto;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderDataDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderReqDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.OrderInfoDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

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
	private CoreCustomerInfMapper coreCustomerInfMapper;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private RedisServiceImpl redisService;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;




	@Override
	public void bizValidate(ApiReqDto request, PrecreatePayOrderReqDto reqContentDto, Map<String, Object> context) {
		//验证主单请求订单号是否存在
		log.debug("=================》请求订单服务查询主订单信息：【外部订单号：{}】", reqContentDto.getOutOrderId());
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		if(r == null ){
			//查询失败
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		if(r.getCode() == 0){
			//外部订单号已存在
			throw new OrderPayDealException(OrderPayDealError.OUT_ORDER_ID_IS_REPEAT);
		}
	}


	/**
	 * 支付订单预创建主流程
	 */
	@Override
	public ApiRespDto doBiz(ApiReqDto request, PrecreatePayOrderReqDto reqContentDto, Map<String, Object> context) {
		//校验商户进件和授信状态
		CreditQuotaQueryRespDto merchantCreditQuotaQueryRespDto = validateUserInfo(reqContentDto.getOrderInfoDto().getMerchantId(),"M");
		//生成订单信息
		log.info("支付订单预创建业务正在处理==============================================");
		PayOrderCreateReqDto payOrderCreateReqDto = getPayOrderCreateReqDto(reqContentDto,merchantCreditQuotaQueryRespDto);
		log.debug("=================》请求订单服务创建支付订单信息：{}", JSON.toJSON(payOrderCreateReqDto));
		//订单信息存表
		R r = woopayOrderFeign.payOrderCreate(payOrderCreateReqDto);
		if(r == null || r.getCode() != 1){
			throw new OrderPayDealException(OrderPayDealError.ORDER_DATA_INSERT_ERROR);
		}
		//查询存入表中的订单信息
		OrderLogPay orderLogPay = null;
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(payOrderCreateReqDto.getOutOrderId());
		R orderQuery = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		if(r == null || orderQuery.getCode() != 1){
			throw new OrderPayDealException(OrderPayDealError.ORDER_DATA_INSERT_ERROR);
		}else {
			orderLogPay = (OrderLogPay) r.getData();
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
		String data = createPrecreateOrderData(orderLogPay,token,merchantCreditQuotaQueryRespDto);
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
	 * 调内部系统校验用户进件信息
	 *
	 * @param userId
	 */
	private CreditQuotaQueryRespDto validateUserInfo(String userId, String userType) {
		CreditQuotaQueryReqDto creditQuotaQueryReqDto = new CreditQuotaQueryReqDto();
		creditQuotaQueryReqDto.setQueryType(userType);
		creditQuotaQueryReqDto.setUserId(userId);
		ResponseDto<CreditQuotaQueryRespDto> responseDto = intoFeign.userCreditQuotaQuery(creditQuotaQueryReqDto);
		CreditQuotaQueryRespDto creditQuotaQueryRespDto = responseDto.getBizContent();
		if(creditQuotaQueryRespDto == null){
			//没有额度信息返回，当作没有进件
			throw new OrderPayDealException("40001047","用户号为{"+userId+"}，用户类型为{"+userType+"}的用户未进件！");
		}
		return creditQuotaQueryRespDto;
	}

	/**
	 * 组装data信息以及BASE64转码
	 */
	private String createPrecreateOrderData(OrderLogPay orderLogPay,String token,CreditQuotaQueryRespDto merchantCreditQuotaQueryRespDto) {
		PrecreatePayOrderDataDto precreateOrderDataDto = new PrecreatePayOrderDataDto();
		precreateOrderDataDto.setOrderId(orderLogPay.getOrderId());//平台订单号
		precreateOrderDataDto.setOutOrderId(orderLogPay.getOutOrderId());//外部订单号
		precreateOrderDataDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		precreateOrderDataDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		precreateOrderDataDto.setDefaultQuota(merchantCreditQuotaQueryRespDto.getDefaultQuota());//授信额度
		precreateOrderDataDto.setUsableQuota(merchantCreditQuotaQueryRespDto.getUsableQuota());//可用额度
		precreateOrderDataDto.setCanStage(merchantCreditQuotaQueryRespDto.getCanStage());//是否可分期
		precreateOrderDataDto.setMsg(merchantCreditQuotaQueryRespDto.getMsg());//描述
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
	private PayOrderCreateReqDto getPayOrderCreateReqDto(PrecreatePayOrderReqDto reqContentDto,CreditQuotaQueryRespDto merchantCreditQuotaQueryRespDto) {
		PayOrderCreateReqDto payOrderCreateReqDto = new PayOrderCreateReqDto();
		payOrderCreateReqDto.setOutOrderId(reqContentDto.getOutOrderId());//外部订单号
		payOrderCreateReqDto.setBizChannel(reqContentDto.getBizChannel());//业务渠道
		payOrderCreateReqDto.setBizScenes(reqContentDto.getBizScenes());//支付场景
		payOrderCreateReqDto.setReturnUrl(reqContentDto.getReturnUrl());//返回地址
		payOrderCreateReqDto.setQuitUrl(reqContentDto.getQuitUrl());//中断地址
		payOrderCreateReqDto.setNotifyUrl(reqContentDto.getNotifyUrl());//通知地址
		payOrderCreateReqDto.setOverTime(reqContentDto.getOverTime());//支付超时时间
		if(reqContentDto.getCustomerId() != null){
			payOrderCreateReqDto.setCustomerId(reqContentDto.getCustomerId());//客户编号
			//根据客户号查询客户名称
			CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(reqContentDto.getCustomerId());
			payOrderCreateReqDto.setCustomerId(customerInf.getCustomerName());//客户名称
		}
		payOrderCreateReqDto.setDevcInfo((Map) reqContentDto.getDevcInfo());//ip及其他设备信息

		//订单信息
		OrderInfoDto orderInfoDto = new OrderInfoDto();
		orderInfoDto.setSubject(reqContentDto.getOrderInfoDto().getSubject());//订单标题
		orderInfoDto.setMerchantId(reqContentDto.getOrderInfoDto().getMerchantId());//商户编号
		orderInfoDto.setMerchantName(reqContentDto.getOrderInfoDto().getMerchantId());//商户编号
		//根据商户号查询商户名称
		CoreOrganInfo coreOrganInfo = coreOrganInfoMapper.selectById(reqContentDto.getOrderInfoDto().getMerchantId());
		orderInfoDto.setMerchantName(coreOrganInfo.getName());//商户名称
		orderInfoDto.setOrderSumAmt(reqContentDto.getOrderInfoDto().getSumAmt());//订单总金额
		orderInfoDto.setInAcctNo(reqContentDto.getOrderInfoDto().getInAcctNo());//商户收款账簿号
		orderInfoDto.setDescription("");//商品描述--由于表结构变更，需修改
		// TODO: 2021/11/30

		//场景信息
		payOrderCreateReqDto.setScenesInfo((Map) reqContentDto.getScenesInfoDto());

		//支付类型判断(判断全额还是分期，以及生成分期规则编号和订单应付金额)
		if(reqContentDto.getOrderInfoDto().getDisableStg() == "1"){
			//禁用分期商品，直接置为全额支付
			payOrderCreateReqDto.setBizType("00");//支付类型
			orderInfoDto.setOrderPayAmt(reqContentDto.getOrderInfoDto().getSumAmt());//订单应付金额
		}else {
			//去查询平台的默认分期规则
			// TODO: 2021/11/30

			//去计费中心计算该分期规则下，订单的应付金额
			BigDecimal orderPayAmt = new BigDecimal(0);
			// TODO: 2021/11/30

			//判断借款金额和可用额度的大小
			BigDecimal usableQuota = new BigDecimal(merchantCreditQuotaQueryRespDto.getUsableQuota());
			if(reqContentDto.getOrderInfoDto().getSumAmt().subtract(orderPayAmt).compareTo(usableQuota) == -1){
				//商户可用额度不足，置为全额支付
				payOrderCreateReqDto.setBizType("00");//支付类型
				orderInfoDto.setOrderPayAmt(reqContentDto.getOrderInfoDto().getSumAmt());//订单应付金额
			}else {
				//商户可用额度充足，置为分期支付
				payOrderCreateReqDto.setBizType("01");//支付类型
				//payOrderCreateReqDto.setRuleId("");//分期规则编号
				// TODO: 2021/11/30
				orderInfoDto.setOrderPayAmt(new BigDecimal(0));//订单应付金额
			}
		}
		payOrderCreateReqDto.setOrderInfo(orderInfoDto);
		payOrderCreateReqDto.setMerchantRemark(reqContentDto.getMerchantRemark());
		return payOrderCreateReqDto;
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
