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
import com.sunyard.woopay.service.channel.dto.notify.MchInPartNotifyDto;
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
 * @description 商户进件结果监听
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Component
public class MchInPartResultListener {

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctLogApplyService acctLogApplyService;

    @Autowired
    private ChydanAcctFeign chydanAcctFeign;

    /**
     * 商户进件结果监听
     * @param message
     * @param channel
     * @throws IOException
     */
    @RabbitListener(bindings = @QueueBinding(
            key = "${mq.config.mch_in_part_notify.queue.routeKey}",
            value = @Queue(value = "${mq.config.mch_in_part_notify.queue.name}", durable = "true"),
            exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message", arguments = @Argument(name = "x-delayed-type", value = "direct"))))
    @RabbitHandler
    public void getMchInPartNotify(Message message, Channel channel) throws IOException {
        try {
            log.info("监听商户进件结果通知消息:{}",new String(message.getBody()));
            // 解析通知消息
            MessageDto messageDto = JSONUtil.toBean(new String(message.getBody()),MessageDto.class);
            MchInPartNotifyDto mchInPartNotifyDto =JSONUtil.toBean(messageDto.getMessageData(),MchInPartNotifyDto.class);

            // 根据通道用户编号，查询电子账户
            AcctInfoMain acctInfoMain = acctInfoMainService.findOne("","","",mchInPartNotifyDto.getUserID()).getData();
            if(acctInfoMain == null){
                // 确认消息，从队列移除
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
                return;
            }
            // 查询进件用户，并校验是否已经完成进件状态更新
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("blng_src_id", acctInfoMain.getBlngSrcId());
            queryWrapper.eq("blng_src_tp", acctInfoMain.getBlngSrcTp());
            queryWrapper.eq("gallery_id", acctInfoMain.getGalleryId());
            queryWrapper.eq("apply_type", AcctOpenProcessEnum.INTO_PIECE_APPLY.getCode());
            queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
            AcctLogApply acctLogApply = acctLogApplyService.getOne(queryWrapper);
            if(acctLogApply == null
                    || StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())
                    || StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.FAILED.getCode())){
                // 确认消息，从队列移除
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
                return;
            }
            // 判断商户进件结果通知状态，更新进件流水
            if(StringUtils.equals(mchInPartNotifyDto.getStatus(),"40") && StringUtils.equals(mchInPartNotifyDto.getAuthStatus(),"20")){
                acctInfoMain.setStatus("00");
                chydanAcctFeign.updateAcct(acctInfoMain);
                // 更新申请流水记录
                acctLogApply.setGalleryBackOtherData(new String(message.getBody()));
                acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
                acctLogApplyService.update(acctLogApply);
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
