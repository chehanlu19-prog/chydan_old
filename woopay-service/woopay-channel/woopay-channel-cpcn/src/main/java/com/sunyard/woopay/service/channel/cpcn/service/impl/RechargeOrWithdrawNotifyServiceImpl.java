package com.sunyard.woopay.service.channel.cpcn.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.RechargeOrWithdrawNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.notify.OpenAccOrBindCardDto;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import com.sunyard.woopay.service.channel.cpcn.tools.PageMessageTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import payment.api.notice.Notice4658Request;
import payment.api.notice.NoticeRequest;

/**
 * @ClassName: CpcnNotifyServiceCardImpl
 * @PackageName: com.sunyard.woopay.service.channel.cpcn.service.impl
 * @Description: 充值/提现结果通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/8 19:42
 * @Version: V1.0
 */
@Slf4j
@Service("4658")
@Qualifier
public class RechargeOrWithdrawNotifyServiceImpl implements NotifyService {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private RechargeOrWithdrawNotifyQueueConfig config;

	@Autowired
	private MqExchangeConfig mqExchangeConfig;

    @Override
    public void execute(NoticeRequest noticeRequest) throws Exception {

		//获取请求实体
		Notice4658Request notice4658Request = new Notice4658Request(noticeRequest.getDocument());
		log.info("接收到的参数实体={}",JSONUtil.toJsonStr(notice4658Request));
		OpenAccOrBindCardDto openAccOrBindCardDto = new OpenAccOrBindCardDto();
		//转为通知发送实体
		BeanUtils.copyProperties(noticeRequest,openAccOrBindCardDto);
		String message = JSONUtil.toJsonStr(openAccOrBindCardDto);
		//组装队列消息
		String messageDto = new PageMessageTool().pageMessageDto(message);
		//发送通知消息
		rabbitService.send(messageDto, mqExchangeConfig.getExchangeName(), config.getRouteKey());
	}
}
