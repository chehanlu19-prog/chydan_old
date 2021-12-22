package com.sunyard.woopay.service.account.listener;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.MessageProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Created by Administrator on 2021/12/21 0021.
 */
@Slf4j
@Component
public class MqListenerDemo {

    /**
     * @RabbitListener 监听队列名
     * @param message
     * @param channel
     */
//    @RabbitListener(queues = "${mq.config.mch_in_part_notify.queue.name}")
//    @RabbitHandler
    public void test(Message message, Channel channel){
        try {
            System.out.println(JSONUtil.toJsonStr(message));

            // 确认消息，从队列移除
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);

            // 重新发送消息到队尾
            channel.basicPublish(message.getMessageProperties().getReceivedExchange(),
                    message.getMessageProperties().getReceivedRoutingKey(), MessageProperties.PERSISTENT_TEXT_PLAIN,
                    JSON.toJSONBytes(new Object()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
