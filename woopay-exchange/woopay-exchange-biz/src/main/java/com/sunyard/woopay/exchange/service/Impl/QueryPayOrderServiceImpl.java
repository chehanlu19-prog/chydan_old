package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.core.date.DatePattern;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
<<<<<<< HEAD
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
=======
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
>>>>>>> e5966f18e604c3c0ddf41db763a80cba3334681b
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
		QueryPayOrderRespDto queryPayOrderRespDto = new QueryPayOrderRespDto();
		//查询支付订单信息
		log.info("请求订单服务查询支付订单信息：【请求源编号：{},外部订单号{},平台订单号{}】", request.getSourceId(), reqContentDto.getOutOrderId(), reqContentDto.getOrderId());
		//查询表中的订单信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
<<<<<<< HEAD
		if(r == null){
			throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
		}else if(r.getCode() != 1){
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
		}else{
			orderLogPay = (OrderLogPay) r.getData();
=======
		if(r.isFail()){
			queryPayOrderRespDto.setResult("F");
			queryPayOrderRespDto.setResultMsg(r.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
>>>>>>> e5966f18e604c3c0ddf41db763a80cba3334681b
		}
		PayOrderQueryInfoRespDto orderLogPay  = ConvertUtils.convertData(r.getData(),PayOrderQueryInfoRespDto.class);
		log.info("收到订单服务返回的支付订单信息：【{}】", orderLogPay);
		//组装支付订单查询返回信息
		queryPayOrderRespDto = pageQueryPayOrderRespDto(orderLogPay);
		queryPayOrderRespDto.setResult("S");
		queryPayOrderRespDto.setResultMsg("查询成功");
		return ApiRespDto.success(ResponseDto.successResp(queryPayOrderRespDto));
	}

	/**
	 * 组装支付订单查询返回信息
	 *
	 * @param orderLogPay
	 */
	private QueryPayOrderRespDto pageQueryPayOrderRespDto(PayOrderQueryInfoRespDto orderLogPay) {
		QueryPayOrderRespDto queryPayOrderRespDto = new QueryPayOrderRespDto();
		BeanUtils.copyProperties(orderLogPay,queryPayOrderRespDto);

		//客户信息
		CustomerInfoDto customerInfoDto = new CustomerInfoDto();
		customerInfoDto.setCustomerId(orderLogPay.getCustomerId());//客户编号
		customerInfoDto.setCustomerName(orderLogPay.getCustomerName());//客户名称
		queryPayOrderRespDto.setCustomerInfo(customerInfoDto);

		//订单信息
		QueryPayOrderRespOrderInfoDto queryPayOrderRespOrderInfoDto = new QueryPayOrderRespOrderInfoDto();
		queryPayOrderRespOrderInfoDto.setSubject(orderLogPay.getSubject());//订单标题
		queryPayOrderRespOrderInfoDto.setSumAmt(orderLogPay.getOrderSumAmt().toString());//订单总金额
		queryPayOrderRespOrderInfoDto.setOrderPayAmt(orderLogPay.getOrderPayAmt().toString());//订单应付金额
		queryPayOrderRespOrderInfoDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		queryPayOrderRespOrderInfoDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		queryPayOrderRespOrderInfoDto.setDisableStg(orderLogPay.getDisableStg());//禁用分期标识
		queryPayOrderRespOrderInfoDto.setOrderStatus(orderLogPay.getOrderStatus());//订单状态
		LocalDateTime createdTime = LocalDateTime.parse(orderLogPay.getCreatedTime(), DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN));
		queryPayOrderRespOrderInfoDto.setCreatedTime(createdTime);//订单创建时间
		queryPayOrderRespDto.setOrderInfo(queryPayOrderRespOrderInfoDto);

		//场景信息
		ScenesInfoDto scenesInfoDto = new ScenesInfoDto();
		scenesInfoDto.setStoreId(orderLogPay.getStoreId());//门店编号
		scenesInfoDto.setStoreName(orderLogPay.getStoreName());//门店名称
		queryPayOrderRespDto.setScenesInfo(scenesInfoDto);

		return queryPayOrderRespDto;
	}


}
