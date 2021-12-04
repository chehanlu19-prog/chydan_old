package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.CommonConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.exchange.dto.QueryPayOrderRespOrderInfoDto;
import com.sunyard.woopay.exchange.dto.QueryRefundOrderReqDto;
import com.sunyard.woopay.exchange.dto.QueryRefundOrderRespDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description 退款订单查询
 * @Author : zyf
 * @Date : 2021/11/25 10:10
 * @Version : 1.0
 */
@Slf4j
@Service("queryRefundOrderService")
public class QueryRefundOrderServiceImpl extends AbstractCommonReqService<QueryRefundOrderReqDto> {


	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	@Override
	public void bizValidate(ApiReqDto request, QueryRefundOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryRefundOrderReqDto reqContentDto, Map<String, Object> context) {

		// TODO 组装退款订单查询请求参数
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutRfndOrdId());
		payOrderQueryReqDto.setOrderId(reqContentDto.getRfndOrdId());

		// TODO 调用查询退款预下单流水接口
		R result = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		log.info("查询退款预下单流水：{}", JSONUtil.toJsonStr(result));

		if(result.getCode() != CommonConstants.SUCCESS){
			return ApiRespDto.fail(result.getCode()+"", result.getMsg());
		}
		// 解析回执明细数据
		QueryRefundOrderRespDto queryRefundOrderResp = ConvertUtils.convertData(result.getData(), QueryRefundOrderRespDto.class);
		List<QueryPayOrderRespOrderInfoDto> orderInfoDtos = queryRefundOrderResp.getOrderInfoDtos();
		if(orderInfoDtos.isEmpty()){
			return ApiRespDto.fail(result.getCode()+"", result.getMsg());
		}
		for(QueryPayOrderRespOrderInfoDto respOrderInfoDto : orderInfoDtos){

		}



		/*//查询退款主订单信息
		log.debug("请求订单中心查询退款订单信息：【请求源编号：{},外部退款订单号{},平台退款订单号{}】", request.getSourceId(), reqContentDto.getOutRfndOrdId(), reqContentDto.getRfndOrdId());
		OrderLogRefund orderLogRefund = new OrderLogRefund();
		if(reqContentDto.getRfndOrdId() != null){
			orderLogRefund = orderLogRefundMapper.selectById(reqContentDto.getRfndOrdId());
			if (null == orderLogRefund) {
				throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
			}
		}else{
			Map<String,Object> map = new HashMap<String,Object>();
			map.put("outOrderId",reqContentDto.getOutRfndOrdId());
			List<OrderLogRefund> orderLogRefundList = orderLogRefundMapper.selectByMap(map);
			if(orderLogRefundList.size() == 1){
				orderLogRefund = orderLogRefundList.get(0);
			}else if(orderLogRefundList.size() == 0){
				throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
			}else {
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
		}
		log.debug("收到订单中心返回的退款订单信息：【{}】", JSONObject.toJSON(orderLogRefund));

		//查询退款子订单信息
		log.debug("请求订单中心查询退款子订单信息：【父订单编号：{}】", orderLogRefund.getOrderId());
		Map<String,Object> subMap = new HashMap<String,Object>();
		subMap.put("prntOrderId",orderLogRefund.getOrderId());
		List<OrderLogRefund> subOrderLogRefundList = orderLogRefundMapper.selectByMap(subMap);
		log.debug("收到订单中心返回的退款子订单信息：【{}】", JSONObject.toJSON(subOrderLogRefundList));

		//组装退款订单查询返回信息
		QueryRefundOrderRespDto queryRefundOrderRespDto = pageQueryRefundOrderRespDto(orderLogRefund,subOrderLogRefundList);
		return ApiRespDto.success(ResponseDto.successResp(queryRefundOrderRespDto));*/

		return null;
	}

	/**
	 * 组装退款订单查询返回信息
	 *
	 * @param orderLogRefund
	 * @param subOrderLogRefundList
	 */
	private QueryRefundOrderRespDto pageQueryRefundOrderRespDto(OrderLogRefund orderLogRefund,List<OrderLogRefund> subOrderLogRefundList) {
		QueryRefundOrderRespDto queryRefundOrderRespDto = new QueryRefundOrderRespDto();

		queryRefundOrderRespDto.setOutRfndOrdId(orderLogRefund.getOutOrderId());//外部退款订单号
		queryRefundOrderRespDto.setRfndOrdId(orderLogRefund.getOrderId());//平台退款订单号
		queryRefundOrderRespDto.setSource(orderLogRefund.getSource());//来源
		queryRefundOrderRespDto.setOperatorId(orderLogRefund.getOperatorId());//操作者编号
		queryRefundOrderRespDto.setOperatorName(orderLogRefund.getOperatorName());//操作者名称
		queryRefundOrderRespDto.setReason(orderLogRefund.getReason());//退款原因
		queryRefundOrderRespDto.setCreatedTime(orderLogRefund.getCreatedTime());//退款订单创建时间
		queryRefundOrderRespDto.setApplyAmt(orderLogRefund.getOrderShRefundAmt());//申请退款金额

		//计算已完成退款金额
		BigDecimal refundedAmt = new BigDecimal(0);

		queryRefundOrderRespDto.setOrderStatus(orderLogRefund.getOrderStatus());//订单状态

		//退款明细信息
		List<Map<String,Object>> rfndDetailList = new ArrayList<>();
		Map<String,Object> map = new JSONObject();
		for(OrderLogRefund subOrderLogRefund : subOrderLogRefundList){
			map.put("subRfndOrdId",subOrderLogRefund.getOrderId());//子退款单号
			map.put("orderId",subOrderLogRefund.getRefundOriOrderId());//原支付单订单号
			map.put("refundedAmt",subOrderLogRefund.getOrderShRefundAmt());//原订单支付金额
			//实际退款金额
			if(subOrderLogRefund.getOrderStatus() == "02"){
				map.put("refundedAmt",subOrderLogRefund.getOrderShRefundAmt());
				//已完成退款金额
				refundedAmt = refundedAmt.add(subOrderLogRefund.getOrderShRefundAmt());
			}else{
				map.put("refundedAmt",new BigDecimal(0));
			}
			map.put("refundStatus",subOrderLogRefund.getOrderStatus());//退款状态
			map.put("finishedTime",subOrderLogRefund.getCreatedTime());//退款完成时间
			rfndDetailList.add(map);
		}
		queryRefundOrderRespDto.setRefundedAmt(refundedAmt);//已完成退款金额
		queryRefundOrderRespDto.setRfndDetailList(rfndDetailList);
		return queryRefundOrderRespDto;
	}


}






























/*
package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

*/
/**
 * @Description 退款订单查询
 * @Author : zyf
 * @Date : 2021/11/25 10:10
 * @Version : 1.0
 *//*

@Slf4j
@Service("queryRefundOrderService")
public class QueryRefundOrderServiceImpl extends AbstractCommonReqService<QueryRefundOrderReqDto> {


	@Autowired(required = false)
	private OrderLogRefundMapper orderLogRefundMapper;

	@Override
	public void bizValidate(ApiReqDto request, QueryRefundOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryRefundOrderReqDto reqContentDto, Map<String, Object> context) {

		//查询退款主订单信息
		log.debug("请求订单中心查询退款订单信息：【请求源编号：{},外部退款订单号{},平台退款订单号{}】", request.getSourceId(), reqContentDto.getOutRfndOrdId(), reqContentDto.getRfndOrdId());
		OrderLogRefund orderLogRefund = new OrderLogRefund();
		if(reqContentDto.getRfndOrdId() != null){
			orderLogRefund = orderLogRefundMapper.selectById(reqContentDto.getRfndOrdId());
			if (null == orderLogRefund) {
				throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
			}
		}else{
			Map<String,Object> map = new HashMap<String,Object>();
			map.put("outOrderId",reqContentDto.getOutRfndOrdId());
			List<OrderLogRefund> orderLogRefundList = orderLogRefundMapper.selectByMap(map);
			if(orderLogRefundList.size() == 1){
				orderLogRefund = orderLogRefundList.get(0);
			}else if(orderLogRefundList.size() == 0){
				throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
			}else {
				throw new OrderPayDealException(OrderPayDealError.ORDER_SERVICE_ERROR);
			}
		}
		log.debug("收到订单中心返回的退款订单信息：【{}】", JSONObject.toJSON(orderLogRefund));

		//查询退款子订单信息
		log.debug("请求订单中心查询退款子订单信息：【父订单编号：{}】", orderLogRefund.getOrderId());
		Map<String,Object> subMap = new HashMap<String,Object>();
		subMap.put("prntOrderId",orderLogRefund.getOrderId());
		List<OrderLogRefund> subOrderLogRefundList = orderLogRefundMapper.selectByMap(subMap);
		log.debug("收到订单中心返回的退款子订单信息：【{}】", JSONObject.toJSON(subOrderLogRefundList));

		//组装退款订单查询返回信息
		QueryRefundOrderRespDto queryRefundOrderRespDto = pageQueryRefundOrderRespDto(orderLogRefund,subOrderLogRefundList);
		return ApiRespDto.success(ResponseDto.successResp(queryRefundOrderRespDto));
	}

	*/
/**
 * 组装退款订单查询返回信息
 *
 * @param orderLogRefund
 * @param subOrderLogRefundList
 *//*

	private QueryRefundOrderRespDto pageQueryRefundOrderRespDto(OrderLogRefund orderLogRefund,List<OrderLogRefund> subOrderLogRefundList) {
		QueryRefundOrderRespDto queryRefundOrderRespDto = new QueryRefundOrderRespDto();

		queryRefundOrderRespDto.setOutRfndOrdId(orderLogRefund.getOutOrderId());//外部退款订单号
		queryRefundOrderRespDto.setRfndOrdId(orderLogRefund.getOrderId());//平台退款订单号
		queryRefundOrderRespDto.setSource(orderLogRefund.getSource());//来源
		queryRefundOrderRespDto.setOperatorId(orderLogRefund.getOperatorId());//操作者编号
		queryRefundOrderRespDto.setOperatorName(orderLogRefund.getOperatorName());//操作者名称
		queryRefundOrderRespDto.setReason(orderLogRefund.getReason());//退款原因
		queryRefundOrderRespDto.setCreatedTime(orderLogRefund.getCreatedTime());//退款订单创建时间
		queryRefundOrderRespDto.setApplyAmt(orderLogRefund.getOrderShRefundAmt());//申请退款金额

		//计算已完成退款金额
		BigDecimal refundedAmt = new BigDecimal(0);

		queryRefundOrderRespDto.setOrderStatus(orderLogRefund.getOrderStatus());//订单状态

		//退款明细信息
		List<Map<String,Object>> rfndDetailList = new ArrayList<>();
		Map<String,Object> map = new JSONObject();
		for(OrderLogRefund subOrderLogRefund : subOrderLogRefundList){
			map.put("subRfndOrdId",subOrderLogRefund.getOrderId());//子退款单号
			map.put("orderId",subOrderLogRefund.getRefundOriOrderId());//原支付单订单号
			map.put("refundedAmt",subOrderLogRefund.getOrderShRefundAmt());//原订单支付金额
			//实际退款金额
			if(subOrderLogRefund.getOrderStatus() == "02"){
				map.put("refundedAmt",subOrderLogRefund.getOrderShRefundAmt());
				//已完成退款金额
				refundedAmt = refundedAmt.add(subOrderLogRefund.getOrderShRefundAmt());
			}else{
				map.put("refundedAmt",new BigDecimal(0));
			}
			map.put("refundStatus",subOrderLogRefund.getOrderStatus());//退款状态
			map.put("finishedTime",subOrderLogRefund.getCreatedTime());//退款完成时间
			rfndDetailList.add(map);
		}
		queryRefundOrderRespDto.setRefundedAmt(refundedAmt);//已完成退款金额
		queryRefundOrderRespDto.setRfndDetailList(rfndDetailList);
		return queryRefundOrderRespDto;
	}


}
*/
