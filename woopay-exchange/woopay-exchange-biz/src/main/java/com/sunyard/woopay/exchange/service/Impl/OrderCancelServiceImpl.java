package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.TradeStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.exchange.dto.CancelOrderReqDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.po.OrdLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 订单撤销实现类
 * @date 2021-03-02 15:47:52
 */
@Slf4j
@Service( "orderCancelService" )
public class OrderCancelServiceImpl extends AbstractCommonReqService<CancelOrderReqDto> {


	@Autowired
	private WoopayOrderFeign orderServiceFeign;


	@Override
	public void bizValidate(ApiReqDto request, CancelOrderReqDto reqContentDto, Map<String, Object> context) {
		//校验订单是否存在
		log.debug("请求订单服务查询主订单信息：【系统编号：{},请求订单号：{}】" , request.getSourceId(),reqContentDto.getReqOrdId());
		OrdLog ordLog = orderServiceFeign.findOneByReq(request.getSourceId(),reqContentDto.getReqOrdId()).getBizContent();
		log.debug("收到订单服务返回的主订单信息：【{}】" , JSONObject.toJSON(ordLog));
		if(null == ordLog){
			throw new OrderPayDealException(OrderPayDealError.ORDER_LOG_NO_ERROR);
		}
		//主订单中交易状态为初始状态和等待支付状态都可以进行撤单操作
		if(TradeStatusEnum.INIT.getCode().equals(ordLog.getTxnStatus()) ||TradeStatusEnum.SUCCESS.getCode().equals(ordLog.getTxnStatus())){

		}



	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, CancelOrderReqDto reqContentDto, Map<String, Object> context) {
		return null;
	}
}
