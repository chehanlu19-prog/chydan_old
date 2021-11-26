package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;


import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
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
	private OrderLogPayMapper orderLogPayMapper;

	@Override
	public void bizValidate(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {

		//查询支付订单信息
		log.debug("请求订单服务查询支付订单信息：【请求源编号：{},外部订单号{},平台订单号{}】", request.getSourceId(), reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
		OrderLogPay orderLogPay = new OrderLogPay();
		if(reqContentDto.getOrderId() != null){
			orderLogPay = orderLogPayMapper.selectById(reqContentDto.getOrderId());
			if (null == orderLogPay) {
				throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
			}
		}else{
			Map<String,Object> map = new HashMap<String,Object>();
			map.put("OutOrderId",reqContentDto.getOutOrderId());
			List<OrderLogPay> orderLogPayList = orderLogPayMapper.selectByMap(map);
			if(orderLogPayList.size() == 1){
				orderLogPay = orderLogPayList.get(0);
			}else if(orderLogPayList.size() == 0){
				throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
			}else {
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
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

		CustomerInfoDto customerInfoDto = new CustomerInfoDto();//客户信息
		customerInfoDto.setCustomerId(orderLogPay.getCustomerId());//客户编号
		customerInfoDto.setCustomerName(orderLogPay.getCustomerName());//客户名称
		queryPayOrderRespDto.setCustomerInfoDto(customerInfoDto);

		QueryPayOrderRespOrderInfoDto precreatePayOrderRespOrderInfoDto = new QueryPayOrderRespOrderInfoDto();//订单信息
		precreatePayOrderRespOrderInfoDto.setSubject(orderLogPay.getSubject());//订单标题
		precreatePayOrderRespOrderInfoDto.setSumAmt(orderLogPay.getOrderSumAmt());//订单总金额
		precreatePayOrderRespOrderInfoDto.setOrderPayAmt(orderLogPay.getOrderPayAmt());//订单应付金额
		precreatePayOrderRespOrderInfoDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		precreatePayOrderRespOrderInfoDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		precreatePayOrderRespOrderInfoDto.setDescription(orderLogPay.getDescription());//商品描述
		precreatePayOrderRespOrderInfoDto.setMerchantRemark(orderLogPay.getSubject());//商户备用字段
		precreatePayOrderRespOrderInfoDto.setOrderStatus(orderLogPay.getOrderStatus());//订单状态
		precreatePayOrderRespOrderInfoDto.setCreatedTime(orderLogPay.getCreatedTime());//订单创建时间
		queryPayOrderRespDto.setOrderInfoDto(precreatePayOrderRespOrderInfoDto);

		//去信贷中心查询这笔订单对应的借据号
		queryPayOrderRespDto.setIouId("");//借据号

		ScenesInfoDto scenesInfoDto = new ScenesInfoDto();//场景信息
		scenesInfoDto.setStoreId(orderLogPay.getStoreId());//门店编号
		scenesInfoDto.setStoreName(orderLogPay.getStoreName());//门店名称
		queryPayOrderRespDto.setScenesInfoDto(scenesInfoDto);

		return queryPayOrderRespDto;
	}


}
