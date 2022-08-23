package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.common.GoodInfo;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.*;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.OrderInfoRes;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.common.sign.dto.WoopayTokenInfo;
import com.sunyard.woopay.common.sign.service.TokenService;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderDataDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderRespDto;
import com.sunyard.woopay.exchange.dto.order.create.*;
import com.sunyard.woopay.exchange.enums.OrderSourceEnums;
import com.sunyard.woopay.exchange.enums.OrderStageFlagEnum;
import com.sunyard.woopay.exchange.enums.ProductCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/8/23 9:12
 */
@Slf4j
@Service
public class CreateOrderManager {

	/**
	 * 收银台地址
	 */
	@Value("${woopay.cashier.url}")
	private String cashierUrl;

	/**
	 * 收银台
	 */
	@Value("${woopay.appId.applet}")
	private String appId;

	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;

	@Autowired
	private TokenService tokenService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;


	/**
	 * 线上创建订单
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<String> createOrderOnline(ApiReqDto<CreatePayOrderReqDto> reqDto) {

		reqDto.validateParam();

		// 组装参数
		CreateOrderReq createOrderReq = onlineBuildParams(reqDto.getContent());
		log.info("线上创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
		SingleResponse<OrderInfoRes> orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);
		if (!orderResult.isSuccess()) {
			log.info("创建订单失败：{}", JSONUtil.toJsonStr(orderResult));
			return NewApiRespDto.fail(NewResponseDto.failureResp(orderResult.getErrCode(), orderResult.getErrMessage()));
		}

		OrderInfoRes orderResultData = orderResult.getData();
		// 生成token
		WoopayTokenInfo woopayTokenInfo = createTokenUserInfo(reqDto, JSONUtil.toJsonStr(reqDto.getContent().getDevcInfo()), orderResultData.getOrderId());
		String token = tokenService.sign(woopayTokenInfo);
		if (StringUtils.isEmpty(token)) {
			log.error("token生成异常！");
			return NewApiRespDto.fail(NewResponseDto.failureResp("40001015", "token生成异常"));
//            return ApiRespDto.fail("40001015", "token生成异常");
		}
		//创建data信息

		String data = createOrderData(orderResult.getData(), token);
		String url = cashierUrl + "?data=" + data;
		//返回成功信息
		PrecreatePayOrderRespDto precreatePayOrderRespDto = new PrecreatePayOrderRespDto();
		precreatePayOrderRespDto.setResult("S");
		precreatePayOrderRespDto.setResultMsg("通过");
		precreatePayOrderRespDto.setAppId(appId);
		precreatePayOrderRespDto.setUrl(url);

		return NewApiRespDto.success(NewResponseDto.successResp(precreatePayOrderRespDto));
	}


	/**
	 * 线下订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<String> createOrderOffline(ApiReqDto<CreateStaticPayOrderReqDto> reqDto) {

		reqDto.validateParam();

		// 组装参数
		CreateOrderReq createOrderReq = offlineBuildParams(reqDto.getContent());
		log.info("线下创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
		SingleResponse<OrderInfoRes> orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);
		if (!orderResult.isSuccess()) {
			log.info("创建订单失败：{}", JSONUtil.toJsonStr(orderResult));
			return NewApiRespDto.fail(NewResponseDto.failureResp(orderResult.getErrCode(), orderResult.getErrMessage()));
		}

		OrderInfoRes orderResultData = orderResult.getData();
		log.info("响应信息为：{}", JSONUtil.toJsonStr(orderResultData));
		//返回成功信息
		CreateStaticPayOrderRespDto respDto = new CreateStaticPayOrderRespDto();
		respDto.setResult("SUCCESS");
		respDto.setResultMsg("通过");
		respDto.setOrderId(orderResultData.getOrderId());
		return NewApiRespDto.success(NewResponseDto.successResp(respDto));
	}


	/**
	 * 统一创建订单
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<String> createOrderUnifiedorder(ApiReqDto<CreateUnionPayOrderReqDto> reqDto) {

		reqDto.validateParam();

		// 组装参数
		CreateOrderReq createOrderReq = unifiedorderBuildParams(reqDto.getContent());
		log.info("统一创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
		SingleResponse<OrderInfoRes> orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);
		if (!orderResult.isSuccess()) {
			log.info("创建订单失败：{}", JSONUtil.toJsonStr(orderResult));
			return NewApiRespDto.fail(NewResponseDto.failureResp(orderResult.getErrCode(), orderResult.getErrMessage()));
		}

		OrderInfoRes orderResultData = orderResult.getData();
		// 生成token
		WoopayTokenInfo woopayTokenInfo = createTokenUserInfo(reqDto, JSONUtil.toJsonStr(reqDto.getContent().getDevcInfo()), orderResultData.getOrderId());
		String token = tokenService.sign(woopayTokenInfo);
		if (StringUtils.isEmpty(token)) {
			log.error("token生成异常！");
			return NewApiRespDto.fail(NewResponseDto.failureResp("40001015", "token生成异常"));
		}
		//创建data信息
		String data = createOrderData(orderResult.getData(), token);
		String url = cashierUrl + "?data=" + data;
		//返回成功信息
		CreatePayOrderRespDto respDto = new CreatePayOrderRespDto();
		respDto.setResult("SUCCESS");
		respDto.setResultMsg("通过");
		respDto.setAppId(appId);
		respDto.setUrl(url);

		return NewApiRespDto.success(NewResponseDto.successResp(respDto));
	}

	/**
	 * token的User信息生成
	 */
	private WoopayTokenInfo createTokenUserInfo(ApiReqDto reqDto, String devcInfoStr, String orderId) {
		return new WoopayTokenInfo(reqDto.getSourceType(), reqDto.getSourceId(), orderId,
				devcInfoStr, DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
	}

	/**
	 * 创建参数：线上
	 */
	private CreateOrderReq onlineBuildParams(CreatePayOrderReqDto reqDto) {
		CreateOrderReq createOrderReq = new CreateOrderReq();
		OrderInfo orderInfo = new OrderInfo();
		orderInfo.setOutOrderId(reqDto.getOutOrderId());
		String var1 = OrderSourceEnums.getCodeByStr(reqDto.getBizChannel());
		orderInfo.setOrderSource(var1 == null ? OrderSourceEnums.ORDER_WECHAT_APP.getCode() : var1);
		String var2 = ProductCodeEnum.getCodeByStr(reqDto.getBizScenes());
		orderInfo.setProductCode(var2 == null ? ProductCodeEnum.ONLINE.getCode() : var2);
		orderInfo.setSubject(reqDto.getOrderInfo().getSubject());
		orderInfo.setOrderSumAmt(reqDto.getOrderInfo().getSumAmt());
		String var3 = OrderStageFlagEnum.getCodeByStr(reqDto.getOrderInfo().getDisableStg());
		orderInfo.setDisableStg(var3 == null ? OrderStageFlagEnum.FULL_PAY.getCode() : var3);
		orderInfo.setOverTime(reqDto.getOverTime());
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setCustomerId(reqDto.getCustomerId());
		if (reqDto.getMerchantRemark() != null) {
			customerInfo.setUserRemark(JSONObject.parseObject(JSONObject.toJSONString(reqDto.getMerchantRemark())));
		}
		if (!CollectionUtils.isEmpty(reqDto.getGoodInfoList())) {
			List<GoodInfo> list = new ArrayList<>(reqDto.getGoodInfoList().size());
			reqDto.getGoodInfoList().forEach(i -> {
				GoodInfo goodInfo = new GoodInfo();
				BeanUtils.copyProperties(i, goodInfo);
				if (StringUtils.isNotEmpty(i.getGoodPrice())) {
					goodInfo.setGoodPrice(new BigDecimal(i.getGoodPrice()));
				}
				if (StringUtils.isNotEmpty(i.getQuantity())) {
					goodInfo.setQuantity(Integer.valueOf(i.getQuantity()));
				}
				list.add(goodInfo);

			});
			orderInfo.setGoodInfo(list);
		}
		MerchantInfo merchantInfo = new MerchantInfo();
		merchantInfo.setMerchantId(reqDto.getOrderInfo().getMerchantId());
		if (reqDto.getScenesInfo() != null) {
			merchantInfo.setStoreInfo(new StoreInfo(reqDto.getScenesInfo().getStoreId(), reqDto.getScenesInfo().getStoreName()));
		}
		merchantInfo.setReturnUrl(reqDto.getReturnUrl());
		merchantInfo.setCancelUrl(reqDto.getQuitUrl());
		merchantInfo.setNotifyUrl(reqDto.getNotifyUrl());


		return createOrderReq;
	}


	/**
	 * 创建参数：线下
	 */
	private CreateOrderReq offlineBuildParams(CreateStaticPayOrderReqDto reqDto) {
		CreateOrderReq createOrderReq = new CreateOrderReq();
		OrderInfo orderInfo = new OrderInfo();
		orderInfo.setOutOrderId(sequence.nextNo());
		orderInfo.setOrderSource(OrderSourceEnums.ORDER_CHYDAN_APP.getCode());
		orderInfo.setProductCode(ProductCodeEnum.STATIC_CODE.getCode());
		orderInfo.setSubject(reqDto.getOrderInfo().getSubject());
		orderInfo.setOrderSumAmt(reqDto.getOrderInfo().getSumAmt());
		orderInfo.setDisableStg(OrderStageFlagEnum.FULL_PAY.getCode());
		if (reqDto.getExtendParams() != null) {
			orderInfo.setExtendParams(JSONObject.parseObject(JSONObject.toJSONString(reqDto.getExtendParams())));
		}
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setCustomerId(reqDto.getCustomerId());
		if (reqDto.getMerchantRemark() != null) {
			customerInfo.setUserRemark(JSONObject.parseObject(JSONObject.toJSONString(reqDto.getMerchantRemark())));
		}

		if (!CollectionUtils.isEmpty(reqDto.getGoodInfoList())) {
			List<GoodInfo> list = new ArrayList<>(reqDto.getGoodInfoList().size());
			reqDto.getGoodInfoList().forEach(i -> {
				GoodInfo goodInfo = new GoodInfo();
				BeanUtils.copyProperties(i, goodInfo);
				if (StringUtils.isNotEmpty(i.getGoodPrice())) {
					goodInfo.setGoodPrice(new BigDecimal(i.getGoodPrice()));
				}
				if (StringUtils.isNotEmpty(i.getQuantity())) {
					goodInfo.setQuantity(Integer.valueOf(i.getQuantity()));
				}
				list.add(goodInfo);

			});
			orderInfo.setGoodInfo(list);
		}
		MerchantInfo merchantInfo = new MerchantInfo();
		merchantInfo.setMerchantId(reqDto.getOrderInfo().getMerchantId());
		if (reqDto.getScenesInfo() != null) {
			merchantInfo.setStoreInfo(new StoreInfo(reqDto.getScenesInfo().getStoreId(), reqDto.getScenesInfo().getStoreName()));
		}
		return createOrderReq;
	}

	/**
	 * 创建参数：统一
	 */
	private CreateOrderReq unifiedorderBuildParams(CreateUnionPayOrderReqDto reqDto) {
		CreateOrderReq createOrderReq = new CreateOrderReq();
		OrderInfo orderInfo = new OrderInfo();
		orderInfo.setOutOrderId(reqDto.getOrderInfo().getOutOrderId());
		String var1 = OrderSourceEnums.getCodeByStr(reqDto.getBizChannel());
		orderInfo.setOrderSource(var1 == null ? OrderSourceEnums.ORDER_WECHAT_APP.getCode() : var1);
		String var2 = ProductCodeEnum.getCodeByStr(reqDto.getBizCode());
		orderInfo.setProductCode(var2 == null ? ProductCodeEnum.ONLINE.getCode() : var2);
		orderInfo.setSubject(reqDto.getOrderInfo().getSubject());
		orderInfo.setOrderSumAmt(reqDto.getOrderInfo().getSumAmt());
		orderInfo.setDisableStg(OrderStageFlagEnum.FULL_PAY.getCode());
		orderInfo.setOverTime(reqDto.getOverTime());
		if (reqDto.getExtendParams() != null) {
			orderInfo.setExtendParams(JSONObject.parseObject(JSONObject.toJSONString(reqDto.getExtendParams())));
		}
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setCustomerId(reqDto.getCustomerId());
		if (reqDto.getMerchantRemark() != null) {
			customerInfo.setUserRemark(JSONObject.parseObject(JSONObject.toJSONString(reqDto.getMerchantRemark())));
		}

		if (!CollectionUtils.isEmpty(reqDto.getGoodInfoList())) {
			List<GoodInfo> list = new ArrayList<>(reqDto.getGoodInfoList().size());
			reqDto.getGoodInfoList().forEach(i -> {
				GoodInfo goodInfo = new GoodInfo();
				BeanUtils.copyProperties(i, goodInfo);
				if (StringUtils.isNotEmpty(i.getGoodPrice())) {
					goodInfo.setGoodPrice(new BigDecimal(i.getGoodPrice()));
				}
				if (StringUtils.isNotEmpty(i.getQuantity())) {
					goodInfo.setQuantity(Integer.valueOf(i.getQuantity()));
				}
				list.add(goodInfo);
			});
			orderInfo.setGoodInfo(list);
		}
		MerchantInfo merchantInfo = new MerchantInfo();
		merchantInfo.setMerchantId(reqDto.getOrderInfo().getMerchantId());
		if (reqDto.getScenesInfo() != null) {
			merchantInfo.setStoreInfo(new StoreInfo(reqDto.getScenesInfo().getStoreId(), reqDto.getScenesInfo().getStoreName()));
		}
		merchantInfo.setReturnUrl(reqDto.getReturnUrl());
		merchantInfo.setCancelUrl(reqDto.getQuitUrl());
		merchantInfo.setNotifyUrl(reqDto.getNotifyUrl());


		return createOrderReq;
	}


	/**
	 * 组装data信息以及BASE64转码
	 */
	private String createOrderData(OrderInfoRes orderInfoRes, String token) {
		CreatePayOrderDataDto preDataDto = new CreatePayOrderDataDto();
		preDataDto.setOrderId(orderInfoRes.getOrderId());
		preDataDto.setOutOrderId(orderInfoRes.getOutOrderId());
		preDataDto.setMerchantId(orderInfoRes.getMerchantId());
		preDataDto.setMerchantName(orderInfoRes.getMerchantName());
		preDataDto.setGalleryId(orderInfoRes.getGalleryId());
		preDataDto.setDefaultQuota(orderInfoRes.getDefaultQuota());
		preDataDto.setUsableQuota(orderInfoRes.getUsableQuota());
		//是否可分期
		if ("0".equals(orderInfoRes.getCanStage())) {
			preDataDto.setCanStage("Y");
		} else {
			preDataDto.setCanStage("N");
		}
		preDataDto.setMsg(orderInfoRes.getMsg());
		preDataDto.setToken(token);//token
		//log.info("preDataDto:{}",preDataDto);
		//组装data
		String dataTxt = JSON.toJSONString(preDataDto);
		//BASE64转码
		return Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
	}
}
