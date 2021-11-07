package com.sunyard.woopay.service.message.service.impl;

import cn.hutool.json.JSONUtil;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.service.message.dto.MessageNotify;
import com.sunyard.woopay.service.message.dto.MessageNotifyResult;
import com.sunyard.woopay.service.message.service.SendMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wd
 * @program: woopay
 * @description: 从队列中读取消息
 * @date 2021-03-16 09:04:31
 * @Version 1.0
 */
@Slf4j
@Service
public class ReadMessageFromQueueServiceImpl {


    @Autowired
    private SendMessageService sendMessageService;

    @Autowired
    private SendMessageToQueueServiceImpl sendMessageToQueueService;

    /**
     * 读取消息并通知
     *
     * @param messageNotify
     * @param channel
     * @param message
     */
    @RabbitListener(queues = "${notify.queue.name}")
    public void notify(MessageNotify messageNotify, Channel channel, Message message) {
        try {
            log.info("收到消息:{}", JSONUtil.toJsonStr(messageNotify));
            // 移除消息
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            // 监听到消息后先发送消息
            MessageNotifyResult sendOutResult = sendMessageService.sendOut(messageNotify);
            // 消息发送成功后从队列中移除
            if (sendOutResult.isResult()) {
                return;
            }
            log.info("消息发送失败");
            // 消息发送失败根据重试规则决定是否重试
            boolean retry = sendMessageService.retry(messageNotify);
            if (!retry) {
                return;
            }
            log.info("开启重试");
            // 是否剩余重试次数
            boolean retryCount = sendMessageService.retryCountResidue(messageNotify);
            // 没有剩余重试次数, 更新数据库通知失败
            if(!retryCount){
                sendMessageService.failTask(messageNotify.getMessageEventNotifyTask());
                return;
            }
            log.info("存在重试次数");
            // 下次通知时间 单位为秒
            int nextTime = sendMessageService.getNextNotifyTime(messageNotify);
            sendMessageToQueueService.send(messageNotify, nextTime * 1000);
        } catch (Exception e) {
            // 是否剩余重试次数
            boolean retryCount = sendMessageService.retryCountResidue(messageNotify);
            if(retryCount){
                log.error("处理通知消息异常,重新放回队列,延时{}秒处理:",messageNotify.getNotifyCount()*10, e);
                sendMessageToQueueService.send(messageNotify, messageNotify.getNotifyCount()*10*1000);
            }else{
                sendMessageService.failTask(messageNotify.getMessageEventNotifyTask());
            }
        }
    }
}
