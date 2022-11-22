package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.common.CustomerInfo;
import com.kuye.chydan.service.order.dto.common.GoodInfoList;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.CreateOrderByMallReq;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.MerchantInfo;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.OrderInfo;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.StoreInfo;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.order.create.CreateMallPayOrderReqDto;
import com.sunyard.woopay.exchange.enums.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/8/23 9:12
 */
@Slf4j
@Service
public class MallCreateOrderManager {


	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;


	/**
	 * 响应信息转换
	 *
	 * @param response
	 * @return
	 */
	private static NewApiRespDto<JSONObject> rspConvert(SingleResponse<JSONObject> response) {
		NewApiRespDto<JSONObject> respDto = new NewApiRespDto<>();
		JSONObject rsp = new JSONObject();
		rsp.put("paymentInfo", response.getData());
		respDto.setCode(response.getErrCode());
		respDto.setMsg(response.getErrMessage());
		respDto.setData(rsp);
		return respDto;
	}

	/**
	 * 商城下单
	 *
	 * @param reqDto
	 * @return
	 */
	public NewApiRespDto<JSONObject> createMallOrder(NewApiReqDto<CreateMallPayOrderReqDto> reqDto) {

		reqDto.validateParam();
		// 组装参数
		CreateOrderByMallReq createOrderReq = buildParams(reqDto);
		try {
			log.info("商城下单入参：[{}]", JSONUtil.toJsonStr(createOrderReq));
			SingleResponse<JSONObject> response = chydanOrderFeign.createOrderByMall(createOrderReq, SecurityConstants.FROM_IN);
			log.info("订单：{}，下单支付返回结果：{}。", createOrderReq.getOrderInfo().getOutOrderId(), response);
			if (response.isSuccess()) {
				return rspConvert(response);
			} else {
				// 如果是需要转换的错误码，就转换一下msg。否则就直接返回msg。
				return NewApiRespDto.fail(response.getErrCode(), TransMessageEnum.transMsg(response.getErrCode(), response.getErrMessage()));
			}
		} catch (Exception e) {
			log.info("商城下单入参失败：{}", e.getMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(BizDealError.CREATE_ORDER_ERROR.getCode(), BizDealError.CREATE_ORDER_ERROR.getMsg()));
		}

	}

	/**
	 * 设置参数
	 */
	private CreateOrderByMallReq buildParams(NewApiReqDto<CreateMallPayOrderReqDto> reqDto) {
		CreateMallPayOrderReqDto orderReqDto = reqDto.getContent();
		orderReqDto.validateParam();
		orderReqDto.getMerchantInfo().validateParam();
		orderReqDto.getCustomerInfo().validateParam();
		CreateOrderByMallReq createOrderReq = new CreateOrderByMallReq();
		// 订单信息
		OrderInfo orderInfo = new OrderInfo();
		orderInfo.setSourceType(reqDto.getSourceType());
		orderInfo.setSourceId(reqDto.getSourceId());
		orderInfo.setOutOrderId(orderReqDto.getOutOrderId());
		orderInfo.setOrderSource(OrderSourceEnums.CHYDAN_MALL.getCode());
		orderInfo.setProductCode(ProductCodeEnum.ONLINE.getCode());
		orderInfo.setSubject(orderReqDto.getSubject());
		orderInfo.setOrderAmt(orderReqDto.getOrderAmt());
		orderInfo.setOrderType(OrderType.FULL_PAY.getCode());
		orderInfo.setDisableStg(OrderStageFlagEnum.DIS_STAGE.getCode());
		orderInfo.setOverTime(orderReqDto.getOverTime());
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
		// 用户信息
		CustomerInfo customerInfo = new CustomerInfo();
		customerInfo.setOpenId(orderReqDto.getCustomerInfo().getOpenId());
		customerInfo.setUnionId(orderReqDto.getCustomerInfo().getUnionId());
		customerInfo.setCustomerPhone(orderReqDto.getCustomerInfo().getPhoneNumber());

		// 商户信息
		MerchantInfo merchantInfo = new MerchantInfo();
		merchantInfo.setMerchantId(orderReqDto.getMerchantInfo().getMerchantId());
		merchantInfo.setMerchantName(orderReqDto.getMerchantInfo().getMerchantName());
		merchantInfo.setAppId(orderReqDto.getMerchantInfo().getAppId());
		merchantInfo.setStoreInfo(new StoreInfo(orderReqDto.getMerchantInfo().getStoreId(), orderReqDto.getMerchantInfo().getStoreName()));
		merchantInfo.setReturnUrl(orderReqDto.getMerchantInfo().getReturnUrl());
		merchantInfo.setCancelUrl(orderReqDto.getMerchantInfo().getQuitUrl());
		merchantInfo.setNotifyUrl(orderReqDto.getMerchantInfo().getNotifyUrl());

		// 设置信息
		createOrderReq.setDeviceInfo(orderReqDto.getCustomerInfo().getDeviceInfo());

		// 创建入参
		createOrderReq.setOrderInfo(orderInfo);
		createOrderReq.setCustomerInfo(customerInfo);
		createOrderReq.setMerchantInfo(merchantInfo);
		return createOrderReq;
	}

}
