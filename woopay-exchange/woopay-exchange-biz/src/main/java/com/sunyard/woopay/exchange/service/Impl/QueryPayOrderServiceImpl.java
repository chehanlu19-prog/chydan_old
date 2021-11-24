package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.exchange.dto.QueryPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.QueryPayOrderRespDto;
import com.sunyard.woopay.exchange.dto.RefundOrderQueryRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;

import com.sunyard.woopay.service.order.entity.OrderLogPay;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.MchOrdLog;
import com.sunyard.woopay.service.order.po.RefOrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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


	@Autowired
	private WoopayOrderFeign orderServiceFeign;     //订单中心的接口还没开发，需后续处理

	@Override
	public void bizValidate(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryPayOrderReqDto reqContentDto, Map<String, Object> context) {

		//查询支付订单信息
		log.debug("请求订单服务查询支付订单信息：【请求源编号：{},外部订单号{},平台订单号{}】", request.getSourceId(), reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
		ResponseDto<OrderLogPay> orderLogPayResponseDto = null;   //此处调用订单中心的支付订单查询接口
		if (orderLogPayResponseDto == null) {
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}
		OrderLogPay orderLogPay = orderLogPayResponseDto.getBizContent();
		log.debug("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogPay));
		if (null == orderLogPay) {
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
		}
		//组装支付订单查询返回信息
		QueryPayOrderRespDto queryPayOrderRespDto = pageQueryPayOrderRespDto(orderLogPay);




		return null;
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

		queryPayOrderRespDto.setBizScenes(orderLogPay.getBizScenes());//业务场景
		queryPayOrderRespDto.setBizScenes(orderLogPay.getBizScenes());//业务场景




		return queryPayOrderRespDto;
	}


}
