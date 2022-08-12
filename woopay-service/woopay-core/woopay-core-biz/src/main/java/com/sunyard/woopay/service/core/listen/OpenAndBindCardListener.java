package com.sunyard.woopay.service.core.listen;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.channel.dto.notify.OpenAccOrBindCardNotifyDto;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import com.sunyard.woopay.service.core.service.AcctLogApplyService;
import com.sunyard.woopay.service.order.feign.ChydanAcctFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @author daoq.c
 * @description 开户/绑卡结果通知监听
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Component
public class OpenAndBindCardListener {

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctLogApplyService acctLogApplyService;


    /**
     * 监听通道开户/绑卡结果通知
     * @param message
     * @param channel
     * @throws IOException
     */
    @RabbitListener(bindings = @QueueBinding(
            key = "${mq.config.account_card_notify.queue.routeKey}",
            value = @Queue(value = "${mq.config.account_card_notify.queue.name}", durable = "true"),
            exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message", arguments = @Argument(name = "x-delayed-type", value = "direct"))))
    @RabbitHandler
    public void getOpenAccOrBindCardNotify(Message message, Channel channel) throws IOException {
        try {
            log.info("监听通道开户/绑卡结果通知消息:{}",new String(message.getBody()));
            MessageDto messageDto = JSONUtil.toBean(new String(message.getBody()),MessageDto.class);
            OpenAccOrBindCardNotifyDto notifyDto =JSONUtil.toBean(messageDto.getMessageData(),OpenAccOrBindCardNotifyDto.class);

            // 根据通道用户编号，查询电子账户
            AcctInfoMain acctInfoMain = acctInfoMainService.findOne("","","",notifyDto.getUserID()).getData();
            if(acctInfoMain == null){
                // 确认消息，从队列移除
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
                return;
            }
            // 根据交易编码，进行对应处理
            String status = null;
            String applyType = null;
            switch (notifyDto.getSourceTxCode()) {
                case "4601":
                    // 开户结果通知
                    applyType = AcctOpenProcessEnum.OPEN_APPLY.getCode();
                    if(StringUtils.equals(notifyDto.getStatus(), "30")){
                        status = AcctApplyStatusEnum.SUCCESS.getCode();
                    } else if(StringUtils.equals(notifyDto.getStatus(), "40")){
                        status = AcctApplyStatusEnum.FAILED.getCode();
                    } else {
                        return;
                    }
                    break;
                case "4611":
                    // 绑卡结果通知
                    applyType = AcctOpenProcessEnum.BIND_CARD.getCode();
                    if(StringUtils.equals(notifyDto.getBindingStatus(), "30")){
                        status = AcctApplyStatusEnum.SUCCESS.getCode();
                    } else if(StringUtils.equals(notifyDto.getStatus(), "40")){
                        status = AcctApplyStatusEnum.FAILED.getCode();
                    } else {
                        return;
                    }
                    break;
                case "4600":
                    // 影印件审核结果通知
                    applyType = AcctOpenProcessEnum.IMAGE_COLLECT.getCode();
                    if(StringUtils.isNotEmpty(notifyDto.getRejectImageType())){
                        status = AcctApplyStatusEnum.FAILED.getCode();
                    } else {
                        status = AcctApplyStatusEnum.SUCCESS.getCode();
                    }
                    break;
                default:
                    // 确认消息，从队列移除
                    channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
                    return;
            }
            // 查询开户申请流水，并校验状态是否已更新
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("blng_src_id", acctInfoMain.getBlngSrcId());
            queryWrapper.eq("blng_src_tp", acctInfoMain.getBlngSrcTp());
            queryWrapper.eq("gallery_id", acctInfoMain.getGalleryId());
            queryWrapper.eq("apply_type", applyType);
            queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
            AcctLogApply acctLogApply = acctLogApplyService.getOne(queryWrapper);
            if(acctLogApply == null
                    || StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())
                    || StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.FAILED.getCode())){
                // 确认消息，从队列移除
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
                return;
            }
            // 更新开户申请流水
            acctLogApply.setGalleryBackOtherData(new String(message.getBody()));
            acctLogApply.setApplyStatus(status);
            acctLogApplyService.updateById(acctLogApply);

        } catch (Exception e) {
            //重新回到队列
            //requeue =true 重回队列，false 丢弃
            channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
        }
    }
}
