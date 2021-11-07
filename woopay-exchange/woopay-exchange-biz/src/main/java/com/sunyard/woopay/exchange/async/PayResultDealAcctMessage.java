package com.sunyard.woopay.exchange.async;

import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.CommonException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.exchange.rabbitmq.config.RabbitDelayConfig;
import com.sunyard.woopay.exchange.rabbitmq.service.RabbitService;
import com.sunyard.woopay.exchange.token.util.JsonUtils;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.QueueErrorLog;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 支付结果处理----账户系统
 * @date 2021-04-07 10:55:28
 * @Version 1.0
 */
@Slf4j
@Component
public class PayResultDealAcctMessage {

	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired
	private ApplicationApi applicationApi;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired
	private RabbitDelayConfig rabbitDelayConfig;

	@Autowired
	private RabbitService rabbitService;

	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${order.direct4.exchange.name}")
	private String exchangeName;

	@Value("${order.direct4.report.key}")
	private String routeKey;

	@Value("${order.direct4.queue.name}")
	private String queueName;

	@Value("${order.maxRetries}")
	private int maxRetries;

	@RabbitListener(queues="${order.direct4.queue.name}")
	@RabbitHandler
	public void dealPayResultStatusByAccount(MessageDto messageDto, Channel channel, Message message) throws IOException {
		try {
			log.info("===========================================收到账户服务返回支付账户处理成功的队列中的消息:{}", JsonUtils.toJsonString(messageDto));
			List<OrderStatusDealDto> orderStatusDealDtos = JsonUtils.jsonStrToBean(messageDto.getMessageData(), List.class);
			if(orderStatusDealDtos == null || orderStatusDealDtos.size()==0){
				log.error("收到账户服务的队列信息数据不存在！");
				throw new CommonException("GET_MESSAGE_IS_NULL","获取到的队列中的数据为空！");
			}
			List<OrderStatusDealDto> orderStatusDealDtoList = new ArrayList<>();
			for(int i=0;i<orderStatusDealDtos.size();i++){
				OrderStatusDealDto orderStatusDealDto= ConvertUtils.convertData(orderStatusDealDtos.get(i), OrderStatusDealDto.class);
				//消息参数校验
				orderStatusDealDto.validateParam();
				//组装更新后的订单信息集（根据账户服务放回的订单记账结果更新其订单的记账状态及记账流水号等）
				ResponseDto responseDto = woopayOrderFeign.updateOrdersAcctStatus(orderStatusDealDto,SecurityConstants.FROM_IN);
				if(responseDto == null){
					log.error("订单服务不可用！");
					orderStatusDealDtoList.add(orderStatusDealDto);
					continue;
				}
				if(!responseDto.isSuccess()){
					log.error("订单服务系统异常！异常原因：{}",responseDto.getSubMsg());
					orderStatusDealDtoList.add(orderStatusDealDto);
					continue;
				}
				boolean updateResult = (boolean) responseDto.getBizContent();
				if(!updateResult){
					log.error("记账状态更新失败！");
					orderStatusDealDtoList.add(orderStatusDealDto);
					continue;
				}
			}
			if(orderStatusDealDtoList.size()==0){
				log.info("记账状态更新成功！移除该条消息");
				channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
				return;
			}else{
				String messageDate = JsonUtils.toJsonString(orderStatusDealDtoList);
				messageDto.setMessageData(messageDate);
				// 从队列移除
				channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
				// 重新放入队列
				Exception e = new Exception("订单服务异常");
				retryToMq(messageDto, (RuntimeException) e);
			}

		} catch (RuntimeException e){
			log.error("处理记账结果流程出现运行超时异常！异常信息：",e.getMessage());
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			// 重新放入队列
			retryToMq(messageDto,e);
		} catch (Exception e){
			// 不可重试
			log.error("处理记账结果队列信息失败，data:{}", messageDto.getMessageId(), e);
			// 从队列移除
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库", JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
		}
		log.info("异步接收处理队列消息完毕！");
	}

	/**
	 * 组装异常队列信息
	 * @param e
	 * @param messageDto
	 * @return
	 */
	private QueueErrorLog pageQueueErrorLog(Exception e, MessageDto messageDto,String queueName) {
		QueueErrorLog queueErrorLog = new QueueErrorLog();
		queueErrorLog.setId(sequence.nextNo());
		queueErrorLog.setQueueName(queueName);
		queueErrorLog.setErrorCode(e.toString().substring(0,120));
		queueErrorLog.setErrorMsg(e.getMessage());
		queueErrorLog.setCreateTime(LocalDateTime.now());
		queueErrorLog.setMessage(JsonUtils.toJsonString(messageDto));
		return queueErrorLog;
	}

	/**
	 * 重新放入队列，延时模式
	 * @param messageDto
	 * @param e
	 */
	private void retryToMq(MessageDto messageDto, RuntimeException e){
		// 存放队列（延迟处理）
		int notifyCount = messageDto.getNotifyCount();
		if(notifyCount>maxRetries){
			// 从队列移除
			QueueErrorLog queueErrorLog = pageQueueErrorLog(e,messageDto,queueName);
			log.info("已经移除队列中的该条信息，即将将队列中的异常消息内容{}记录入库", JsonUtils.toJsonString(queueErrorLog));
			txnBaseFeign.saveQueueErrorLog(queueErrorLog,SecurityConstants.FROM_IN);
			return;
		}
		notifyCount ++;
		messageDto.setNotifyCount(notifyCount);
		// 延时时间
		Integer delayTime = rabbitDelayConfig.compensationRule().get(messageDto.getNotifyCount());
		rabbitService.sendMsgDelay(
				exchangeName,
				routeKey, messageDto, delayTime);
	}
}