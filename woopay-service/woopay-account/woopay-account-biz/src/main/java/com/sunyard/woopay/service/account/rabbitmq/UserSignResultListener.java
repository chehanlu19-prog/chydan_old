package com.sunyard.woopay.service.account.rabbitmq;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.account.service.AcctLogApplyService;
import com.sunyard.woopay.service.channel.dto.notify.UserSignNotifyDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @author daoq.c
 * @description 用户签约结果监听
 * @createTime 2022/01/19 15:10
 */
@Slf4j
@Component
public class UserSignResultListener {

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    /**
     * 监听用户签约结果通知
     * @param message
     * @param channel
     * @throws IOException
     */
    @RabbitListener(bindings = @QueueBinding(
            key = "${mq.config.user_sign_notify.queue.routeKey}",
            value = @Queue(value = "${mq.config.user_sign_notify.queue.name}", durable = "true"),
            exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message", arguments = @Argument(name = "x-delayed-type", value = "direct"))))
    @RabbitHandler
    public void getUserSignNotify(Message message, Channel channel) throws IOException {
        try {
            log.info("接收到用户签约结果通知消息:{}",new String(message.getBody()));
            MessageDto messageDto = JSONUtil.toBean(new String(message.getBody()),MessageDto.class);
            UserSignNotifyDto notifyDto =JSONUtil.toBean(messageDto.getMessageData(),UserSignNotifyDto.class);

            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("gallery_req_id", notifyDto.getApplyNo());
            queryWrapper.eq("apply_type", AcctOpenProcessEnum.SIGN_APPLY.getCode());
            queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
            AcctLogApply acctLogApply = acctLogApplyService.getOne(queryWrapper);
            if(acctLogApply == null
                    || StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())
                    || StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.FAILED.getCode())){
                // 确认消息，从队列移除
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
                return;
            }
            // 签约成功
            if(StringUtils.equals(notifyDto.getStatus(), "20")){
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
                acctLogApply.setGalleryBackOtherData(JSONUtil.toJsonStr(notifyDto));
                acctLogApplyService.updateById(acctLogApply);
                // 确认消息，从队列移除
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
            }
        } catch (Exception e) {
            //重新回到队列
            //requeue =true 重回队列，false 丢弃
            channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
        }
    }
}
