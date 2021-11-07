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
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.config.RuleConfig;
import com.sunyard.woopay.service.account.dto.detail.DepositRespParam;
import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentResult;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsQueryProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeDepositProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeQueryProvideRespDto;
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
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 20:29
 * @Description: 支付记账结果轮询
 */
@Slf4j
@Component
public class PollPayVirtualRabbitListener {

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
    private GuaranteeAcctHandler guaranteeAcctHandler;

    @Autowired
    private DepositAcctHandler depositAcctHandler;

    @Autowired
    private VAcctConsumeDetailLogService vAcctConsumeDetailLogService;

    /**
     * 监听支付记账轮询结果队列
     * @param messageDto
     * @param channel
     * @param message
     * @throws IOException
     */
    @RabbitListener(queues="${account.poll.pay.queue.name}")
    @RabbitHandler
    public void pollPayRabbitHandler(MessageDto messageDto, Channel channel, Message message) throws IOException {
        try {
            log.info("记账（支付）结果查询，监听队列收到：{}", messageDto);
            // 取出消息数据，取得记账主流水号
            JSONObject jsonObject = JSONObject.parseObject(messageDto.getMessageData());
            String acctId = jsonObject.getString("acctId");

            // 查询主记账流水，并判断是否已明确记账状态
            VAcctLog vAcctLog = vAcctLogService.getOne(Wrappers.<VAcctLog>lambdaQuery().eq(VAcctLog::getAcctId, acctId));
            if (null == vAcctLog
                    || StringUtils.equals(AcctStatusEnum.SUCCESS.getCode(), vAcctLog.getStatus())
                    || StringUtils.equals(AcctStatusEnum.FAIL.getCode(), vAcctLog.getStatus())){
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            switch (AcctTypeEnum.get(vAcctLog.getAcctType())) {
                case GUARANTEE:
                    // 查询记账子单明细
                    List<VAcctConsumeLog> vAcctConsumeLogs = queryVAcctConsumeLogs(vAcctLog.getAcctId());
                    if(messageDto.getNotifyCount() >= ruleConfig.pollQueryRule().size()){
                        // 超过一定轮询次数，记账流水结果仍不明确，进行补账处理
                        sendGuaranteeToRetryMQ(vAcctConsumeLogs, vAcctLog.getAcctType());
                        break;
                    }
                    // 合并支付担保下单结果查询
                    ResponseDto guaranteeResponse = guaranteeAcctHandler.queryCombinedGuaranteeHandler(vAcctLog);
                    if (guaranteeResponse==null || guaranteeResponse.getBizContent()==null){
                        throw new AccountException("UNKNOW-GUARANTEE-RESULT", "担保到账交易查询记账结果未知");
                    }
                    // 处理查询结果，明确更新订单
                    updateGuaranteeResult(guaranteeResponse, vAcctLog, vAcctConsumeLogs);
                    break;

                case IMMEDIATE:
                    // 查询子单明细
                    List<VAcctRechargeLog> vAcctRechargeLogs = queryVAcctRechargeLogs(vAcctLog.getAcctId());
                    if(messageDto.getNotifyCount() > ruleConfig.pollQueryRule().size()){
                        // 超过一定轮询次数，记账流水结果仍不明确，进行补账处理
                        sendImmediateToRetryMQ(vAcctRechargeLogs, vAcctLog.getAcctType());
                        break;
                    }
                    ResponseDto depositResponse = depositAcctHandler.queryCombinedDepositHandler(vAcctLog);
                    if (depositResponse==null || depositResponse.getBizContent()==null){
                        throw new AccountException("UNKNOW-IMMEDIATE-RESULT", "即时到账交易查询记账结果未知");
                    }
                    // 处理查询结果，明确更新订单
                    updateImmeDiateResult(depositResponse, vAcctLog, vAcctRechargeLogs);
                    break;

                default:
                    // 订单类型传错，移除队列，写入异常表
                    throw new RuntimeException("暂不支持该类型（"+vAcctLog.getAcctType()+"）订单进行进账");
            }

        } catch (AccountException e) {
            // 可重试
            log.error("记账（支付）结果查询失败，data:{}", messageDto.getMessageId(), e);
            // 重新放入队列
            retryToMq(messageDto);

        } catch (Exception e) {
            // 不可重试
            log.error("记账（支付）结果查询，执行失败，data:{}", messageDto.getMessageId(), e);
            // TODO 记录数据库人工处理，从队列中移除

        } finally {
            // 移除本次队列消息
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

    /**
     * 更新即时到账交易结果
     * @param depositResponse
     * @param vAcctLog
     * @param vAcctRechargeLogs
     */
    private void updateImmeDiateResult(ResponseDto depositResponse, VAcctLog vAcctLog, List<VAcctRechargeLog> vAcctRechargeLogs) {

        log.info("更新即时到账记账结果");
        List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs = new ArrayList<>();
        // 存放待更新的电子账簿集合
        List<VBalanceAcctInfo> vBalanceAcctInfos = new ArrayList<>();

        if(depositResponse.isSuccess()){
            CombinedDepositsQueryProvideRespDto provideRespDto = ConvertUtils.convertData(depositResponse.getBizContent(), CombinedDepositsQueryProvideRespDto.class);
            log.info("解析查询结果：{}", JSONObject.toJSON(provideRespDto));
            vAcctLog.setMetadata(provideRespDto.getCombinedDepositId());
            // 根据返回结果，更新记账流水、电子账簿等
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    vAcctLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    handlerAcctImmeDiateResult(provideRespDto, vAcctRechargeLogs, vAcctRechargeDetailLogs, vBalanceAcctInfos);
                    break;
                case PARTIALLY_SUCCEE:
                    vAcctLog.setStatus(AcctStatusEnum.PARTIALLY_SUCCEE.getCode());
                    handlerAcctImmeDiateResult(provideRespDto, vAcctRechargeLogs, vAcctRechargeDetailLogs, vBalanceAcctInfos);
                    break;
                case FAIL:
                    vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctRechargeLogs.stream().forEach(obj -> {
                        obj.setStatus(AcctStatusEnum.FAIL.getCode());
                        obj.setErrMessage(null);
                        obj.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                        // 记账子单明细流水
                        VAcctRechargeDetailLog vAcctRechargeDetailLog = queryAcctRechargeDetailLog(obj);
                        vAcctRechargeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                        vAcctRechargeDetailLog.setErrMessage(null);
                        vAcctRechargeDetailLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                        vAcctRechargeDetailLogs.add(vAcctRechargeDetailLog);
                    });
                    break;
                default:
                    throw new AccountException("UNKNOW-GUARANTEE-RESULT", "查询记账结果，状态未知");
            }
        } else {
            // 更新主流水状态
            vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctRechargeLogs.stream().forEach(obj -> {
                obj.setStatus(AcctStatusEnum.FAIL.getCode());
                obj.setErrCode(depositResponse.getSubCode());
                obj.setErrMessage(depositResponse.getSubMsg());
                // 记账子单明细流水
                VAcctRechargeDetailLog vAcctRechargeDetailLog = queryAcctRechargeDetailLog(obj);
                vAcctRechargeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                vAcctRechargeDetailLog.setErrMessage(null);
                vAcctRechargeDetailLogs.add(vAcctRechargeDetailLog);
            });
        }
        log.info("记账主单流水：{}", JSONObject.toJSON(vAcctLog));
        log.info("记账-即时到账流水：{}", JSONObject.toJSON(vAcctRechargeLogs));
        log.info("记账-即时到账明细流水：{}", JSONObject.toJSON(vAcctRechargeDetailLogs));
        log.info("待记账电子账簿：{}", JSONObject.toJSON(vBalanceAcctInfos));

        // 更新结果
        depositAcctHandler.updateCombinedDeposits(vAcctLog, vAcctRechargeLogs, vAcctRechargeDetailLogs, vBalanceAcctInfos);
        // 存放结果通知队列
        depositAcctHandler.sendMsgToMq(vAcctRechargeLogs, vAcctLog);
    }

    /**
     * 处理即时到账交易数据
     * @param provideRespDto
     * @param vAcctRechargeLogs
     * @param vAcctRechargeDetailLogs
     * @param vBalanceAcctInfos
     */
    private void handlerAcctImmeDiateResult(CombinedDepositsQueryProvideRespDto provideRespDto, List<VAcctRechargeLog> vAcctRechargeLogs,
                                            List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, List<VBalanceAcctInfo> vBalanceAcctInfos) {
        List<DepositRespParam> depositRespParams = provideRespDto.getDepositResults();
        log.info("处理即时到账交易数据,明细结果：{}", JSONObject.toJSON(depositRespParams));

        for(VAcctRechargeLog vAcctRechargeLog : vAcctRechargeLogs){
            for(int i=0; i<depositRespParams.size(); i++){
                if(StringUtils.equals(vAcctRechargeLog.getSrcTransId(), depositRespParams.get(i).getSrcMchTransId())){
                    switch (AcctStatusEnum.get(depositRespParams.get(i).getStatus())) {
                        case SUCCESS:
                            // 记账子单
                            vAcctRechargeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            vAcctRechargeLog.setRefBackId(depositRespParams.get(i).getDepositId());
                            // 记账子单流水
                            VAcctRechargeDetailLog vAcctRechargeDetailLog = queryAcctRechargeDetailLog(vAcctRechargeLog);
                            log.info("记账子单流水：{}", JSONObject.toJSON(vAcctRechargeDetailLog));

                            vAcctRechargeDetailLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            vAcctRechargeDetailLog.setRefBackId(depositRespParams.get(i).getDepositId());
                            vAcctRechargeDetailLogs.add(vAcctRechargeDetailLog);
                            // 电子账簿
                            VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
                            vBalanceAcctInfo.setSubBalanceAcctId(vAcctRechargeLog.getBalanceAcctId());
                            /*vBalanceAcctInfo.setRefBalanceAcctId(depositRespParams.get(i).getBalanceAcctId());
                            vBalanceAcctInfo.setExpensingAmount(depositRespParams.get(i).getAmount());*/
                            // 二级商户实收金额
                            BigDecimal expensingAmount = vAcctRechargeLog.getActualAmount() == null ? BigDecimal.ZERO : vAcctRechargeLog.getActualAmount();
                            vBalanceAcctInfo.setExpensingAmount(expensingAmount);
                            // 平台收取手续费金额
                            BigDecimal feeAllocationAmount = vAcctRechargeLog.getFeeAmount() == null ? BigDecimal.ZERO : vAcctRechargeLog.getFeeAmount();
                            vBalanceAcctInfo.setFeeAllocationAmount(feeAllocationAmount);
                            vBalanceAcctInfos.add(vBalanceAcctInfo);
                            break;

                        case FAIL:
                            // 记账子单
                            vAcctRechargeLog.setRefBackId(depositRespParams.get(i).getDepositId());
                            vAcctRechargeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            // 记账子单流水
                            VAcctRechargeDetailLog vAcctRechargeDetailLog1 = queryAcctRechargeDetailLog(vAcctRechargeLog);
                            log.info("记账子单流水：{}", JSONObject.toJSON(vAcctRechargeDetailLog1));

                            vAcctRechargeDetailLog1.setStatus(AcctStatusEnum.FAIL.getCode());
                            vAcctRechargeDetailLog1.setRefBackId(depositRespParams.get(i).getDepositId());
                            vAcctRechargeDetailLogs.add(vAcctRechargeDetailLog1);
                            break;

                        default:
                            break;
                    }
                }
            }
        }
    }

    /**
     * 查询即时到账明细数据
     * @param acctId
     * @return
     */
    private List<VAcctRechargeLog> queryVAcctRechargeLogs(String acctId) {
        List<VAcctRechargeLog> vAcctRechargeLogs = vAcctRechargeLogService.list(
                Wrappers.<VAcctRechargeLog>lambdaQuery().eq(VAcctRechargeLog::getAcctId, acctId));
        if(vAcctRechargeLogs.isEmpty()){
            // 未查询到对应记录，记录异常表，人工处理
            log.error("主单记账编号{}，查询记账明细流水，数据记录不存在", acctId);
            throw new RuntimeException("查询记账明细流水，数据记录不存在");
        }
        return vAcctRechargeLogs;
    }

    /**
     * 查询担保下单明细数据
     * @param acctId
     * @return
     */
    private List<VAcctConsumeLog> queryVAcctConsumeLogs(String acctId) {
        List<VAcctConsumeLog> vAcctConsumeLogs = vAcctConsumeLogService.list(
                Wrappers.<VAcctConsumeLog>lambdaQuery()
                        .eq(VAcctConsumeLog::getAcctId, acctId)
                        .eq(VAcctConsumeLog::getStatus, AcctStatusEnum.INIT.getCode()));
        if(vAcctConsumeLogs.isEmpty()){
            // 未查询到对应记录，记录异常表，人工处理
            log.error("主单记账编号{}，查询未明确状态的记账明细流水，记录不存在", acctId);
            throw new RuntimeException("查询未明确状态的记账明细流水，记录不存在");
        }
        return vAcctConsumeLogs;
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
        log.info("延迟消息队列 delayTime：{}", delayTime);
        rabbitService.sendMsgDelay(
                tradeRabbitDirectConfig.getPollPayExchangeName(),
                tradeRabbitDirectConfig.getPollPayRouteKey(), messageDto, delayTime);
    }

    /**
     * 将待补账数据，发送至补账队列（延时模式）
     * @param vAcctConsumeLogs
     * @param acctType
     */
    private void sendGuaranteeToRetryMQ(List<VAcctConsumeLog> vAcctConsumeLogs, String acctType) {
        for (VAcctConsumeLog vAcctConsumeLog : vAcctConsumeLogs){
            if(!StringUtils.equals(vAcctConsumeLog.getStatus(), AcctStatusEnum.INIT.getCode())){
                continue;
            }
            // 补账数据
            VAcctConsumeLogDto vAcctConsumeLogDto = BeanUtils.copyProperties(vAcctConsumeLog, VAcctConsumeLogDto.class);
            MessageDto messageDto = new MessageDto();
            messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
            messageDto.setMessageData(JSONObject.toJSONString(vAcctConsumeLogDto));
            messageDto.setMessageType(acctType);
            messageDto.setNotifyCount(0);
            messageDto.setCreateTime(DateUtils.getDateTime());
            rabbitService.sendMsgDelay(tradeRabbitDirectConfig.getRetryPayExchangeName(), tradeRabbitDirectConfig.getRetryPayRouteKey(), messageDto, 0);
        }
    }

    /**
     * 将待补账数据，发送至补账队列（延时模式）
     * @param vAcctRechargeLogs
     * @param acctType
     */
    private void sendImmediateToRetryMQ(List<VAcctRechargeLog> vAcctRechargeLogs, String acctType) {
        for (VAcctRechargeLog vAcctRechargeLog : vAcctRechargeLogs){
            if(!StringUtils.equals(vAcctRechargeLog.getStatus(), AcctStatusEnum.INIT.getCode())){
                continue;
            }
            // 补账数据
            VAcctRechargeLogDto vAcctRechargeLogDto = BeanUtils.copyProperties(vAcctRechargeLog, VAcctRechargeLogDto.class);
            MessageDto messageDto = new MessageDto();
            messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
            messageDto.setMessageData(JSONObject.toJSONString(vAcctRechargeLogDto));
            messageDto.setMessageType(acctType);
            messageDto.setNotifyCount(0);
            messageDto.setCreateTime(DateUtils.getDateTime());
            rabbitService.sendMsgDelay(tradeRabbitDirectConfig.getRetryPayExchangeName(), tradeRabbitDirectConfig.getRetryPayRouteKey(), messageDto, 0);
        }
    }

    /**
     * 更新担保交易结果
     * @param guaranteeResponse
     * @param vAcctLog
     * @param vAcctConsumeLogs
     */
    public void updateGuaranteeResult(ResponseDto guaranteeResponse, VAcctLog vAcctLog, List<VAcctConsumeLog> vAcctConsumeLogs){

        log.info("更新担保交易记账结果");
        List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs = new ArrayList<>();
        // 存放待更新的电子账簿集合
        List<VBalanceAcctInfo> vBalanceAcctInfos = new ArrayList<>();
        if(guaranteeResponse.isSuccess()){
            CombinedGuaranteeQueryProvideRespDto provideRespDto = ConvertUtils.convertData(guaranteeResponse.getBizContent(), CombinedGuaranteeQueryProvideRespDto.class);
            log.info("解析查询结果：{}", JSONObject.toJSON(provideRespDto));

            vAcctLog.setMetadata(provideRespDto.getRefBackOrderId());
            // 根据返回结果，更新记账流水、电子账簿资金
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    vAcctLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    handlerAcctGuaranteeResult(provideRespDto, vAcctConsumeLogs, vAcctConsumeDetailLogs, vBalanceAcctInfos);
                    break;
                case PARTIALLY_SUCCEE:
                    vAcctLog.setStatus(AcctStatusEnum.PARTIALLY_SUCCEE.getCode());
                    handlerAcctGuaranteeResult(provideRespDto, vAcctConsumeLogs, vAcctConsumeDetailLogs, vBalanceAcctInfos);
                    break;
                case FAIL:
                    vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctConsumeLogs.stream().forEach(vAcctConsumeLog -> {
                        vAcctConsumeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                        vAcctConsumeLog.setErrMessage(provideRespDto.getFailReason());
                        vAcctConsumeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                        // 记账子单明细流水
                        VAcctConsumeDetailLog vAcctConsumeDetailLog1 = queryVAcctConsumeDetailLog(vAcctConsumeLog);
                        vAcctConsumeDetailLog1.setStatus(AcctStatusEnum.FAIL.getCode());
                        vAcctConsumeDetailLog1.setErrMessage(provideRespDto.getFailReason());
                        vAcctConsumeDetailLog1.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                        vAcctConsumeDetailLogs.add(vAcctConsumeDetailLog1);
                    });
                    break;
                default:
                    throw new AccountException("UNKNOW-GUARANTEE-RESULT", "查询记账结果，状态未知");
            }
        } else {
            // 更新主流水状态
            vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctConsumeLogs.stream().forEach(vAcctConsumeLog -> {
                vAcctConsumeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                vAcctConsumeLog.setErrCode(guaranteeResponse.getSubCode());
                vAcctConsumeLog.setErrMessage(guaranteeResponse.getSubMsg());
                // 记账子单明细流水
                VAcctConsumeDetailLog vAcctConsumeDetailLog1 = queryVAcctConsumeDetailLog(vAcctConsumeLog);
                vAcctConsumeDetailLog1.setStatus(AcctStatusEnum.FAIL.getCode());
                vAcctConsumeDetailLog1.setErrCode(guaranteeResponse.getSubCode());
                vAcctConsumeDetailLog1.setErrMessage(guaranteeResponse.getSubMsg());
                vAcctConsumeDetailLogs.add(vAcctConsumeDetailLog1);
            });
        }
        log.info("记账主单流水：{}", JSONObject.toJSON(vAcctLog));
        log.info("记账-担保下单流水：{}", JSONObject.toJSON(vAcctConsumeLogs));
        log.info("记账-担保下单明细流水：{}", JSONObject.toJSON(vAcctConsumeDetailLogs));
        log.info("待记账电子账簿：{}", JSONObject.toJSON(vBalanceAcctInfos));
        // 更新结果
        guaranteeAcctHandler.updateGuaranteePayment(vAcctLog, vAcctConsumeLogs, vAcctConsumeDetailLogs, vBalanceAcctInfos);
        // 存放结果通知队列
        guaranteeAcctHandler.sendMsgToMq(vAcctConsumeLogs, vAcctLog);
    }



    /**
     * 处理记账结果（担保到账）
     * @param vAcctConsumeLogs
     * @param vBalanceAcctInfos
     * @param provideRespDto
     */
    private void handlerAcctGuaranteeResult(CombinedGuaranteeQueryProvideRespDto provideRespDto, List<VAcctConsumeLog> vAcctConsumeLogs,
                                            List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, List<VBalanceAcctInfo> vBalanceAcctInfos){
        List<GuaranteePaymentResult> guaranteePaymentResults = provideRespDto.getGuaranteePaymentResults();
        // 对记账结果，进行比对记账流水，更新记账结果及电子账簿
        for(VAcctConsumeLog vAcctConsumeLog : vAcctConsumeLogs){
            for(int i=0; i<guaranteePaymentResults.size(); i++){
                if(StringUtils.equals(vAcctConsumeLog.getSrcTransId(), guaranteePaymentResults.get(i).getSrcMchTransId())){
                    switch (AcctStatusEnum.get(guaranteePaymentResults.get(i).getStatus())) {
                        case SUCCESS:
                            // 记账子单
                            vAcctConsumeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            vAcctConsumeLog.setRefBackId(guaranteePaymentResults.get(i).getGuaranteeDepositId());
                            // 记账子单流水
                            VAcctConsumeDetailLog vAcctConsumeDetailLog = queryVAcctConsumeDetailLog(vAcctConsumeLog);
                            log.info("记账子单流水：{}", JSONObject.toJSON(vAcctConsumeDetailLog));
                            vAcctConsumeDetailLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            vAcctConsumeDetailLog.setRefBackId(guaranteePaymentResults.get(i).getGuaranteeDepositId());
                            vAcctConsumeDetailLogs.add(vAcctConsumeDetailLog);
                            // 电子账簿
                            VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
                            vBalanceAcctInfo.setSubBalanceAcctId(vAcctConsumeLog.getRecvBalanceAcctId());
                            // 二级商户实收金额
                            BigDecimal expensingAmount = vAcctConsumeLog.getActualAmount() == null ? BigDecimal.ZERO : vAcctConsumeLog.getActualAmount();
                            vBalanceAcctInfo.setExpensingAmount(expensingAmount);
                            // 平台收取手续费金额
                            BigDecimal feeAllocationAmount = vAcctConsumeLog.getFeeAmount() == null ? BigDecimal.ZERO : vAcctConsumeLog.getFeeAmount();
                            vBalanceAcctInfo.setFeeAllocationAmount(feeAllocationAmount);
                            vBalanceAcctInfos.add(vBalanceAcctInfo);
                            break;
                        case FAIL:
                            // 记账子单
                            vAcctConsumeLog.setRefBackId(guaranteePaymentResults.get(i).getGuaranteeDepositId());
                            vAcctConsumeLog.setErrMessage(guaranteePaymentResults.get(i).getReason());
                            vAcctConsumeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            // 记账子单流水
                            VAcctConsumeDetailLog vAcctConsumeDetailLog1 = queryVAcctConsumeDetailLog(vAcctConsumeLog);
                            log.info("记账子单流水：{}", JSONObject.toJSON(vAcctConsumeDetailLog1));
                            vAcctConsumeDetailLog1.setStatus(AcctStatusEnum.FAIL.getCode());
                            vAcctConsumeDetailLog1.setErrMessage(guaranteePaymentResults.get(i).getReason());
                            vAcctConsumeDetailLogs.add(vAcctConsumeDetailLog1);
                            break;
                        default:
                            break;
                    }
                }
            }
        }
    }

    /**
     * 获取记账子单明细流水（担保交易）
     * @param vAcctConsumeLog
     * @return
     */
    private VAcctConsumeDetailLog queryVAcctConsumeDetailLog(VAcctConsumeLog vAcctConsumeLog){
        VAcctConsumeDetailLog vAcctConsumeDetailLog = vAcctConsumeDetailLogService.getOne(
                Wrappers.<VAcctConsumeDetailLog>lambdaQuery()
                        .eq(VAcctConsumeDetailLog::getAcctId, vAcctConsumeLog.getAcctId())
                        .eq(VAcctConsumeDetailLog::getAcctConsumeId, vAcctConsumeLog.getAcctConsumeId())
                        .eq(VAcctConsumeDetailLog::getStatus, AcctStatusEnum.INIT.getCode()));
        return vAcctConsumeDetailLog;
    }

    /**
     * 获取记账子单明细流水（即时到账）
     * @param vAcctRechargeLog
     * @return
     */
    private VAcctRechargeDetailLog queryAcctRechargeDetailLog(VAcctRechargeLog vAcctRechargeLog){
        VAcctRechargeDetailLog vAcctRechargeDetailLog = vAcctRechargeDetailLogService.getOne(
                Wrappers.<VAcctRechargeDetailLog>lambdaQuery()
                        .eq(VAcctRechargeDetailLog::getAcctId, vAcctRechargeLog.getAcctId())
                        .eq(VAcctRechargeDetailLog::getAcctRechargeId, vAcctRechargeLog.getAcctRechargeId())
                        .eq(VAcctRechargeDetailLog::getStatus, AcctStatusEnum.INIT.getCode()));
        return vAcctRechargeDetailLog;
    }































    /**
     * 处理记账结果
     * @param vAcctConsumeDetailLogs
     * @param provideRespDto
     * @return
     */
    public void handlerResult(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs,
                              CombinedGuaranteeDepositProvideRespDto provideRespDto){
        // 获取担保结果集
        List<GuaranteePaymentResult> guaranteePaymentResults = provideRespDto.getGuaranteePaymentResults();
        // 遍历数据，处理记账结果
        for(VAcctConsumeDetailLog vAcctConsumeLog : vAcctConsumeDetailLogs){
            for(int i = 0; i < guaranteePaymentResults.size(); i ++){
                if(StringUtils.equals(vAcctConsumeLog.getSrcTransId(), guaranteePaymentResults.get(i).getSrcMchTransId())){
                    switch (AcctStatusEnum.get(guaranteePaymentResults.get(i).getStatus())) {
                        case SUCCESS:
                            vAcctConsumeLog.setRefBackId(guaranteePaymentResults.get(i).getGuaranteeDepositId());
                            vAcctConsumeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
                            vBalanceAcctInfo.setRefBalanceAcctId(guaranteePaymentResults.get(i).getBalanceAcctId());
                            vBalanceAcctInfo.setExpensingAmount(guaranteePaymentResults.get(i).getAmount());
                            break;
                        case FAIL:
                            vAcctConsumeLog.setRefBackId(guaranteePaymentResults.get(i).getGuaranteeDepositId());
                            vAcctConsumeLog.setErrMessage(guaranteePaymentResults.get(i).getReason());
                            vAcctConsumeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            break;
                        default:
                            break;
                    }
                }
            }
            vAcctConsumeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
        }
    }

    /**
     * 处理记账子单结果
     * @param vAcctConsumeDetailLogs
     * @param vAcctConsumeLogs
     * @param vBalanceAcctInfos
     */
    public void handlerAcctLog(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs,
                               List<VAcctConsumeLog> vAcctConsumeLogs, List<VBalanceAcctInfo> vBalanceAcctInfos) {
        // 遍历数据，处理记账结果
        for(VAcctConsumeLog vAcctConsumeLog : vAcctConsumeLogs){
            for(int i = 0; i < vAcctConsumeDetailLogs.size(); i ++){
                if(!StringUtils.equals(vAcctConsumeLog.getAcctConsumeId(), vAcctConsumeDetailLogs.get(i).getAcctConsumeId())){
                    continue;
                }
                vAcctConsumeLog.setRefBackId(vAcctConsumeDetailLogs.get(i).getRefBackId());
                vAcctConsumeLog.setStatus(vAcctConsumeDetailLogs.get(i).getStatus());
                if(StringUtils.equals(AcctStatusEnum.SUCCESS.getCode(), vAcctConsumeDetailLogs.get(i).getStatus())){
                    VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
                    vBalanceAcctInfo.setRefBalanceAcctId(vAcctConsumeDetailLogs.get(i).getRefPayBalanceAcctId());
                    vBalanceAcctInfo.setExpensingAmount(vAcctConsumeDetailLogs.get(i).getAmount());
                    vBalanceAcctInfos.add(vBalanceAcctInfo);
                }

            }
        }
    }

}
