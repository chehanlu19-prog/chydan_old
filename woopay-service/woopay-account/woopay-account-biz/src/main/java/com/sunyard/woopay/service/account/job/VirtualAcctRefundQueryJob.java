package com.sunyard.woopay.service.account.job;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.QueryFlagEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.handler.RefundAcctHandler;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.TradeRabbitConfig;
import com.sunyard.woopay.service.account.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 记账交易结果补偿查询
 */
@Slf4j
@Service
public class VirtualAcctRefundQueryJob {

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private RefundAcctHandler refundAcctHandler;

    @Autowired
    private TradeRabbitConfig tradeRabbitDirectConfig;

    @Autowired
    private VAcctLogService vAcctLogService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRefundLogService vAcctRefundLogService;

    @Autowired
    private VAcctRefundConsumeLogService vAcctRefundConsumeLogService;

    @Autowired
    private VAcctRefundRechargeLogService vAcctRefundRechargeLogService;

    /**
     * 对退款下账未明确状态流水，进行轮询处理
     */
    public void executeQueryAcctRefundResult(){
        List<VAcctRefundLog> vAcctRefundLogs = vAcctRefundLogService.list(
                Wrappers.<VAcctRefundLog>lambdaQuery()
                        .eq(VAcctRefundLog::getQueryFlag, QueryFlagEnum.NO.getCode())
                        .eq(VAcctRefundLog::getStatus, AcctStatusEnum.INIT.getCode())
                        .or().eq(VAcctRefundLog::getStatus, AcctStatusEnum.EXECUTE.getCode())
                        .or().eq(VAcctRefundLog::getStatus, AcctStatusEnum.PARTIALLY_SUCCEE.getCode()));
        log.info("退款下账结果查询，等待查询退款下账结果 size：{}", vAcctRefundLogs.size());
        for (VAcctRefundLog vAcctRefundLog : vAcctRefundLogs){
            try {
                // 无手续费或已发起退款下账，可直接查询
                if(StringUtils.equals(vAcctRefundLog.getProcessNode(), AcctProcessNodeEnum.INIT.getCode())
                        || StringUtils.equals(vAcctRefundLog.getProcessNode(), AcctProcessNodeEnum.LANUCH.getCode())){
                    // 存放队列（延迟处理）
                    MessageDto messageDto = buildMessage(vAcctRefundLog);
                    // 将消息数据，携带绑定键值，发送到交换机
                    rabbitService.sendMsgDelay(tradeRabbitDirectConfig.getPollRefundExchangeName(), tradeRabbitDirectConfig.getPollRefundRouteKey(), messageDto, 0);
                    // 触发轮询，下一次轮询不再进入队列
                    vAcctRefundLog.setQueryFlag(QueryFlagEnum.YES.getCode());
                    vAcctRefundLogService.updateVAcctRefundLog(vAcctRefundLog);

                } else if(StringUtils.equals(vAcctRefundLog.getProcessNode(), AcctProcessNodeEnum.REFUND.getCode())){
                    // 手续费已退回，发起退款下账处理
                    handlerRefund(vAcctRefundLog);

                } else if(StringUtils.equals(vAcctRefundLog.getProcessNode(), AcctProcessNodeEnum.ALLOCATION_FAILD.getCode())){
                    // 分账退回手续费失败，进行补发处理
                    handlerRetryRefund(vAcctRefundLog);
                }
            } catch (Exception e){
                log.error("轮询退款下账流水状态，存放队列失败，AcctId：{}", vAcctRefundLog.getRefundId(), e);
            }
        }
    }

    /**
     * 组装消息
     * @param vAcctRefundLog
     */
    private MessageDto buildMessage(VAcctRefundLog vAcctRefundLog) {
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        // 进件数据
        Map<String, Object> data = new HashMap<>();
        data.put("refundId", vAcctRefundLog.getRefundId());
        messageDto.setMessageData(JSONObject.toJSONString(data));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(DateUtils.getDateTime());
        return messageDto;
    }

    /**
     * 补退手续费
     * @param vAcctRefundLog
     */
    private void handlerRetryRefund(VAcctRefundLog vAcctRefundLog) {
        switch (AcctTypeEnum.get(vAcctRefundLog.getAcctType())) {
            case GUARANTEE:
                VAcctRefundConsumeLog vAcctRefundConsumeLog = vAcctRefundConsumeLogService.getOne(
                        Wrappers.<VAcctRefundConsumeLog>lambdaQuery()
                                .eq(VAcctRefundConsumeLog::getRefundId, vAcctRefundLog.getRefundId())
                                .eq(VAcctRefundConsumeLog::getStatus, AcctStatusEnum.INIT.getCode()));
                VAcctConsumeLog vAcctConsumeLog = vAcctConsumeLogService.getOne(
                        Wrappers.<VAcctConsumeLog>lambdaQuery()
                                .eq(VAcctConsumeLog::getAcctConsumeId, vAcctRefundConsumeLog.getAcctConsumeId()));
                VAcctLog vAcctLog = vAcctLogService.getOne(Wrappers.<VAcctLog>lambdaQuery()
                        .eq(VAcctLog::getAcctId, vAcctConsumeLog.getAcctId()));
                vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.ALLOCATION.getCode());
                vAcctRefundLogService.updateById(vAcctRefundLog);
                // 发起退款
                refundAcctHandler.refundHandlerAsync(vAcctRefundLog, vAcctRefundConsumeLog, vAcctLog, vAcctConsumeLog);
                break;

            case IMMEDIATE:
                VAcctRefundRechargeLog vAcctRefundRechargeLog = vAcctRefundRechargeLogService.getOne(
                        Wrappers.<VAcctRefundRechargeLog>lambdaQuery()
                                .eq(VAcctRefundRechargeLog::getRefundId, vAcctRefundLog.getRefundId())
                                .eq(VAcctRefundRechargeLog::getStatus, AcctStatusEnum.INIT.getCode()));
                VAcctRechargeLog vAcctRechargeLog = vAcctRechargeLogService.getOne(
                        Wrappers.<VAcctRechargeLog>lambdaQuery()
                                .eq(VAcctRechargeLog::getAcctRechargeId, vAcctRefundRechargeLog.getAcctRechargeId()));
                VAcctLog vAcctLog1 = vAcctLogService.getOne(
                        Wrappers.<VAcctLog>lambdaQuery()
                                .eq(VAcctLog::getAcctId, vAcctRechargeLog.getAcctId()));
                vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.ALLOCATION.getCode());
                vAcctRefundLogService.updateById(vAcctRefundLog);
                // 发起退款
                refundAcctHandler.refundHandlerAsync(vAcctRefundLog, vAcctRefundRechargeLog, vAcctLog1, vAcctRechargeLog);
                break;

            default:
                // 订单类型传错，移除队列，写入异常表
                throw new RuntimeException("未知类型的退款下账记录");
        }
    }

    /**
     * 发起退款下账处理
     * @param vAcctRefundLog
     */
    private void handlerRefund(VAcctRefundLog vAcctRefundLog) {
        switch (AcctTypeEnum.get(vAcctRefundLog.getAcctType())) {
            case GUARANTEE:
                VAcctRefundConsumeLog vAcctRefundConsumeLog = vAcctRefundConsumeLogService.getOne(
                        Wrappers.<VAcctRefundConsumeLog>lambdaQuery()
                                .eq(VAcctRefundConsumeLog::getRefundId, vAcctRefundLog.getRefundId())
                                .eq(VAcctRefundConsumeLog::getStatus, AcctStatusEnum.INIT.getCode()));
                ResponseDto refundResponseDto = refundAcctHandler.refundHandler(vAcctRefundConsumeLog.getRefundId(), vAcctRefundConsumeLog.getOriRefBackId(), vAcctRefundConsumeLog.getAmount());
                log.info("发起退款处理，返回下账处理结果：{}", JSONObject.toJSON(refundResponseDto));

                VAcctConsumeLog vAcctConsumeLog = vAcctConsumeLogService.getOne(
                        Wrappers.<VAcctConsumeLog>lambdaQuery()
                                .eq(VAcctConsumeLog::getAcctConsumeId, vAcctRefundConsumeLog.getAcctConsumeId()));
                vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.LANUCH.getCode());
                // 处理退款结果
                refundAcctHandler.handlerRefundConsumeResult(vAcctRefundLog, vAcctRefundConsumeLog, vAcctConsumeLog, refundResponseDto);
                break;

            case IMMEDIATE:
                VAcctRefundRechargeLog vAcctRefundRechargeLog = vAcctRefundRechargeLogService.getOne(
                        Wrappers.<VAcctRefundRechargeLog>lambdaQuery()
                                .eq(VAcctRefundRechargeLog::getRefundId, vAcctRefundLog.getRefundId())
                                .eq(VAcctRefundRechargeLog::getStatus, AcctStatusEnum.INIT.getCode()));
                ResponseDto responseDto = refundAcctHandler.refundHandler(vAcctRefundRechargeLog.getRefundId(), vAcctRefundRechargeLog.getOriRefBackId(), vAcctRefundRechargeLog.getAmount());
                log.info("返回退款下账处理结果：{}", JSONObject.toJSON(responseDto));
                VAcctRechargeLog vAcctRechargeLog = vAcctRechargeLogService.getOne(
                        Wrappers.<VAcctRechargeLog>lambdaQuery()
                                .eq(VAcctRechargeLog::getAcctRechargeId, vAcctRefundRechargeLog.getAcctRechargeId()));
                vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.LANUCH.getCode());
                refundAcctHandler.handlerRefundRechargeResult(vAcctRefundLog, vAcctRefundRechargeLog, vAcctRechargeLog, responseDto);
                break;

            default:
                // 订单类型传错，移除队列，写入异常表
                throw new RuntimeException("未知类型的退款下账记录");
        }
    }
}
