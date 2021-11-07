package com.sunyard.woopay.service.account.listener;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AsyncFunctionFlagEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.config.RuleConfig;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundProvideRespDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.handler.RefundAcctHandler;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.ResultRabbitConfig;
import com.sunyard.woopay.service.account.rabbitmq.config.TradeRabbitConfig;
import com.sunyard.woopay.service.account.service.*;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 20:29
 * @Description: 退款下账结果轮询
 */
@Slf4j
@Component
public class PollRefundVirtualRabbitListener {

    @Autowired
    private RuleConfig ruleConfig;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ResultRabbitConfig rabbitDirectConfig;

    @Autowired
    private TradeRabbitConfig tradeRabbitDirectConfig;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private RefundAcctHandler refundAcctHandler;

    @Autowired
    private VAcctRefundLogService vAcctRefundLogService;

    @Autowired
    private VAcctRefundRechargeLogService vAcctRefundRechargeLogService;

    @Autowired
    private VAcctRefundConsumeLogService vAcctRefundConsumeLogService;

    /**
     * 监听队列
     * @param messageDto
     * @param channel
     * @param message
     * @throws IOException
     */
    @RabbitListener(queues="${account.poll.refund.queue.name}")
    @RabbitHandler
    public void pollRefundRabbitHandler(MessageDto messageDto, Channel channel, Message message) throws IOException {
        try {
            log.info("下账（退款）结果查询，监听队列收到：{}", messageDto);
            // 取出消息数据，取得记账主流水号
            JSONObject jsonObject = JSONObject.parseObject(messageDto.getMessageData());
            String refundId = jsonObject.getString("refundId");

            // 查询主记账流水，并判断是否已明确记账状态
            VAcctRefundLog vAcctRefundLog = vAcctRefundLogService.getOne(Wrappers.<VAcctRefundLog>lambdaQuery()
                            .eq(VAcctRefundLog::getRefundId, refundId));
            if (null == vAcctRefundLog
                    || StringUtils.equals(AcctStatusEnum.SUCCESS.getCode(), vAcctRefundLog.getStatus())
                    || StringUtils.equals(AcctStatusEnum.FAIL.getCode(), vAcctRefundLog.getStatus())){
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            switch (AcctTypeEnum.get(vAcctRefundLog.getAcctType())) {
                case GUARANTEE:
                    VAcctRefundConsumeLog vAcctRefundConsumeLog = vAcctRefundConsumeLogService.getOne(
                            Wrappers.<VAcctRefundConsumeLog>lambdaQuery()
                                    .eq(VAcctRefundConsumeLog::getRefundId, refundId)
                                    .eq(VAcctRefundConsumeLog::getStatus, AcctStatusEnum.INIT.getCode()));
                    // 调用查询接口
                    ResponseDto response1 = refundAcctHandler.queryRefundResult(vAcctRefundConsumeLog.getRefundConsumeId(), vAcctRefundConsumeLog.getRefBackId());
                    if(response1 == null || response1.getBizContent() == null){
                        throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
                    }
                    // 处理退款下账结果数据
                    handlerRefundConsumeResult(vAcctRefundLog, vAcctRefundConsumeLog, response1);
                    break;

                case IMMEDIATE:
                    VAcctRefundRechargeLog vAcctRefundRechargeLog = vAcctRefundRechargeLogService.getOne(
                            Wrappers.<VAcctRefundRechargeLog>lambdaQuery()
                                    .eq(VAcctRefundRechargeLog::getRefundId, refundId)
                                    .eq(VAcctRefundRechargeLog::getStatus, AcctStatusEnum.INIT.getCode()));

                    ResponseDto response2 = refundAcctHandler.queryRefundResult(vAcctRefundRechargeLog.getRefundRechargeId(), vAcctRefundRechargeLog.getRefBackId());
                    if(response2 == null || response2.getBizContent() == null){
                        throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
                    }
                    // 处理退款下账结果数据
                    handlerRefundRechargeResult(vAcctRefundLog, vAcctRefundRechargeLog, response2);
                    break;

                default:
                    // 订单类型传错，移除队列，写入异常表
                    throw new RuntimeException("未知类型的退款下账记录");
            }

        } catch (AccountException e) {
            log.error("下账（退款）结果查询失败，data:{}", messageDto.getMessageId(), e);
            // 从队列移除
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            // 重新放入队列
            retryToMq(messageDto);

        } catch (Exception e) {
            log.error("下账（退款）结果查询，执行失败：",  e);

        } finally {
            // 移除本次队列消息
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

    /**
     * 处理充值交易退款下账
     * @param vAcctRefundLog
     * @param vAcctRefundRechargeLog
     * @param responseDto
     */
    private void handlerRefundRechargeResult(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog, ResponseDto responseDto) {

        if(responseDto.isSuccess()){
            RefundProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), RefundProvideRespDto.class);
            vAcctRefundRechargeLog.setRefBackId(provideRespDto.getBackRefundId());
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    // 更新记账订单退款状态
                    vAcctRefundLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctRefundRechargeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctRefundRechargeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    break;
                case FAIL:
                    // 更新记账订单退款状态
                    vAcctRefundLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctRefundRechargeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctRefundRechargeLog.setErrMessage(provideRespDto.getFailReason());
                    vAcctRefundRechargeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    break;
                default:
                    break;
            }
        } else {
            // 明确失败
            vAcctRefundLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctRefundRechargeLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctRefundRechargeLog.setErrCode(responseDto.getSubCode());
            vAcctRefundRechargeLog.setErrMessage(responseDto.getSubMsg());
        }
        log.info("下账退款主单流水：{}", JSONObject.toJSON(vAcctRefundLog));
        log.info("下账-及时交易退款流水：{}", JSONObject.toJSON(vAcctRefundRechargeLog));

        VAcctRechargeLog vAcctRechargeLog = vAcctRechargeLogService.getOne(
                Wrappers.lambdaQuery(VAcctRechargeLog.class)
                        .eq(VAcctRechargeLog::getAcctRechargeId, vAcctRefundRechargeLog.getAcctRechargeId()));
        vAcctRechargeLog.setRefundAmount(vAcctRefundRechargeLog.getAmount());
        log.info("下账-及时交易支付流水：{}", JSONObject.toJSON(vAcctRechargeLog));

        // 更新退款结果
        refundAcctHandler.updateRechargeRefund(vAcctRefundLog, vAcctRefundRechargeLog, vAcctRechargeLog);

        // 发送退款结果至消息队列
        OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
        orderStatusDealDto.setBizSysId(vAcctRefundLog.getBizSysId());
        orderStatusDealDto.setMerChantId(vAcctRefundLog.getBizUsrId());
        orderStatusDealDto.setMchOrdId(vAcctRefundRechargeLog.getSrcTransId());
        orderStatusDealDto.setRefOrdId(vAcctRefundLog.getReqRefundId());
        orderStatusDealDto.setReqOrdId(vAcctRefundLog.getSrcTransId());
        orderStatusDealDto.setAcctStatus(vAcctRefundRechargeLog.getStatus());
        orderStatusDealDto.setAcctErrMsg(vAcctRefundRechargeLog.getErrMessage());
        orderStatusDealDto.setAcctSeqId(vAcctRefundRechargeLog.getRefundRechargeId());
        orderStatusDealDto.setAcctDate(vAcctRefundRechargeLog.getAcctDate());
        orderStatusDealDto.setRefAmt(vAcctRefundLog.getAmount());
        orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.REFUNDACCT.getCode());
        this.sendRefundResultMsgToMq(orderStatusDealDto);
    }

    /**
     * 更新退款结果
     * @param vAcctRefundLog
     * @param vAcctRefundConsumeLog
     * @param responseDto
     */
    private void handlerRefundConsumeResult(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog, ResponseDto responseDto) {

        if(responseDto.isSuccess()){
            RefundProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), RefundProvideRespDto.class);
            vAcctRefundConsumeLog.setRefBackId(provideRespDto.getBackRefundId());
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    // 更新记账订单退款状态
                    vAcctRefundLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctRefundConsumeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctRefundConsumeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    break;
                case FAIL:
                    // 更新记账订单退款状态
                    vAcctRefundLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctRefundConsumeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctRefundConsumeLog.setErrMessage(provideRespDto.getFailReason());
                    vAcctRefundConsumeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    return;
                default:
                    break;
            }
        } else {
            // 明确失败
            vAcctRefundLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctRefundConsumeLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctRefundConsumeLog.setErrCode(responseDto.getSubCode());
            vAcctRefundConsumeLog.setErrMessage(responseDto.getSubMsg());
        }
        log.info("下账退款主单流水：{}", JSONObject.toJSON(vAcctRefundLog));
        log.info("下账-担保交易退款流水：{}", JSONObject.toJSON(vAcctRefundConsumeLog));
        VAcctConsumeLog vAcctConsumeLog = vAcctConsumeLogService.getOne(
                Wrappers.lambdaQuery(VAcctConsumeLog.class)
                        .eq(VAcctConsumeLog::getAcctConsumeId, vAcctRefundConsumeLog.getAcctConsumeId()));
        vAcctConsumeLog.setRefundAmount(vAcctRefundConsumeLog.getAmount());

        log.info("下账-担保交易支付流水：{}", JSONObject.toJSON(vAcctConsumeLog));
        // 更新退款结果
        refundAcctHandler.updateConsumeRefund(vAcctRefundLog, vAcctRefundConsumeLog, vAcctConsumeLog);

        // 发送结果至队列
        OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
        orderStatusDealDto.setBizSysId(vAcctRefundLog.getBizSysId());
        orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.REFUNDACCT.getCode());
        orderStatusDealDto.setMerChantId(vAcctRefundLog.getBizUsrId());
        orderStatusDealDto.setMchOrdId(vAcctRefundConsumeLog.getSrcTransId());
        orderStatusDealDto.setRefOrdId(vAcctRefundLog.getReqRefundId());
        orderStatusDealDto.setReqOrdId(vAcctRefundLog.getSrcTransId());
        orderStatusDealDto.setAcctStatus(vAcctRefundConsumeLog.getStatus());
        orderStatusDealDto.setAcctErrMsg(vAcctRefundConsumeLog.getErrMessage());
        orderStatusDealDto.setAcctSeqId(vAcctRefundConsumeLog.getRefundConsumeId());
        orderStatusDealDto.setAcctDate(vAcctRefundConsumeLog.getAcctDate());
        orderStatusDealDto.setRefAmt(vAcctRefundLog.getAmount());
        this.sendRefundResultMsgToMq(orderStatusDealDto);
    }

    /**
     * 重新放入队列，延时模式
     * @param messageDto
     */
    private void retryToMq(MessageDto messageDto){
        // 存放队列（延迟处理）
        int notifyCount = messageDto.getNotifyCount();
        notifyCount ++ ;
        messageDto.setNotifyCount(notifyCount);
        // 延时时间
        Integer delayTime = ruleConfig.pollQueryRule().get(messageDto.getNotifyCount());
        rabbitService.sendMsgDelay(tradeRabbitDirectConfig.getPollRefundExchangeName(), tradeRabbitDirectConfig.getPollRefundRouteKey(), messageDto, delayTime);
    }


    /**
     * 发送退款结果消息至队列
     * @param orderStatusDealDto
     */
    private void sendRefundResultMsgToMq(OrderStatusDealDto orderStatusDealDto){
        // 组装消息内容
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        messageDto.setMessageData(JSONObject.toJSONString(orderStatusDealDto));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        // 将消息数据，携带绑定键值，发送到交换机
        rabbitTemplate.convertAndSend(rabbitDirectConfig.getAccountRrefundExchangeName(), rabbitDirectConfig.getAccountRefundRouteKey(), messageDto);
    }
}
