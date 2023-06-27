package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.core.dto.resp.CoreOrganInfoResDto;
import com.kuye.chydan.service.order.dto.common.GoodInfoList;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.*;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.OrderInfoRes;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.*;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.CommOssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.common.sign.dto.WoopayTokenInfo;
import com.sunyard.woopay.common.sign.service.TokenService;
import com.sunyard.woopay.exchange.dto.GoodInfo;
import com.sunyard.woopay.exchange.dto.MbrInfo;
import com.sunyard.woopay.exchange.dto.order.create.*;
import com.sunyard.woopay.exchange.enums.*;
import com.sunyard.woopay.exchange.util.QrcodeGeneUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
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
@RefreshScope
public class CreateOrderManager {

	@Autowired
	ChydanCoreFeign coreFeign;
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

	@Value("${dynamic.url}")
	private String orderUrl;

	@Resource
	private CommOssService commOssService;


	/**
	 * 线上创建订单
	 *
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto<String> createOrderOnline(ApiReqDto<CreatePayOrderReqDto> reqDto) {

//		reqDto.validateParam();

		SingleResponse<OrderInfoRes> orderResult = null;
		// 组装参数
		CreateOrderReq createOrderReq = onlineBuildParams(reqDto);

		try {
			log.info("线上创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
			orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);

		} catch (Exception e) {
			log.info("创建订单异常：{}", e.getMessage());
			return ApiRespDto.fail(ResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));

		}
		if (orderResult == null) {
			log.info("创建订单失败：调用order模块失败");
			return ApiRespDto.fail(ResponseDto.failureResp(OrderPayDealError.SYSTEM_ERROR.getCode(), OrderPayDealError.SYSTEM_ERROR.getMsg()));
		}
		if (!orderResult.isSuccess()) {
			log.info("创建订单失败：{}", JSONUtil.toJsonStr(orderResult));
			return ApiRespDto.fail(ResponseDto.failureResp(orderResult.getErrCode(), orderResult.getErrMessage()));
		}

		OrderInfoRes orderResultData = orderResult.getData();
		// 生成token
		WoopayTokenInfo woopayTokenInfo = createTokenUserInfo(reqDto.getSourceType(), reqDto.getSourceId(), JSONUtil.toJsonStr(reqDto.getContent().getDevcInfo()), orderResultData.getOrderId());
		String token = tokenService.sign(woopayTokenInfo);
		if (StringUtils.isEmpty(token)) {
			log.error("token生成异常！");
			return ApiRespDto.fail(ResponseDto.failureResp("40001015", "token生成异常"));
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

		return ApiRespDto.success(ResponseDto.successResp(orderRespDto));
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
		SingleResponse<OrderInfoRes> orderResult = null;
		try {

			log.info("线下创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
			orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);

		} catch (Exception e) {
			log.info("线下创建订单失败：{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.CREATE_ORDER_ERROR.getCode(), BizDealError.CREATE_ORDER_ERROR.getMsg()));
		}
		if (orderResult == null) {
			log.info("线下创建订单失败：调用order模块失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.CREATE_ORDER_ERROR.getCode(), BizDealError.CREATE_ORDER_ERROR.getMsg()));
		}
		if (!orderResult.isSuccess()) {
			log.info("线下创建订单失败：{}", JSONUtil.toJsonStr(orderResult));
			return NewApiRespDto.fail(NewResponseDto.failureResp(orderResult.getErrCode(), orderResult.getErrMessage()));
		}

		OrderInfoRes orderResultData = orderResult.getData();
		log.info("响应信息为：{}", JSONUtil.toJsonStr(orderResultData));
		//返回成功信息
		CreateStaticPayOrderRespDto respDto = new CreateStaticPayOrderRespDto();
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

		if (CollectionUtils.isEmpty(reqDto.getContent().getGoodsInfoList())) {
			log.info("商品信息不能为空！！");
			return NewApiRespDto.fail(NewResponseDto.failureResp("GOODS_INFO_NOT_NULL", "商品不能为空"));
		}
		for (CreateUnionGoodInfo item : reqDto.getContent().getGoodsInfoList()) {
			if (StringUtils.isEmpty(item.getGoodsImage())) {
				log.info("商品图片不能为空！");
				return NewApiRespDto.fail(NewResponseDto.failureResp("GOODS_IMAGE_NOT_NULL", "商品图片不能为空"));
			}
			if (StringUtils.isEmpty(item.getGoodsId())) {
				log.info("商品id不能为空！");
				return NewApiRespDto.fail(NewResponseDto.failureResp("GOODS_ID_NOT_NULL", "商品ID不能为空"));
			}
		}

		// 组装参数
		CreateOrderReq createOrderReq = unifiedOrderBuildParams(reqDto);

		// 2023.06.07 增加动态码校验门店
		if (ProductCodeEnum.DYNAMIC_CODE.getCode().equals(createOrderReq.getOrderInfo().getProductCode())) {
			if (createOrderReq.getMerchantInfo().getStoreInfo() == null || StringUtils.isEmpty(createOrderReq.getMerchantInfo().getStoreInfo().getStoreId())) {
				log.info("产品码为：{} 时门店id不能为空！", createOrderReq.getOrderInfo().getProductCode());
				return NewApiRespDto.fail(NewResponseDto.failureResp("STORE_ID_NOT_NULL", "门店ID不能为空"));
			}
		}
		SingleResponse<OrderInfoRes> orderResult = null;
		try {
			log.info("统一创建订单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
			orderResult = chydanOrderFeign.createOrder(createOrderReq, SecurityConstants.FROM_IN);

		} catch (Exception e) {
			log.info("统一创建订单失败：{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.SYSTEM_ERROR.getCode(), BizDealError.SYSTEM_ERROR.getMsg()));
		}
		if (orderResult == null) {
			log.info("统一创建订单失败：调用order模块失败");
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.SYSTEM_ERROR.getCode(), BizDealError.SYSTEM_ERROR.getMsg()));
		}
		if (!orderResult.isSuccess()) {
			log.info("统一创建订单失败：{}", JSONUtil.toJsonStr(orderResult));
			return NewApiRespDto.fail(NewResponseDto.failureResp(orderResult.getErrCode(), orderResult.getErrMessage()));
		}

		OrderInfoRes orderResultData = orderResult.getData();
		log.info("订单信息为：【{}】", JSONUtil.toJsonStr(orderResultData));

		//返回成功信息
		CreatePayOrderRespDto respDto = new CreatePayOrderRespDto();
		respDto.setAppId(appId);
		// 生成token：兼容老的
		WoopayTokenInfo woopayTokenInfo = createTokenUserInfo(reqDto.getSourceType(), reqDto.getSourceId(), "", orderResultData.getOrderId());
		String token = tokenService.sign(woopayTokenInfo);
		if (StringUtils.isEmpty(token)) {
			log.error("token生成异常！");
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.CREATE_ORDER_ERROR.getCode(), BizDealError.CREATE_ORDER_ERROR.getMsg()));
		}
		//创建data信息
		String data = createOrderData(orderResult.getData(), token);
		String url = cashierUrl + "?data=" + data;
		respDto.setUrl(url);

		if (ProductCodeEnum.DYNAMIC_CODE.getCode().equals(createOrderReq.getOrderInfo().getProductCode())) {
			String content = orderUrl + orderResultData.getOrderId() + "&outOrderId=" + orderResultData.getOutOrderId() + "&merchantId=" + orderResultData.getMerchantId() + "&orderAmt=" + orderResultData.getOrderAmt();
			log.info("内容： [{}] 生成二维码。", content);
			BufferedImage qrCode = QrcodeGeneUtils.generateQrCode(content, 500, 500, 0);
			// 将绘制好的图片写入当前路径中
			ByteArrayOutputStream os = new ByteArrayOutputStream();
			try {
				ImageIO.write(qrCode, "png", os);
				InputStream inputStream = new ByteArrayInputStream(os.toByteArray());
				String staticFileName = orderResultData.getMerchantId() + "_" + orderResultData.getOrderId() + ".png";
				String uploadUrl = commOssService.uploadPublic(staticFileName, inputStream);
				respDto.setDynamicCodeUrl(uploadUrl);
			} catch (Exception e) {
				return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.CREATE_ORDER_ERROR.getCode(), BizDealError.CREATE_ORDER_ERROR.getMsg()));
			}
		}

		return NewApiRespDto.success(NewResponseDto.successResp(respDto));
	}

	/**
	 * token的User信息生成
	 */
	private WoopayTokenInfo createTokenUserInfo(String sourceType, String sourceId, String devcInfoStr, String orderId) {
		return new WoopayTokenInfo(sourceType, sourceId, orderId,
				devcInfoStr, DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
	}

	/**
	 * 创建参数：线上
	 */
	private CreateOrderReq onlineBuildParams(ApiReqDto<CreatePayOrderReqDto> reqDto) {
		CreatePayOrderReqDto orderReqDto = reqDto.getContent();
//		orderReqDto.validateParam();
//		orderReqDto.getOrderInfo().validateParam();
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
		orderInfo.setOrderAmt(orderReqDto.getOrderInfo().getSumAmt());
		String var3 = OrderStageFlagEnum.getCodeByStr(orderReqDto.getOrderInfo().getDisableStg());
		orderInfo.setDisableStg(var3 == null ? OrderStageFlagEnum.CAN_STAGE.getCode() : var3);
		String var4 = OrderType.getCodeByStr(orderReqDto.getOrderInfo().getDisableStg());
		orderInfo.setOrderType(var4 == null ? OrderType.CHYDAN_PAY.getCode() : var4);
		orderInfo.setOverTime(orderReqDto.getOverTime());
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setCustomerId(orderReqDto.getCustomerId());
		if (orderReqDto.getMerchantRemark() != null) {
			customerInfo.setUserRemark(JSONObject.parseObject(JSONObject.toJSONString(orderReqDto.getMerchantRemark())));
		}
		if (!CollectionUtils.isEmpty(orderReqDto.getGoodInfoList())) {
			List<GoodInfoList> list = new ArrayList<>(orderReqDto.getGoodInfoList().size());
			orderReqDto.getGoodInfoList().forEach(i -> {
				GoodInfoList goodInfo = new GoodInfoList();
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

		//2022.11.23 线上订单查询商户的appId
		try {
			R<CoreOrganInfoResDto> resDtoR = coreFeign.queryOrgInfoByCondition(OrganInfoQueryDto.build("M", orderReqDto.getOrderInfo().getMerchantId()));
			if (resDtoR.isSuccess() && resDtoR.getData() != null) {
				// level字段暂时存放appId
				merchantInfo.setAppId(resDtoR.getData().getLevel());
			}
		} catch (Exception e) {
			log.info("获取商户：{}的信息失败。:{}", orderReqDto.getOrderInfo().getMerchantId(), e.getMessage());
		}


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
		orderReqDto.validateParam();

		CreateOrderReq createOrderReq = new CreateOrderReq();
		OrderInfo orderInfo = new OrderInfo();
		String outOrderId = sequence.nextNo();
		orderInfo.setOutOrderId(outOrderId);
		orderInfo.setSourceType(reqDto.getSourceType());
		orderInfo.setSourceId(reqDto.getSourceId());
		orderInfo.setOrderSource(OrderSourceEnums.ORDER_WECHAT_APP.getCode());
		orderInfo.setProductCode(ProductCodeEnum.STATIC_CODE.getCode());
		String subject = orderReqDto.getMerchantInfo().getMerchantName() + orderReqDto.getMerchantInfo().getStoreName() + "的商品订单";
		orderInfo.setSubject(subject);
		orderInfo.setOrderAmt(orderReqDto.getOrderAmt());
		orderInfo.setOrderType(OrderType.CHYDAN_PAY.getCode());
		orderInfo.setDisableStg(OrderStageFlagEnum.CAN_STAGE.getCode());
		orderInfo.setMchOrderAmt(orderReqDto.getMchOrderAmt());
		orderInfo.setMchMktAmt(orderReqDto.getMchMktAmt());
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setCustomerId(orderReqDto.getCustomerId());
		List<GoodInfoList> list = new ArrayList<>(1);
		GoodInfoList goodInfo = new GoodInfoList();
		goodInfo.setGoodName(subject);
		goodInfo.setQuantity(1);
		goodInfo.setGoodImage(orderReqDto.getLogoUrl());
		goodInfo.setGoodPrice(new BigDecimal(orderReqDto.getOrderAmt()));
		list.add(goodInfo);
		orderInfo.setGoodInfo(list);

		MerchantInfo merchantInfo = new MerchantInfo();
		merchantInfo.setMerchantId(orderReqDto.getMerchantInfo().getMerchantId());
		merchantInfo.setMerchantName(orderReqDto.getMerchantInfo().getMerchantName());
		merchantInfo.setAppId(orderReqDto.getMerchantInfo().getAppId());
		merchantInfo.setStoreInfo(new StoreInfo(orderReqDto.getMerchantInfo().getStoreId(), orderReqDto.getMerchantInfo().getStoreName()));
		if (orderReqDto.getExtendParams() != null) {
			orderInfo.setExtendParams(JSONObject.parseObject(JSONObject.toJSONString(orderReqDto.getExtendParams())));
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
		if(orderReqDto.getCustomerInfo() == null){
			orderReqDto.setCustomerInfo(new CreateUnionCustomerReqDto());
		}
		orderReqDto.validateParam();
		orderReqDto.getMerchantInfo().validateParam();
		orderReqDto.getCustomerInfo().validateParam();
		CreateOrderReq createOrderReq = new CreateOrderReq();
		OrderInfo orderInfo = new OrderInfo();
		orderInfo.setSourceType(reqDto.getSourceType());
		orderInfo.setSourceId(reqDto.getSourceId());
        orderInfo.setOutOrderId(orderReqDto.getOutOrderId());
		orderInfo.setOrderSource(orderReqDto.getOrderSource());
		orderInfo.setProductCode(orderReqDto.getProductCode());
		orderInfo.setSubject(orderReqDto.getSubject());
		orderInfo.setOrderAmt(orderReqDto.getOrderAmt());

        orderInfo.setOrderType(OrderType.getCodeByStr(orderReqDto.getDisableStg()));
        orderInfo.setDisableStg(orderReqDto.getDisableStg());
        orderInfo.setOverTime(orderReqDto.getOverTime());
        if (orderReqDto.getExtendParams() != null) {
            orderInfo.setExtendParams(JSONObject.parseObject(JSONObject.toJSONString(orderReqDto.getExtendParams())));
        }
        CustomerInfo customerInfo = new CustomerInfo();
        CreateUnionMerchantRemarkDto customerRemark = orderReqDto.getCustomerInfo().getCustomerRemark();
        if (customerRemark == null) {
            customerRemark = new CreateUnionMerchantRemarkDto();
        }
        MbrInfo mbrInfo = customerRemark.getMbrInfo();
        if(StringUtils.isNotEmpty(orderReqDto.getCustomerInfo().getCustomerId())){
            if (mbrInfo == null) {
                mbrInfo = new MbrInfo();
            }
            mbrInfo.setMbrId(orderReqDto.getCustomerInfo().getCustomerId());
        }
        customerRemark.setMbrInfo(mbrInfo);
        if(StringUtils.isNotEmpty(orderReqDto.getCustomerInfo().getOutCustomerId())){
			customerRemark.setOutCustomerId(orderReqDto.getCustomerInfo().getOutCustomerId());
		}
		if (customerRemark != null) {
			customerInfo.setUserRemark(JSONObject.parseObject(JSONObject.toJSONString(customerRemark)));
		}

		if (!CollectionUtils.isEmpty(orderReqDto.getGoodsInfoList())) {
			List<GoodInfoList> list = new ArrayList<>(orderReqDto.getGoodsInfoList().size());
			orderReqDto.getGoodsInfoList().forEach(i -> {
				GoodInfoList goodInfo = new GoodInfoList();
				goodInfo.setGoodName(i.getGoodsName());
				if (StringUtils.isNotEmpty(i.getGoodsPrice())) {
					goodInfo.setGoodPrice(new BigDecimal(i.getGoodsPrice()));
				}
				if (StringUtils.isNotEmpty(i.getQuantity())) {
					goodInfo.setQuantity(Integer.valueOf(i.getQuantity()));
				}
				goodInfo.setGoodImage(i.getGoodsImage());
				goodInfo.setBrandName(i.getBrandName());
				goodInfo.setGoodsCategory(i.getGoodsCategory());
				goodInfo.setGoodId(i.getGoodsId());
				goodInfo.setGoodDesc(i.getGoodsDesc());
				list.add(goodInfo);
			});
			orderInfo.setGoodInfo(list);
		}
		MerchantInfo merchantInfo = new MerchantInfo();
		merchantInfo.setMerchantId(orderReqDto.getMerchantInfo().getMerchantId());
		merchantInfo.setMerchantName(orderReqDto.getMerchantInfo().getMerchantName());
		merchantInfo.setAppId(orderReqDto.getMerchantInfo().getAppId());
		if (orderReqDto.getMerchantInfo().getStoreId() != null) {
			merchantInfo.setStoreInfo(new StoreInfo(orderReqDto.getMerchantInfo().getStoreId(),
					orderReqDto.getMerchantInfo().getStoreName()));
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
		preDataDto.setOrderAmt(orderInfoRes.getOrderAmt());
		//是否可分期
		if (OrderStageFlagEnum.DIS_STAGE.getCode().equals(orderInfoRes.getCanStage())) {
			preDataDto.setCanStage("N");
		} else {
			preDataDto.setCanStage("Y");
		}
		preDataDto.setMsg(orderInfoRes.getMsg());
		preDataDto.setToken(token);
		//组装data
		String dataTxt = JSON.toJSONString(preDataDto);
		//BASE64转码
		return Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
	}
}
