package com.sunyard.woopay.service.core.listen;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.channel.dto.notify.TradeAuthNotifyDto;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.service.core.manager.TradeAuthManager;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @version 1.0
 * @Description 交易权限开通情况通知
 * @Author: lvzhen
 * @Date: 2022/7/26 11:30
 */
@Slf4j
@Component
public class TradeAuthResultListener {

	@Autowired
	private AcctInfoMainService acctInfoMainService;

	@Autowired
	private TradeAuthManager tradeAuthManager;

	/**
	 * 交易权限开通情况通知
	 * :收到此结果，说明影像上传结果更新成成功。然后将开通权限更新到账户信息中。
	 *
	 * @param message
	 * @param channel
	 * @throws IOException
	 */
	@RabbitListener(bindings = @QueueBinding(
			key = "${mq.config.trade_auth_notify.queue.routeKey}",
			value = @Queue(value = "${mq.config.trade_auth_notify.queue.name}", durable = "true"),
			exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message",
					arguments = @Argument(name = "x-delayed-type", value = "direct"))))
	@RabbitHandler
	public void getUserSignNotify(Message message, Channel channel) throws IOException {
		try {
			log.info("交易权限开通情况通知:{}", new String(message.getBody()));
			MessageDto messageDto = JSONUtil.toBean(new String(message.getBody()), MessageDto.class);
			TradeAuthNotifyDto notifyDto = JSONUtil.toBean(messageDto.getMessageData(), TradeAuthNotifyDto.class);

			// 根据通道用户编号，查询电子账户
			R<AcctInfoMainDto> r = acctInfoMainService.findOne(null,null,null,notifyDto.getUserID());
			if (r == null || r.isFail()) {
				// 确认消息，从队列移除
				log.info("用户【{}】在账户信息表中不存在，", notifyDto.getUserID());
				channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
				return;
			}
			tradeAuthManager.dealAuth(notifyDto,r.getData());

			// 确认消息，从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
		} catch (Exception e) {
			//重新回到队列
			//requeue =true 重回队列，false 丢弃
			channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
		}
	}
}
