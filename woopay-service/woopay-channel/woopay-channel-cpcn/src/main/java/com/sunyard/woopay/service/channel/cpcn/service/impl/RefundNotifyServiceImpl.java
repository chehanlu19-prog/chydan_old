package com.sunyard.woopay.service.channel.cpcn.service.impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.mq.servcie.RabbitService;
import com.sunyard.woopay.service.channel.cpcn.config.MqExchangeConfig;
import com.sunyard.woopay.service.channel.cpcn.config.RefundNotifyQueueConfig;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import com.sunyard.woopay.service.channel.cpcn.tools.PageMessageTool;
import com.sunyard.woopay.service.channel.dto.notify.RefundNotifyDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import payment.api.notice.Notice5028Request;

/**
 * @ClassName: CpcnNotifyServiceCardImpl
 * @PackageName: com.sunyard.woopay.service.channel.cpcn.service.impl
 * @Description: 退款结果通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/8 19:42
 * @Version: V1.0
 */
@Slf4j
@Service("5028")
@Qualifier
public class RefundNotifyServiceImpl implements NotifyService {

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private RefundNotifyQueueConfig config;

	@Autowired
	private MqExchangeConfig mqExchangeConfig;

    @Override
    public void execute(Document document) throws Exception {

		//获取请求实体
		Notice5028Request notice5028Request = new Notice5028Request(document);
		log.info("接收到的参数实体={}",JSONUtil.toJsonStr(notice5028Request));
		RefundNotifyDto refundNotifyDto = new RefundNotifyDto();
		//转为通知发送实体
		BeanUtils.copyProperties(notice5028Request,refundNotifyDto);
		if(StringUtils.isNotEmpty(notice5028Request.getAmount())){
			String amount = NumberUtils.centToYuanAsString(notice5028Request.getAmount());
			refundNotifyDto.setAmount(amount);
		}
		if(StringUtils.isNotEmpty(notice5028Request.getCancelAmount())){
			String cancelAmount = NumberUtils.centToYuanAsString(notice5028Request.getCancelAmount());
			refundNotifyDto.setCancelAmount(cancelAmount);
		}
		if(StringUtils.isNotEmpty(notice5028Request.getReturnPayeeUserFee())){
			String returnPayeeUserFee = NumberUtils.centToYuanAsString(notice5028Request.getReturnPayeeUserFee());
			refundNotifyDto.setReturnPayeeUserFee(returnPayeeUserFee);
		}
		String message = JSONUtil.toJsonStr(refundNotifyDto);
		//组装队列消息
		String messageDto = new PageMessageTool().pageMessageDto(message);
		log.info("发送通知json数据={}",messageDto);
		//发送通知消息
		rabbitService.send(messageDto, mqExchangeConfig.getExchangeName(), config.getRouteKey());
	}
}
