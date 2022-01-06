package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.data.entity.OrderLogWithdraw;
import com.sunyard.woopay.data.mapper.OrderLogWithdrawMapper;
import com.sunyard.woopay.exchange.dto.QueryWithdrawReqDto;
import com.sunyard.woopay.exchange.dto.QueryWithdrawRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 提现查询
 * @Author : zyf
 * @Date : 2021/11/28 09:53
 * @Version : 1.0
 */
@Slf4j
@Service("queryWithdrawService")
public class QueryWithdrawServiceImpl extends AbstractCommonReqService<QueryWithdrawReqDto> {


	@Autowired(required = false)
	private OrderLogWithdrawMapper orderLogWithdrawMapper;

	@Override
	public void bizValidate(ApiReqDto request, QueryWithdrawReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryWithdrawReqDto reqContentDto, Map<String, Object> context) {
		//去订单中心查询提现订单
		log.debug("请求订单服务查询提现订单信息：【外部订单号{},平台订单号{}】",reqContentDto.getWithdrawId(), reqContentDto.getOutWithdrawId());
		Map<String,Object> map = new HashMap<String,Object>();
		map.put("orderId",reqContentDto.getWithdrawId());
		map.put("outOrderId",reqContentDto.getOutWithdrawId());
		List<OrderLogWithdraw> orderLogWithdrawList = orderLogWithdrawMapper.selectByMap(map);
		if(orderLogWithdrawList.size() == 0){
			throw new OrderPayDealException(OrderPayDealError.ORDER_NO_ERROR);
		}
		OrderLogWithdraw orderLogWithdraw = orderLogWithdrawList.get(0);
		log.debug("收到订单服务返回的支付订单信息：【{}】", JSONObject.toJSON(orderLogWithdraw));
		//组装提现订单查询返回信息
		QueryWithdrawRespDto queryWithdrawRespDto = new QueryWithdrawRespDto();
		queryWithdrawRespDto.setOutWithdrawId(orderLogWithdraw.getOutOrderId());//外部提现订单号
		queryWithdrawRespDto.setWithdrawId(orderLogWithdraw.getOrderId());//提现订单号
		queryWithdrawRespDto.setAmt(orderLogWithdraw.getAmt());//提现金额
		queryWithdrawRespDto.setStatus(orderLogWithdraw.getOrderStatus());//交易状态
		queryWithdrawRespDto.setCreatedTime(orderLogWithdraw.getCreatedTime());//提现订单创建时间
		return ApiRespDto.success(ResponseDto.successResp(queryWithdrawRespDto));
	}



}
