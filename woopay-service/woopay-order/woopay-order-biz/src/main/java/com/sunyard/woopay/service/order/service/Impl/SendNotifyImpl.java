package com.sunyard.woopay.service.order.service.Impl;

import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.order.config.BizOrderNotifyQueueConfig;
import com.sunyard.woopay.service.order.config.MqExchangeConfig;
import com.sunyard.woopay.service.order.service.NotifyService;
import com.sunyard.woopay.service.order.tool.PageMessageTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * @ClassName: SendNotifyManager
 * @PackageName: com.sunyard.woopay.service.order.manager
 * @Deescription: TODO
 * @Author: zhix.huang
 * @Date: 2021/12/21 11:10
 * @Version: V1.0
 **/
@Slf4j
@Service
@Qualifier
public class SendNotifyImpl implements NotifyService {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private BizOrderNotifyQueueConfig config;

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
