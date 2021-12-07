package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.dto.PrecreateRepayOrderReqDto;
import com.sunyard.woopay.exchange.dto.SubRrecreateRepayOrderInfoDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description 还款订单预创建
 * @Author : zyf
 * @Date : 2021/12/02 19:41
 * @Version : 1.0
 */
@Slf4j
@Service("precreateRepayOrderService")
public class PrecreateRepayOrderServiceImpl extends AbstractCommonReqService<PrecreateRepayOrderReqDto> {

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto, Map<String, Object> context) {
		//验证主单请求订单号是否存在
		log.info("=================》请求订单服务查询主订单信息：【外部订单号：{}】", reqContentDto.getOutOrderId());
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		log.info("外部订单号查询结果", r);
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
	 * 还款订单预创建主流程
	 */
	@Override
	public ApiRespDto doBiz(ApiReqDto request, PrecreateRepayOrderReqDto reqContentDto, Map<String, Object> context) {
		//校验原支付订单信息
		List<OrderLogPay> oriOrderLogPaylist = validateOriPayOrderInfo(reqContentDto);
		//校验借据与还款计划信息

		//生成还款主订单信息
		//生成还款子订单信息
		//去订单中心登记还款信息
		return null;
	}

	/**
	 * 校验原支付订单信息
	 */
	private List<OrderLogPay> validateOriPayOrderInfo(PrecreateRepayOrderReqDto reqContentDto) {
		//查询原支付订单信息
		List<OrderLogPay> oriOrderLogPaylist = new ArrayList<>();
		int num = reqContentDto.getOrderInfo().getNum();
		List<SubRrecreateRepayOrderInfoDto> subRrecreateRepayOrderInfoList = reqContentDto.getOrderInfo().getSubOrderList();
		for(SubRrecreateRepayOrderInfoDto subRrecreateRepayOrderInfo : subRrecreateRepayOrderInfoList){
			log.info("=================》请求订单服务查询原支付订单信息：【原平台订单号：{}】", subRrecreateRepayOrderInfo.getOriOrderId());
			PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(subRrecreateRepayOrderInfo.getOriOrderId());
			R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
			log.info("外部订单号查询结果", r);
			if(r == null ){
				//查询失败
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
			if(r.getCode() == 1){
				//原支付订单不存在
				throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_NO_ERROR);
			}
			OrderLogPay orderLogPay = ConvertUtils.convertData(r.getData(), OrderLogPay.class);
			if(orderLogPay.getOrderStatus() != "6" && orderLogPay.getOrderStatus() != "7"){
				//原支付订单状态既非已完成也非已逾期
				throw new OrderPayDealException(OrderPayDealError.ORI_PAY_ORDER_STATUS_ERROR);
			}
			oriOrderLogPaylist.add(orderLogPay);
		}
		return oriOrderLogPaylist;
	}


}
