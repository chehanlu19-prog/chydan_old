package com.sunyard.woopay.service.channel.cpcn.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.TradeAuthNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import com.sunyard.woopay.service.channel.cpcn.tools.PageMessageTool;
import com.sunyard.woopay.service.channel.dto.notify.AuthTypeItem;
import com.sunyard.woopay.service.channel.dto.notify.TradeAuthNotifyDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import payment.api.notice.Notice4608Request;

import java.util.ArrayList;

/**
 * @ClassName: CpcnNotifyServiceCardImpl
 * @PackageName: com.sunyard.woopay.service.channel.cpcn.service.impl
 * @Description: 交易权限开通情况通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/8 19:42
 * @Version: V1.0
 */
@Slf4j
@Service("4608")
@Qualifier
public class TradeAuthNotifyServiceImpl implements NotifyService {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private TradeAuthNotifyQueueConfig config;

	@Autowired
	private MqExchangeConfig mqExchangeConfig;

    @Override
    public void execute(Document document) throws Exception {

		//获取请求实体
		Notice4608Request notice4608Request = new Notice4608Request(document);
		log.info("接收到的参数实体={}",JSONUtil.toJsonStr(notice4608Request));
		TradeAuthNotifyDto tradeAuthNotifyDto = new TradeAuthNotifyDto();
		//转为通知发送实体
		tradeAuthNotifyDto.setUserID(notice4608Request.getUserID());
		if (notice4608Request.getAuthInfoList().size() > 0) {
			ArrayList<AuthTypeItem> authInfoList = new ArrayList<>();
			ArrayList<payment.api.vo.AuthTypeItem> list = notice4608Request.getAuthInfoList();
			for (int i = 0; i < list.size(); i++) {
				AuthTypeItem authTypeItem = new AuthTypeItem();
				payment.api.vo.AuthTypeItem authTypeItem1 = list.get(i);
				BeanUtils.copyProperties(authTypeItem1, authTypeItem);
				authInfoList.add(authTypeItem);
			}
			tradeAuthNotifyDto.setAuthInfoList(authInfoList);
		}
		String message = JSONUtil.toJsonStr(tradeAuthNotifyDto);
		//组装队列消息
		String messageDto = new PageMessageTool().pageMessageDto(message);
		log.info("发送通知json数据={}",messageDto);
		//发送通知消息
		rabbitService.send(messageDto, mqExchangeConfig.getExchangeName(), config.getRouteKey());
	}
}
