package com.sunyard.woopay.service.account.listener;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTypeEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.config.RuleConfig;
import com.sunyard.woopay.service.account.dto.retry.VAcctConsumeLogDto;
import com.sunyard.woopay.service.account.dto.retry.VAcctRechargeLogDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.handler.DepositAcctHandler;
import com.sunyard.woopay.service.account.handler.GuaranteeAcctHandler;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.TradeRabbitConfig;
import com.sunyard.woopay.service.account.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 20:29
 * @Description: 支付记账结果轮询
 */
@Slf4j
@Component
public class RetryPayVirtualRabbitListener {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private RuleConfig ruleConfig;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private TradeRabbitConfig tradeRabbitDirectConfig;

    @Autowired
    private VAcctLogService vAcctLogService;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VAcctRechargeDetailLogService vAcctRechargeDetailLogService;

    @Autowired
    private VAcctConsumeDetailLogService vAcctConsumeDetailLogService;

    @Autowired
    private GuaranteeAcctHandler guaranteeAcctHandler;

    @Autowired
    private DepositAcctHandler depositAcctHandler;

    /**
     * 监听队列
     * @param messageDto
     * @param channel
     * @param message
     * @throws IOException
     */
    @RabbitListener(queues="${account.retry.pay.queue.name}")
    @RabbitHandler
    public void retryPayRabbitHandler(MessageDto messageDto, Channel channel, Message message) throws IOException {
        try {
            log.info("记账（支付）交易重试补账，监听队列收到：{}", messageDto);
            if(messageDto.getNotifyCount() >= ruleConfig.compensationRule().size()){
                // 判定轮询次数，超限移除队列，持久化处理
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            if(StringUtils.equals(AcctTypeEnum.GUARANTEE.getCode(), messageDto.getMessageType())){
                // 转换Java bean
                VAcctConsumeLogDto vAcctConsumeLogDto = JSONObject.parseObject(messageDto.getMessageData(), VAcctConsumeLogDto.class);
                // 处理数据
                log.info("新增创建记账流水");
                VAcctLog vAcctLog = queryAcctLog(vAcctConsumeLogDto.getAcctId());
                List<VAcctConsumeLog> vAcctConsumeLogs = queryAcctConsumeLog(vAcctConsumeLogDto.getAcctId(), vAcctConsumeLogDto.getAcctConsumeId());
                // 新增记账流水
                List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs = buildAcctConsumeDetailLog(vAcctConsumeLogs);
                vAcctConsumeDetailLogService.saveBatch(vAcctConsumeDetailLogs);

                log.info("调用接口重试补发担保到账交易记账");
                ResponseDto responseDto = guaranteeAcctHandler.combinedGuaranteeHandler(vAcctConsumeDetailLogs, vAcctLog);
                if(responseDto == null || responseDto.getBizContent() == null){
                    throw new AccountException("RETRY-HANDLER-GUARANTEE-UNKNOW", "重试补发担保到账交易记账，结果未知");
                }
                log.info("更新处理结账结果");
                guaranteeAcctHandler.updateGuaranteeResult(responseDto, vAcctLog, vAcctConsumeLogs, vAcctConsumeDetailLogs);

            } else if(StringUtils.equals(AcctTypeEnum.IMMEDIATE.getCode(), messageDto.getMessageType())){
                // 转换Java bean
                VAcctRechargeLogDto vAcctRechargeLogDto = JSONObject
                        .parseObject(messageDto.getMessageData(), VAcctRechargeLogDto.class);
                log.info("新增创建记账流水");
                VAcctLog vAcctLog = queryAcctLog(vAcctRechargeLogDto.getAcctId());
                List<VAcctRechargeLog> vAcctRechargeLogs = queryAcctRechargeLog(vAcctRechargeLogDto.getAcctId(), vAcctRechargeLogDto.getAcctRechargeId());
                List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs = buildAcctRechargeDetailLog(vAcctRechargeLogs);
                vAcctRechargeDetailLogService.saveBatch(vAcctRechargeDetailLogs);

                log.info("调用接口重试补发即时到账交易记账");
                ResponseDto responseDto = depositAcctHandler.combinedDepositHandler(vAcctRechargeDetailLogs, vAcctLog);
                if(responseDto == null || responseDto.getBizContent() == null){
                    throw new AccountException("RETRY-HANDLER-DEPOSIT-UNKNOW", "重试补发即时到账交易记账，结果未知");
                }
                log.info("更新处理结账结果");
                depositAcctHandler.updateCombinedDepositsResult(responseDto, vAcctLog, vAcctRechargeLogs, vAcctRechargeDetailLogs);
            }

        } catch (AccountException e) {
            // 可重试
            log.error("记账（支付）结果补发重试失败，data:{}", messageDto.getMessageId(), e);
            // 重新放入队列
            retryToMq(messageDto);

        } catch (Exception e) {
            // 不可重试
            log.error("记账（支付）交易重试补账，执行失败，data:{}", messageDto.getMessageId(), e);
            // TODO 记录数据库人工处理，从队列中移除


        } finally {
            // 从队列移除
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

    private List<VAcctRechargeDetailLog> buildAcctRechargeDetailLog(List<VAcctRechargeLog> vAcctRechargeLogs) {
        List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs = vAcctRechargeLogs
            .stream()
            .map(obj -> {
                VAcctRechargeDetailLog vAcctRechargeDetailLog = vAcctRechargeDetailLogService
                        .getOne(Wrappers.<VAcctRechargeDetailLog>lambdaQuery()
                        .eq(VAcctRechargeDetailLog::getAcctId, obj.getAcctId())
                        .eq(VAcctRechargeDetailLog::getAcctRechargeId, obj.getAcctRechargeId())
                        .eq(VAcctRechargeDetailLog::getStatus, AcctStatusEnum.INIT.getCode()));
                if(vAcctRechargeDetailLog != null){
                    vAcctRechargeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctRechargeDetailLogService.updateById(vAcctRechargeDetailLog);
                }
                VAcctRechargeDetailLog newVAcctRechargeDetailLog = new VAcctRechargeDetailLog();
                BeanUtils.copyProperties(obj, newVAcctRechargeDetailLog);
                newVAcctRechargeDetailLog.setId(sequence.nextNo());
                return newVAcctRechargeDetailLog;
        }).collect(Collectors.toList());
        return vAcctRechargeDetailLogs;
    }

    private List<VAcctConsumeDetailLog> buildAcctConsumeDetailLog(List<VAcctConsumeLog> vAcctConsumeLogs) {
        List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs = vAcctConsumeLogs
            .stream()
            .map(obj -> {
                // 查询记账流水是否有未知状的记录，存在就将该记录修改为失败，重新创建记录
                VAcctConsumeDetailLog vAcctConsumeDetailLog = vAcctConsumeDetailLogService.getOne(
                        Wrappers.<VAcctConsumeDetailLog>lambdaQuery()
                                .eq(VAcctConsumeDetailLog::getAcctId, obj.getAcctId())
                                .eq(VAcctConsumeDetailLog::getAcctConsumeId, obj.getAcctConsumeId())
                                .eq(VAcctConsumeDetailLog::getStatus, AcctStatusEnum.INIT.getCode()));
                if(vAcctConsumeDetailLog != null){
                    vAcctConsumeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctConsumeDetailLogService.updateById(vAcctConsumeDetailLog);
                }
                // 组装数据
                VAcctConsumeDetailLog newVAcctConsumeDetailLog = new VAcctConsumeDetailLog();
                BeanUtils.copyProperties(obj, newVAcctConsumeDetailLog);
                newVAcctConsumeDetailLog.setId(sequence.nextNo());
                newVAcctConsumeDetailLog.setAcctDate(DateUtils.getDate());
                return newVAcctConsumeDetailLog;
        }).collect(Collectors.toList());
        return vAcctConsumeDetailLogs;
    }

    private List<VAcctRechargeLog> queryAcctRechargeLog(String acctId, String acctRechargeId) {
        List<VAcctRechargeLog> vAcctConsumeLogs = vAcctRechargeLogService.list(
                Wrappers.<VAcctRechargeLog>lambdaQuery()
                        .eq(VAcctRechargeLog::getAcctId, acctId)
                        .eq(VAcctRechargeLog::getAcctRechargeId, acctRechargeId));
        return vAcctConsumeLogs;
    }

    private List<VAcctConsumeLog> queryAcctConsumeLog(String acctId, String acctConsumeId) {
        List<VAcctConsumeLog> vAcctConsumeLogs = vAcctConsumeLogService.list(
                Wrappers.<VAcctConsumeLog>lambdaQuery()
                        .eq(VAcctConsumeLog::getAcctId, acctId)
                        .eq(VAcctConsumeLog::getAcctConsumeId, acctConsumeId)
                        .eq(VAcctConsumeLog::getStatus, AcctStatusEnum.INIT.getCode()));
        return vAcctConsumeLogs;
    }

    /**
     * 查询主单记账流水
     * @param acctId
     * @return
     */
    private VAcctLog queryAcctLog(String acctId){
        // 查询主记账流水，并判断是否已明确记账状态
        VAcctLog vAcctLog = vAcctLogService.getOne(
                Wrappers.<VAcctLog>lambdaQuery().eq(VAcctLog::getAcctId, acctId));
        /*if (null == vAcctLog
                || StringUtils.equals(AcctStatusEnum.SUCCESS.getCode(), vAcctLog.getStatus())
                || StringUtils.equals(AcctStatusEnum.FAIL.getCode(), vAcctLog.getStatus())){
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            return;
        }*/
        return vAcctLog;
    }

    /**
     * 重新放入队列，延时模式
     * @param messageDto
     */
    private void retryToMq(MessageDto messageDto){
        // 存放队列（延迟处理）
        int notifyCount = messageDto.getNotifyCount();
        notifyCount ++;
        messageDto.setNotifyCount(notifyCount);

        // 延时时间
        Integer delayTime = ruleConfig.compensationRule().get(messageDto.getNotifyCount());
        rabbitService.sendMsgDelay(
                tradeRabbitDirectConfig.getRetryPayExchangeName(),
                tradeRabbitDirectConfig.getRetryPayRouteKey(), messageDto, delayTime);
    }
}
