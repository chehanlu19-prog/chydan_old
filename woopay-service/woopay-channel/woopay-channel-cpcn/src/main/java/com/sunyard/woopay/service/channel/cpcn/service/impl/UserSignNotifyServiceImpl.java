package com.sunyard.woopay.service.channel.cpcn.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.UserSignNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import com.sunyard.woopay.service.channel.cpcn.tools.PageMessageTool;
import com.sunyard.woopay.service.channel.dto.notify.UserSignNotifyDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import payment.api.notice.Notice7709Request;

/**
 * @ClassName: CpcnNotifyServiceCardImpl
 * @PackageName: com.sunyard.woopay.service.channel.cpcn.service.impl
 * @Description: 用户签约成功后台通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/8 19:42
 * @Version: V1.0
 */
@Slf4j
@Service("7709")
@Qualifier
public class UserSignNotifyServiceImpl implements NotifyService {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private UserSignNotifyQueueConfig config;

	@Autowired
	private MqExchangeConfig mqExchangeConfig;

    @Override
    public void execute(Document document) throws Exception {

		//获取请求实体
		Notice7709Request notice7709Request = new Notice7709Request(document);
		log.info("接收到的参数实体={}",JSONUtil.toJsonStr(notice7709Request));
		UserSignNotifyDto userSignNotifyDto = new UserSignNotifyDto();
		//转为通知发送实体
		BeanUtils.copyProperties(notice7709Request,userSignNotifyDto);
		String message = JSONUtil.toJsonStr(userSignNotifyDto);
		//组装队列消息
		String messageDto = new PageMessageTool().pageMessageDto(message);
		log.info("发送通知json数据={}",messageDto);
		//发送通知消息
		rabbitService.send(messageDto, mqExchangeConfig.getExchangeName(), config.getRouteKey());
	}
}
