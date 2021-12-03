package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;
/**
 * @Description 支付订单查询
 * @Author : zyf
 * @Date : 2021/11/23 18:06
 * @Version : 1.0
 */
@Slf4j
@Service("queryPayOrderService")
public class QueryPayOrderServiceImpl extends AbstractCommonReqService<QueryPayOrderReqDto> {


	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {

		//查询支付订单信息
		log.debug("请求订单服务查询支付订单信息：【请求源编号：{},外部订单号{},平台订单号{}】", request.getSourceId(), reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
		//查询表中的订单信息
		OrderLogPay orderLogPay = null;
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		if(r == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}else if(r.getCode() != 1){
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
		}else{
			orderLogPay = ConvertUtils.convertData(r.getData(), OrderLogPay.class);
		}
		log.debug("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPay));
		//组装支付订单查询返回信息
		QueryPayOrderRespDto queryPayOrderRespDto = pageQueryPayOrderRespDto(orderLogPay);
		return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
	}

	/**
	 * 组装支付订单查询返回信息
	 *
	 * @param orderLogPay
	 */
	private QueryPayOrderRespDto pageQueryPayOrderRespDto(OrderLogPay orderLogPay) {
		QueryPayOrderRespDto queryPayOrderRespDto = new QueryPayOrderRespDto();
		queryPayOrderRespDto.setOutOrderId(orderLogPay.getOutOrderId());//外部订单号
		queryPayOrderRespDto.setOrderId(orderLogPay.getOrderId());//平台订单号
		queryPayOrderRespDto.setBizType(orderLogPay.getBizType());//支付类型
		queryPayOrderRespDto.setBizChannel(orderLogPay.getBizChannel());//业务渠道
		queryPayOrderRespDto.setBizScenes(orderLogPay.getBizScenes());//业务场景
		queryPayOrderRespDto.setReturnUrl(orderLogPay.getReturnUrl());//返回地址
		queryPayOrderRespDto.setQuitUrl(orderLogPay.getQuitUrl());//中断地址
		queryPayOrderRespDto.setNotifyUrl(orderLogPay.getQuitUrl());//通知地址
		queryPayOrderRespDto.setDevcInfo(orderLogPay.getDevcInfo());//ip及其他设备信息

		//客户信息
		CustomerInfoDto customerInfoDto = new CustomerInfoDto();
		customerInfoDto.setCustomerId(orderLogPay.getCustomerId());//客户编号
		customerInfoDto.setCustomerName(orderLogPay.getCustomerName());//客户名称
		queryPayOrderRespDto.setCustomerInfoDto(customerInfoDto);

		//订单信息
		QueryPayOrderRespOrderInfoDto queryPayOrderRespOrderInfoDto = new QueryPayOrderRespOrderInfoDto();
		queryPayOrderRespOrderInfoDto.setSubject(orderLogPay.getSubject());//订单标题
		queryPayOrderRespOrderInfoDto.setSumAmt(orderLogPay.getOrderSumAmt());//订单总金额
		queryPayOrderRespOrderInfoDto.setOrderPayAmt(orderLogPay.getOrderPayAmt());//订单应付金额
		queryPayOrderRespOrderInfoDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		queryPayOrderRespOrderInfoDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		queryPayOrderRespOrderInfoDto.setDisableStg(orderLogPay.getDisableStg());//禁用分期标识
		queryPayOrderRespOrderInfoDto.setOrderStatus(orderLogPay.getOrderStatus());//订单状态
		queryPayOrderRespOrderInfoDto.setCreatedTime(orderLogPay.getCreatedTime());//订单创建时间
		queryPayOrderRespDto.setOrderInfoDto(queryPayOrderRespOrderInfoDto);

		//商品信息
		queryPayOrderRespDto.setGoodInfoList((ArrayList<PrecreatePayOrderReqGoodInfoDto>) orderLogPay.getGoodInfoList());

		//商户备用字段
		queryPayOrderRespDto.setMerchantRemark((PrecreatePayOrderReqMerchantRemarkDto) orderLogPay.getMerchantRemark());

		queryPayOrderRespDto.setIouId(orderLogPay.getIouId());//借据号

		//场景信息
		ScenesInfoDto scenesInfoDto = new ScenesInfoDto();
		scenesInfoDto.setStoreId(orderLogPay.getStoreId());//门店编号
		scenesInfoDto.setStoreName(orderLogPay.getStoreName());//门店名称
		queryPayOrderRespDto.setScenesInfoDto(scenesInfoDto);

		return queryPayOrderRespDto;
	}


}
