package com.sunyard.woopay.service.channel.cpcn.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.PayNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import com.sunyard.woopay.service.channel.cpcn.tools.PageMessageTool;
import com.sunyard.woopay.service.channel.dto.notify.PayNotifyDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import payment.api.notice.Notice5018Request;

/**
 * @ClassName: CpcnNotifyServiceCardImpl
 * @PackageName: com.sunyard.woopay.service.channel.cpcn.service.impl
 * @Description: 支付结果通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/8 19:42
 * @Version: V1.0
 */
@Slf4j
@Service("5018")
@Qualifier
public class PayNotifyServiceImpl implements NotifyService {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private PayNotifyQueueConfig config;

	@Autowired
	private MqExchangeConfig mqExchangeConfig;

    @Override
    public void execute(Document document) throws Exception {

		//获取请求实体
		Notice5018Request notice5018Request = new Notice5018Request(document);
		log.info("接收到的参数实体={}",JSONUtil.toJsonStr(notice5018Request));
		PayNotifyDto payNotifyDto = new PayNotifyDto();
		//转为通知发送实体
		BeanUtils.copyProperties(notice5018Request,payNotifyDto);
		if(StringUtils.isNotEmpty(notice5018Request.getAmount())){
			String amount = NumberUtils.centToYuanAsString(notice5018Request.getAmount());
			payNotifyDto.setAmount(amount);
		}
		if(StringUtils.isNotEmpty(notice5018Request.getAvailableSplitAmount())){
			String availableSplitAmount = NumberUtils.centToYuanAsString(notice5018Request.getAvailableSplitAmount());
			payNotifyDto.setAvailableSplitAmount(availableSplitAmount);
		}
		if(StringUtils.isNotEmpty(notice5018Request.getPayeeUserFee())){
			String payeeUserFee = NumberUtils.centToYuanAsString(notice5018Request.getPayeeUserFee());
			payNotifyDto.setPayeeUserFee(payeeUserFee);
		}
		if(StringUtils.isNotEmpty(notice5018Request.getPayerUserFee())){
			String payerUserFee = NumberUtils.centToYuanAsString(notice5018Request.getPayerUserFee());
			payNotifyDto.setPayerUserFee(payerUserFee);
		}
		String message = JSONUtil.toJsonStr(payNotifyDto);
		//组装队列消息
		String messageDto = new PageMessageTool().pageMessageDto(message);
		log.info("发送通知json数据={}",messageDto);
		//发送通知消息
		rabbitService.send(messageDto, mqExchangeConfig.getExchangeName(), config.getRouteKey());
	}
}
