package com.sunyard.woopay.service.core.listen;

import cn.hutool.json.JSONUtil;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.dto.AutoWithMessageDto;
import com.sunyard.woopay.service.core.manager.AutoWithdrawManager;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * @author hwx
 * @description TODO
 * @createTime 2023/06/27 9:09
 */
@Slf4j
@Service
public class AutoWithdrawListener {

    @Autowired
    private AutoWithdrawManager autoWithdrawManager;
    @Resource
    private OrderLogFundService orderLogFundService;

    @RabbitListener(bindings = @QueueBinding(
            key = "${mq.config.auto_withdraw.queue.routeKey}",
            value = @Queue(value = "${mq.config.auto_withdraw.queue.name}", durable = "true"),
            exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message",
                    arguments = @Argument(name = "x-delayed-type", value = "direct"))))
    @RabbitHandler
    public void sendWithdrawCpcn(Channel channel, Message message) throws IOException {
        log.info("接收到自动提现预下单通知消息:{}", new String(message.getBody()));
        AutoWithMessageDto dto = JSONUtil.toBean(new String(message.getBody()), AutoWithMessageDto.class);
        log.info("监听队列中消息,【{}】", dto);
        if (dto == null) {
            log.error("队列中消息内容不存在！！！");
            return;
        }
        try {
            //处理消息
            OrderLogFund orderLogFund=orderLogFundService.getById(dto.getFundOrderId());
            if("0".equals(orderLogFund.getOrderStatus())){
                log.info("提现订单状态为已下单");
                autoWithdrawManager.withdrawRequestChannel(orderLogFund);
            }
            // 确认消息，从队列移除
            log.info("提现订单状态已处理");
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
        } catch (Exception e) {
            //重新回到队列
            channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
        }
    }
}

