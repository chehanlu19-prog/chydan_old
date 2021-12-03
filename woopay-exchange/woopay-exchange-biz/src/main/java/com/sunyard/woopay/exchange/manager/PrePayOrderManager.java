
package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CreditQuotaQueryReqDto;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderDataDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderReqDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.service.order.dto.req.OrderInfoDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/3
 */
@Slf4j
@Service
@AllArgsConstructor
public class PrePayOrderManager {

	@Autowired
	private TokenService tokenService;

	@Autowired
	private RedisServiceImpl redisService;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;


	/**
	 * 支付订单预创建
	 */
	public ApiRespDto preOrderCreate(ApiReqDto<PrecreatePayOrderReqDto> reqDto ,PrecreatePayOrderReqDto reqContentDto) {
		//参数校验
		reqContentDto.validateParam();
		//判断外部订单是否重复
		R result = getOrderInfo(reqContentDto);
		if(result.isSuccess()){
			return ApiRespDto.fail("","外部订单号已存在！请勿重复下单！");
		}
		//校验商户进件和授信状态
		R crResult = getUserCreditInfo(reqContentDto.getOrderInfo().getMerchantId(),"M");
		if (crResult.isFail()){
			return ApiRespDto.fail(crResult.getCode()+"",crResult.getMsg());
		}
		CreditQuotaQueryRespDto userCreditDto = (CreditQuotaQueryRespDto)crResult.getData();
		//生成订单信息
		log.info("支付订单预创建业务正在处理!");
		PayOrderCreateReqDto payOrderCreateReqDto = createPayOrder(reqContentDto,userCreditDto);
		R createResult = woopayOrderFeign.payOrderCreate(payOrderCreateReqDto);
		if(createResult.isFail()){
			return ApiRespDto.fail(createResult.getCode()+"",createResult.getMsg());
		}
		//查询订单信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(payOrderCreateReqDto.getOutOrderId());
		R orderQueryResault = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(orderQueryResault.isFail()){
			return ApiRespDto.fail(orderQueryResault.getCode()+"",orderQueryResault.getMsg());
		}
		PayOrderQueryInfoRespDto respDto  = ConvertUtils.convertData(orderQueryResault.getData(),PayOrderQueryInfoRespDto.class);
		log.info("订单查询结果：{}",respDto);
		//token处理
		TokenUserInfo tokenUserInfo = createTokenUserInfo(reqDto, reqContentDto, respDto);
		TokenCreateResult tokenResult = tokenService.sign(tokenUserInfo);
		if (!tokenResult.isResult()) {
			log.error("token生成异常！");
			throw new OrderPayDealException(OrderPayDealError.CREATE_TOKEN_ERROR);
		}
		//TODO 收银台地址，规则还未知，需后续修改
		String cashierUrl = "https://iaopyts12o.feishu.cn/docs/";
		//获取token
		String token = tokenResult.getToken();
		//组装存放tokenInfo信息，以便存放到redis中
		TokenInfo tokenInfo = createTokenInfo(tokenResult, tokenUserInfo);
		//将token存放到redis中
		String tokenKey = reqDto.getSourceId() + "|" + reqContentDto.getOutOrderId();
		redisService.set(tokenKey, tokenInfo, tokenInfo.getActiveTime());
		//创建data信息
		String data = createPrecreateOrderData(respDto,token,userCreditDto);
		//拼装收银台地址
		String url = cashierUrl + "?data=" + data;
		//返回成功信息
		PrecreatePayOrderRespDto precreatePayOrderRespDto = new PrecreatePayOrderRespDto();
		precreatePayOrderRespDto.setResult("S");
		precreatePayOrderRespDto.setResultMsg("通过");
		//TODO woopay的APPID，取值方式未定，需后续修改
		precreatePayOrderRespDto.setAppId("wecat-woopayId");
		precreatePayOrderRespDto.setUrl(url);
		return ApiRespDto.success(ResponseDto.successResp(precreatePayOrderRespDto));
	}

	public R getOrderInfo(PrecreatePayOrderReqDto reqContentDto) {
		//验证主单请求订单号是否存在
		log.info("请求订单服务查询主订单信息：【外部订单号：{}】", reqContentDto.getOutOrderId());
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		return woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
	}

	/**
	 * 组装data信息以及BASE64转码
	 */
	private String createPrecreateOrderData(PayOrderQueryInfoRespDto orderLogPay,String token,CreditQuotaQueryRespDto merchantCreditQuotaQueryRespDto) {
		PrecreatePayOrderDataDto preDataDto = new PrecreatePayOrderDataDto();
		preDataDto.setOrderId(orderLogPay.getOrderId());//平台订单号
		preDataDto.setOutOrderId(orderLogPay.getOutOrderId());//外部订单号
		preDataDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		preDataDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		preDataDto.setDefaultQuota(merchantCreditQuotaQueryRespDto.getDefaultQuota());//授信额度
		preDataDto.setUsableQuota(merchantCreditQuotaQueryRespDto.getUsableQuota());//可用额度
		preDataDto.setCanStage(merchantCreditQuotaQueryRespDto.getCanStage());//是否可分期
		preDataDto.setMsg(merchantCreditQuotaQueryRespDto.getMsg());//描述
		preDataDto.setToken(token);//token
		//组装data
		String dataTxt = JSON.toJSONString(preDataDto);
		//BASE64转码
		return Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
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

	/**
	 * token的User信息生成
	 */
	private TokenUserInfo createTokenUserInfo(ApiReqDto reqDto, PrecreatePayOrderReqDto reqContentDto, PayOrderQueryInfoRespDto orderLogPay) {
		TokenUserInfo tokenUserInfo = new TokenUserInfo();
		tokenUserInfo.setBizSysId(reqDto.getSourceId());
		tokenUserInfo.setUserId(reqContentDto.getCustomerId());
		tokenUserInfo.setDeviceIp(reqContentDto.getDevcInfo().toString());
		tokenUserInfo.setCreateTime(DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
		tokenUserInfo.setActiveTime(60);
		tokenUserInfo.setOrdLogId(reqContentDto.getOutOrderId());
		tokenUserInfo.setAppType(reqContentDto.getBizScenes());
		tokenUserInfo.setTerminalType(reqContentDto.getBizChannel());
		return tokenUserInfo;
	}

	/**
	 * 支付单流水reqdto
	 *
	 * @param reqContentDto
	 * @return
	 */
	private PayOrderCreateReqDto createPayOrder(PrecreatePayOrderReqDto reqContentDto,CreditQuotaQueryRespDto mchCrDto) {
		PayOrderCreateReqDto payOrderCreateReqDto = new PayOrderCreateReqDto();
		BeanUtils.copyProperties(reqContentDto,payOrderCreateReqDto);
		payOrderCreateReqDto.setDevcInfo((Map) reqContentDto.getDevcInfo());//ip及其他设备信息

		//订单信息
		OrderInfoDto orderInfoDto = new OrderInfoDto();
		BeanUtils.copyProperties(reqContentDto.getOrderInfo(),orderInfoDto);
		orderInfoDto.setOrderSumAmt(reqContentDto.getOrderInfo().getSumAmt());//订单总金额
		orderInfoDto.setMerchantName("李宁");//todo 后期需查询并给正确的值
		// TODO: 2021/11/30
		//场景信息
		Map<String,Object> map = new HashMap<>();
		map.put("storeId",reqContentDto.getScenesInfo().getStoreId());
		map.put("storeName",reqContentDto.getScenesInfo().getStoreName());
		payOrderCreateReqDto.setScenesInfo(map);

		//支付类型判断(判断全额还是分期，以及生成分期规则编号和订单应付金额)
		if(reqContentDto.getOrderInfo().getDisableStg() == "1"){
			//禁用分期商品，直接置为全额支付
			payOrderCreateReqDto.setBizType("00");//支付类型
			orderInfoDto.setOrderPayAmt(reqContentDto.getOrderInfo().getSumAmt());//订单应付金额
		}else {
			//去查询平台的默认分期规则
			// TODO: 2021/11/30

			//去计费中心计算该分期规则下，订单的应付金额
			BigDecimal orderPayAmt = new BigDecimal(0);
			// TODO: 2021/11/30

			//判断借款金额和可用额度的大小
			BigDecimal usableQuota = new BigDecimal(mchCrDto.getUsableQuota());
			if(reqContentDto.getOrderInfo().getSumAmt().subtract(orderPayAmt).compareTo(usableQuota) == -1){
				//商户可用额度不足，置为全额支付
				payOrderCreateReqDto.setBizType("00");//支付类型
				orderInfoDto.setOrderPayAmt(reqContentDto.getOrderInfo().getSumAmt());//订单应付金额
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
		log.info("请求订单服务创建支付订单信息：{}", JSON.toJSON(payOrderCreateReqDto));
		return payOrderCreateReqDto;
	}


	/**
	 * 调信贷中心查询用户授信信息
	 * @param userId
	 */
	private R getUserCreditInfo(String userId, String userType) {
		CreditQuotaQueryReqDto creditQuotaQueryReqDto = new CreditQuotaQueryReqDto();
		creditQuotaQueryReqDto.setQueryType(userType);
		creditQuotaQueryReqDto.setUserId(userId);
		ResponseDto responseDto = intoFeign.userCreditQuotaQuery(creditQuotaQueryReqDto);
		log.info("调信贷中心查询用户授信结果：{}", responseDto);
		if(responseDto.isFail()){
			return R.failed(responseDto.getCode(),responseDto.getMsg());
		}
		CreditQuotaQueryRespDto respDto = ConvertUtils.convertData(responseDto.getBizContent(),CreditQuotaQueryRespDto.class);
		return R.ok(respDto);

	}



}

