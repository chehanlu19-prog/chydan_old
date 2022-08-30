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
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.common.sign.dto.WoopayTokenInfo;
import com.sunyard.woopay.common.sign.service.TokenService;
import com.sunyard.woopay.exchange.dto.order.create.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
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
	public NewApiRespDto<String> createOrderOnline(NewApiReqDto<CreatePayOrderReqDto> reqDto) {

		reqDto.validateParam();

		// 组装参数
		CreateOrderReq createOrderReq = onlineBuildParams(reqDto);
		log.info("线上创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
		SingleResponse<OrderInfoRes> orderResult = null;
		try {
			orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);

		} catch (Exception e) {
			log.info("创建订单异常：{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));

		}
		if (orderResult == null) {
			log.info("创建订单失败：调用order模块失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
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
		CreatePayOrderRespDto orderRespDto = new CreatePayOrderRespDto();
		orderRespDto.setResult("S");
		orderRespDto.setResultMsg("通过");
		orderRespDto.setAppId(appId);
		orderRespDto.setUrl(url);

		return NewApiRespDto.success(NewResponseDto.successResp(orderRespDto));
	}


	/**
	 * 线下订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<String> createOrderOffline(NewApiReqDto<CreateStaticPayOrderReqDto> reqDto) {

		reqDto.validateParam();

		// 组装参数
		CreateOrderReq createOrderReq = offlineBuildParams(reqDto);
		log.info("线下创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
		SingleResponse<OrderInfoRes> orderResult = null;
		try {
			orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);

		} catch (Exception e) {
			log.info("线下创建订单失败：{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (orderResult == null) {
			log.info("线下创建订单失败：调用order模块失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (!orderResult.isSuccess()) {
			log.info("线下创建订单失败：{}", JSONUtil.toJsonStr(orderResult));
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
	public NewApiRespDto<String> createOrderUnifiedOrder(NewApiReqDto<CreateUnionPayOrderReqDto> reqDto) {

		reqDto.validateParam();

		// 组装参数
		CreateOrderReq createOrderReq = unifiedOrderBuildParams(reqDto);
		log.info("统一创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
		SingleResponse<OrderInfoRes> orderResult = null;
		try {
			orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);

		} catch (Exception e) {
			log.info("统一创建订单失败：{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (orderResult == null) {
			log.info("统一创建订单失败：调用order模块失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (!orderResult.isSuccess()) {
			log.info("统一创建订单失败：{}", JSONUtil.toJsonStr(orderResult));
			return NewApiRespDto.fail(NewResponseDto.failureResp(orderResult.getErrCode(), orderResult.getErrMessage()));
		}

		OrderInfoRes orderResultData = orderResult.getData();
		log.info("订单信息为：【{}】", JSONUtil.toJsonStr(orderResultData));

		// 生成token
		WoopayTokenInfo woopayTokenInfo = createTokenUserInfo(reqDto, "", orderResultData.getOrderId());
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
	private WoopayTokenInfo createTokenUserInfo(NewApiReqDto reqDto, String devcInfoStr, String orderId) {
		return new WoopayTokenInfo(reqDto.getSourceType(), reqDto.getSourceId(), orderId,
				devcInfoStr, DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
	}

	/**
	 * 创建参数：线上
	 */
	private CreateOrderReq onlineBuildParams(NewApiReqDto<CreatePayOrderReqDto> reqDto) {
		CreatePayOrderReqDto orderReqDto = reqDto.getContent();
		CreateOrderReq createOrderReq = new CreateOrderReq();
		OrderInfo orderInfo = new OrderInfo();
		orderInfo.setOutOrderId(orderReqDto.getOutOrderId());
		orderInfo.setSourceType(reqDto.getSourceType());
		orderInfo.setSourceId(reqDto.getSourceId());
		String var1 = OrderSourceEnums.transCodeByStr(orderReqDto.getBizChannel());
		orderInfo.setOrderSource(var1 == null ? OrderSourceEnums.ORDER_WECHAT_APP.getCode() : var1);
		String var2 = ProductCodeEnum.transCodeByStr(orderReqDto.getBizScenes());
		orderInfo.setProductCode(var2 == null ? ProductCodeEnum.ONLINE.getCode() : var2);
		orderInfo.setSubject(orderReqDto.getOrderInfo().getSubject());
		orderInfo.setOrderSumAmt(orderReqDto.getOrderInfo().getSumAmt());
		String var3 = OrderStageFlagEnum.getCodeByStr(orderReqDto.getOrderInfo().getDisableStg());
		orderInfo.setDisableStg(orderReqDto.getOrderInfo().getDisableStg());
		orderInfo.setOrderType(var3);
		orderInfo.setOverTime(orderReqDto.getOverTime());
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setCustomerId(orderReqDto.getCustomerId());
		if (orderReqDto.getMerchantRemark() != null) {
			customerInfo.setUserRemark(JSONObject.parseObject(JSONObject.toJSONString(orderReqDto.getMerchantRemark())));
		}
		if (!CollectionUtils.isEmpty(orderReqDto.getGoodInfoList())) {
			List<GoodInfo> list = new ArrayList<>(orderReqDto.getGoodInfoList().size());
			orderReqDto.getGoodInfoList().forEach(i -> {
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
		merchantInfo.setMerchantId(orderReqDto.getOrderInfo().getMerchantId());
		if (orderReqDto.getScenesInfo() != null) {
			merchantInfo.setStoreInfo(new StoreInfo(orderReqDto.getScenesInfo().getStoreId(), orderReqDto.getScenesInfo().getStoreName()));
		}
		merchantInfo.setReturnUrl(orderReqDto.getReturnUrl());
		merchantInfo.setCancelUrl(orderReqDto.getQuitUrl());
		merchantInfo.setNotifyUrl(orderReqDto.getNotifyUrl());

		createOrderReq.setOrderInfo(orderInfo);
		createOrderReq.setMerchantInfo(merchantInfo);
		createOrderReq.setCustomerInfo(customerInfo);
		return createOrderReq;
	}


	/**
	 * 创建参数：线下
	 */
	private CreateOrderReq offlineBuildParams(NewApiReqDto<CreateStaticPayOrderReqDto> reqDto) {
		CreateStaticPayOrderReqDto orderReqDto = reqDto.getContent();
		CreateOrderReq createOrderReq = new CreateOrderReq();
		OrderInfo orderInfo = new OrderInfo();
		String outOrderId = orderReqDto.getOutOrderId();
		if (StringUtils.isEmpty(outOrderId)) {
			outOrderId = sequence.nextNo();
		}
		orderInfo.setOutOrderId(outOrderId);
		orderInfo.setSourceType(reqDto.getSourceType());
		orderInfo.setSourceId(reqDto.getSourceId());
		orderInfo.setOrderSource(OrderSourceEnums.ORDER_CHYDAN_APP.getCode());
		orderInfo.setProductCode(ProductCodeEnum.STATIC_CODE.getCode());
		orderInfo.setSubject(orderReqDto.getOrderInfo().getSubject());
		orderInfo.setOrderSumAmt(orderReqDto.getOrderInfo().getSumAmt());
		orderInfo.setOrderType(OrderStageFlagEnum.CHYDAN_PAY.getCode());
		orderInfo.setDisableStg(OrderStageFlagEnum.CHYDAN_PAY.getOldCode());
		if (orderReqDto.getExtendParams() != null) {
			orderInfo.setExtendParams(JSONObject.parseObject(JSONObject.toJSONString(orderReqDto.getExtendParams())));
		}
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setCustomerId(orderReqDto.getCustomerId());
		if (orderReqDto.getMerchantRemark() != null) {
			customerInfo.setUserRemark(JSONObject.parseObject(JSONObject.toJSONString(orderReqDto.getMerchantRemark())));
		}

		if (!CollectionUtils.isEmpty(orderReqDto.getGoodInfoList())) {
			List<GoodInfo> list = new ArrayList<>(orderReqDto.getGoodInfoList().size());
			orderReqDto.getGoodInfoList().forEach(i -> {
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
		merchantInfo.setMerchantId(orderReqDto.getOrderInfo().getMerchantId());
		if (orderReqDto.getScenesInfo() != null) {
			merchantInfo.setStoreInfo(new StoreInfo(orderReqDto.getScenesInfo().getStoreId(), orderReqDto.getScenesInfo().getStoreName()));
		}
		createOrderReq.setOrderInfo(orderInfo);
		createOrderReq.setCustomerInfo(customerInfo);
		createOrderReq.setMerchantInfo(merchantInfo);
		return createOrderReq;
	}

	/**
	 * 创建参数：统一
	 */
	private CreateOrderReq unifiedOrderBuildParams(NewApiReqDto<CreateUnionPayOrderReqDto> reqDto) {
		CreateUnionPayOrderReqDto orderReqDto = reqDto.getContent();
		CreateOrderReq createOrderReq = new CreateOrderReq();
		OrderInfo orderInfo = new OrderInfo();
		orderInfo.setSourceType(reqDto.getSourceType());
		orderInfo.setSourceId(reqDto.getSourceId());
		orderInfo.setOutOrderId(orderReqDto.getOrderInfo().getOutOrderId());
		String var1 = OrderSourceEnums.transCodeByStr(orderReqDto.getOrderInfo().getBizChannel());
		orderInfo.setOrderSource(var1 == null ? OrderSourceEnums.ORDER_WECHAT_APP.getCode() : var1);
		String var2 = ProductCodeEnum.transCodeByStr(orderReqDto.getOrderInfo().getBizCode());
		orderInfo.setProductCode(var2 == null ? ProductCodeEnum.ONLINE.getCode() : var2);
		orderInfo.setSubject(orderReqDto.getOrderInfo().getSubject());
		orderInfo.setOrderSumAmt(orderReqDto.getOrderInfo().getOrderSumAmt());
		String var3 = OrderStageFlagEnum.getCodeByStr(orderReqDto.getOrderInfo().getDisableStg());
		orderInfo.setOrderType(var3);
		orderInfo.setDisableStg(orderReqDto.getOrderInfo().getDisableStg());
		orderInfo.setOverTime(orderReqDto.getOrderInfo().getOverTime());
		if (orderReqDto.getExtendParams() != null) {
			orderInfo.setExtendParams(JSONObject.parseObject(orderReqDto.getExtendParams()));
		}
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setCustomerId(orderReqDto.getCustomerInfo().getCustomerId());
		if (orderReqDto.getCustomerInfo().getMerchantRemark() != null) {
			customerInfo.setUserRemark(JSONObject.parseObject(JSONObject.toJSONString(orderReqDto.getCustomerInfo().getMerchantRemark())));
		}

		if (!CollectionUtils.isEmpty(orderReqDto.getGoodInfoList())) {
			List<GoodInfo> list = new ArrayList<>(orderReqDto.getGoodInfoList().size());
			orderReqDto.getGoodInfoList().forEach(i -> {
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
		merchantInfo.setMerchantId(orderReqDto.getMerchantInfo().getMerchantId());
		merchantInfo.setAppId(orderReqDto.getMerchantInfo().getAppId());
		if (orderReqDto.getMerchantInfo().getScenesInfo() != null) {
			merchantInfo.setStoreInfo(new StoreInfo(orderReqDto.getMerchantInfo().getScenesInfo().getStoreId(),
					orderReqDto.getMerchantInfo().getScenesInfo().getStoreName()));
		}
		merchantInfo.setReturnUrl(orderReqDto.getMerchantInfo().getReturnUrl());
		merchantInfo.setCancelUrl(orderReqDto.getMerchantInfo().getQuitUrl());
		merchantInfo.setNotifyUrl(orderReqDto.getMerchantInfo().getNotifyUrl());

		createOrderReq.setOrderInfo(orderInfo);
		createOrderReq.setCustomerInfo(customerInfo);
		createOrderReq.setMerchantInfo(merchantInfo);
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
		if (OrderStageFlagEnum.CHYDAN_PAY.getCode().equals(orderInfoRes.getCanStage())) {
			preDataDto.setCanStage("Y");
		} else {
			preDataDto.setCanStage("N");
		}
		preDataDto.setMsg(orderInfoRes.getMsg());
		preDataDto.setToken(token);//token
		//组装data
		String dataTxt = JSON.toJSONString(preDataDto);
		//BASE64转码
		return Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
	}
}
