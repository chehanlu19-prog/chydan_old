package com.sunyard.woopay.service.order.service.Impl;

import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.order.config.CustRefundNotifyQueueConfig;
import com.sunyard.woopay.service.order.config.MqExchangeConfig;
import com.sunyard.woopay.service.order.service.NotifyService;
import com.sunyard.woopay.service.order.tool.PageMessageTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * @ClassName: SendNotifyManager
 * @Deescription: 客户退款通知退款通知
 * @Author: guangw.dang
 * @Date: 2021/12/21 11:10
 * @Version: V1.0
 **/
@Slf4j
@Service("cust")
@Qualifier
public class CustRefundSendNotifyImpl implements NotifyService {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private CustRefundNotifyQueueConfig config;

	@Autowired
	private MqExchangeConfig mqExchangeConfig;

	@Override
	public void sendMessage(String message){
		//组装队列消息
		String messageDto = PageMessageTool.pageMessageDto(message);
		log.info("发送通知json数据={}",messageDto);
		//发送通知消息
		rabbitService.send(messageDto, mqExchangeConfig.getExchangeName(), config.getRouteKey());
	}
}
