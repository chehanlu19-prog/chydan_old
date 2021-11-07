package com.sunyard.woopay.service.account.job;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.TxnTypeEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideRespDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.handler.AllocationAcctHandler;
import com.sunyard.woopay.service.account.handler.RefundAcctHandler;
import com.sunyard.woopay.service.account.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 分账结果查询
 */
@Slf4j
@Component
public class VirtualAcctAllocationQueryJob {

    @Autowired
    private RefundAcctHandler refundAcctHandler;

    @Autowired
    private AllocationAcctHandler allocationAcctHandler;

    @Autowired
    private VAcctTransferLogService vAcctTransferLogService;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VAcctRefundLogService vAcctRefundLogService;

    @Autowired
    private VAcctRefundConsumeLogService vAcctRefundConsumeLogService;

    @Autowired
    private VAcctRefundRechargeLogService vAcctRefundRechargeLogService;

    /**
     * 轮询交易分账结果
     */
    public void executeQueryAcctAllocationResult(){
        List<VAcctTransferLog> vAcctTransferLogs = vAcctTransferLogService.list(
                Wrappers.<VAcctTransferLog>lambdaQuery().eq(VAcctTransferLog::getStatus, AcctStatusEnum.INIT.getCode()));
        log.info("等待轮询交易分账结果 size：{}", vAcctTransferLogs.size());
        for (VAcctTransferLog vAcctTransferLog : vAcctTransferLogs){
            try {
                log.info("分账订单流水数据：{}", JSONObject.toJSON(vAcctTransferLog));
                ResponseDto responseDto = allocationAcctHandler.queryTransferResult(vAcctTransferLog);
                if(StringUtils.equals(vAcctTransferLog.getTxnType(), TxnTypeEnum.PAY.getCode())){
                    switch (AcctTypeEnum.get(vAcctTransferLog.getAcctType())) {
                        case GUARANTEE:
                            VAcctConsumeLog vAcctConsumeLog = vAcctConsumeLogService.getById(vAcctTransferLog.getTransferOrderId());
                            log.info("分账结果查询，支付记账流水数据（VAcctConsumeLog）：{}", JSONObject.toJSON(vAcctConsumeLog));
                            handlerAllocationResultByPay(responseDto, vAcctTransferLog, vAcctConsumeLog);
                            break;
                        case IMMEDIATE:
                            VAcctRechargeLog vAcctRechargeLog = vAcctRechargeLogService.getById(vAcctTransferLog.getTransferOrderId());
                            log.info("分账结果查询，支付记账流水数据（VAcctRechargeLog）：{}", JSONObject.toJSON(vAcctRechargeLog));
                            handlerAllocationResultByPay(responseDto, vAcctTransferLog, vAcctRechargeLog);
                            break;
                        default:
                            break;
                    }
                } else {
                    switch (AcctTypeEnum.get(vAcctTransferLog.getAcctType())) {
                        case GUARANTEE:
                            VAcctRefundConsumeLog vAcctRefundConsumeLog = vAcctRefundConsumeLogService.getOne(
                                    Wrappers.<VAcctRefundConsumeLog>lambdaQuery()
                                            .eq(VAcctRefundConsumeLog::getRefundConsumeId, vAcctTransferLog.getTransferOrderId()));
                            log.info("分账结果查询，退款下账流水数据（VAcctRefundConsumeLog）：{}", JSONObject.toJSON(vAcctRefundConsumeLog));
                            handlerAllocationResultByRefund(responseDto, vAcctTransferLog, vAcctRefundConsumeLog);
                            break;
                        case IMMEDIATE:
                            // 更新分账结果，退回手续费，执行退款下账
                            VAcctRefundRechargeLog vAcctRefundRechargeLog = vAcctRefundRechargeLogService.getOne(
                                    Wrappers.<VAcctRefundRechargeLog>lambdaQuery()
                                            .eq(VAcctRefundRechargeLog::getRefundRechargeId, vAcctTransferLog.getTransferOrderId()));
                            log.info("分账结果查询，退款下账流水（VAcctRefundRechargeLog）：{}", JSONObject.toJSON(vAcctRefundRechargeLog));
                            handlerAllocationResultByRefund(responseDto, vAcctTransferLog, vAcctRefundRechargeLog);
                            break;
                        default:
                            break;
                    }
                }
            } catch (Exception e){
                log.error("轮询交易分账结果失败，AcctTransferId：{}", vAcctTransferLog.getAcctTransferId(), e);
            }
        }
    }

    /**
     * 退款下账交易，退回手续费分账
     * @param responseDto
     * @param vAcctTransferLog
     * @param vAcctRefundConsumeLog
     */
    private void handlerAllocationResultByRefund(ResponseDto responseDto, VAcctTransferLog vAcctTransferLog, VAcctRefundConsumeLog vAcctRefundConsumeLog) {
        if (responseDto.isSuccess() && responseDto.getBizContent()!=null) {
            SeparateAccountProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), SeparateAccountProvideRespDto.class);
            log.info("分账结果查询，解析分账查询返回数据：{}", JSONObject.toJSON(provideRespDto));
            // 处理分账结果数据
            provideRespDto.getTransferResults()
                .stream()
                .forEach(obj -> {
                    vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                        case SUCCESS:
                            vAcctTransferLog.setRefBackId(provideRespDto.getAllocationId());
                            vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto));
                            vAcctTransferLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            VAcctRefundLog vAcctRefundLog = vAcctRefundLogService.getOne(
                                    Wrappers.<VAcctRefundLog>lambdaQuery()
                                            .eq(VAcctRefundLog::getRefundId,vAcctRefundConsumeLog.getRefundId()));
                            log.info("分账结果查询，退款下账流水数据（VAcctRefundLog）：{}", JSONObject.toJSON(vAcctRefundLog));
                            vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.REFUND.getCode());
                            allocationAcctHandler.updateAllocationRefundResult(vAcctTransferLog, vAcctRefundLog);
                            break;
                        case EXECUTE:
                            // 分账中，不做任何处理
                            break;
                        default:
                            // 分账失败
                            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            vAcctTransferLog.setErrMessage(obj.getReason());
                            vAcctTransferLogService.updateById(vAcctTransferLog);
                            // 退款下账，退回手续费失败
                            refundAllocationFaild(vAcctTransferLog);
                            break;
                    }
                });
        } else if(responseDto.isFail()){
            // 退款下账，退回手续费失败
            refundAllocationFaild(vAcctTransferLog);
            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctTransferLog.setErrCode(responseDto.getSubCode());
            vAcctTransferLog.setErrMessage(responseDto.getSubMsg());
            vAcctTransferLogService.updateById(vAcctTransferLog);
        }
    }

    /**
     * 退款下账交易，退回手续费分账
     * @param responseDto
     * @param vAcctTransferLog
     * @param vAcctRefundRechargeLog
     */
    private void handlerAllocationResultByRefund(ResponseDto responseDto, VAcctTransferLog vAcctTransferLog, VAcctRefundRechargeLog vAcctRefundRechargeLog) {
        if (responseDto.isSuccess() && responseDto.getBizContent()!=null) {
            SeparateAccountProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), SeparateAccountProvideRespDto.class);
            log.info("分账结果查询，解析分账查询返回数据：{}", JSONObject.toJSON(provideRespDto));
            // 处理分账结果数据
            provideRespDto.getTransferResults()
                .stream()
                .forEach(obj -> {
                    vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                        case SUCCESS:
                            vAcctTransferLog.setRefBackId(provideRespDto.getAllocationId());
                            vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto));
                            vAcctTransferLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            // 处理退款结果
                            VAcctRefundLog vAcctRefundLog = vAcctRefundLogService.getOne(
                                    Wrappers.<VAcctRefundLog>lambdaQuery()
                                            .eq(VAcctRefundLog::getRefundId,vAcctRefundRechargeLog.getRefundId()));
                            log.info("分账结果查询，退款下账流水数据（VAcctRefundLog）：{}", JSONObject.toJSON(vAcctRefundLog));
                            vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.REFUND.getCode());
                            allocationAcctHandler.updateAllocationRefundResult(vAcctTransferLog, vAcctRefundLog);
                            break;
                        case EXECUTE:
                            // 分账中，不做任何处理
                            break;
                        default:
                            // 分账失败
                            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            vAcctTransferLog.setErrMessage(obj.getReason());
                            vAcctTransferLogService.updateById(vAcctTransferLog);
                            // 退款下账，退回手续费失败
                            refundRechargeAllocationFaild(vAcctTransferLog);
                            break;
                    }
                });
        } else if(responseDto.isFail()){
            // 退款下账，退回手续费失败
            refundRechargeAllocationFaild(vAcctTransferLog);
            // 退款下账，退回手续费失败
            refundAllocationFaild(vAcctTransferLog);
            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctTransferLog.setErrCode(responseDto.getSubCode());
            vAcctTransferLog.setErrMessage(responseDto.getSubMsg());
            vAcctTransferLogService.updateById(vAcctTransferLog);
        }
    }

    /**
     * 更新分账结果
     * @param responseDto
     * @param vAcctTransferLog
     * @param vAcctConsumeLog
     */
    private void handlerAllocationResultByPay(ResponseDto responseDto, VAcctTransferLog vAcctTransferLog, VAcctConsumeLog vAcctConsumeLog){
        if (responseDto.isSuccess() && responseDto.getBizContent()!=null) {
            SeparateAccountProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), SeparateAccountProvideRespDto.class);
            log.info("分账结果查询，解析分账查询返回数据：{}", JSONObject.toJSON(provideRespDto));
            // 处理分账结果数据
            provideRespDto.getTransferResults()
                .stream()
                .forEach(obj -> {
                    vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                        case SUCCESS:
                            vAcctTransferLog.setRefBackId(provideRespDto.getAllocationId());
                            vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto));
                            vAcctTransferLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            // 支付记账，分账手续费
                            allocationAcctHandler.updateAllocationPayResult(vAcctTransferLog, vAcctConsumeLog);
                            break;
                        case EXECUTE:
                            // 分账中，不做任何处理
                            break;
                        default:
                            // 分账失败
                            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            vAcctTransferLog.setErrMessage(obj.getReason());
                            vAcctTransferLogService.updateById(vAcctTransferLog);
                            // 分账失败，需进一步进行补分账处理
                            vAcctConsumeLog.setAllocationFlag(AcctStatusEnum.WAIT.getCode());
                            vAcctConsumeLogService.updateById(vAcctConsumeLog);
                            break;
                    }
                });
        } else if(responseDto.isFail()){
            // 明确失败
            vAcctConsumeLog.setAllocationFlag(AcctStatusEnum.WAIT.getCode());
            vAcctConsumeLogService.updateById(vAcctConsumeLog);
            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctTransferLog.setErrCode(responseDto.getSubCode());
            vAcctTransferLog.setErrMessage(responseDto.getSubMsg());
            vAcctTransferLogService.updateById(vAcctTransferLog);
        }
    }

    /**
     * 退款交易，手续费分账退回失败
     * @param vAcctTransferLog
     */
    private void refundAllocationFaild(VAcctTransferLog vAcctTransferLog) {
        // 退款下账，退回手续费
        VAcctRefundConsumeLog vAcctRefundConsumeLog = vAcctRefundConsumeLogService.getOne(
                Wrappers.<VAcctRefundConsumeLog>lambdaQuery()
                        .eq(VAcctRefundConsumeLog::getRefundConsumeId, vAcctTransferLog.getTransferOrderId()));
        VAcctRefundLog vAcctRefundLog = vAcctRefundLogService.getOne(
                Wrappers.<VAcctRefundLog>lambdaQuery()
                        .eq(VAcctRefundLog::getRefundId,vAcctRefundConsumeLog.getRefundId()));
        vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.ALLOCATION_FAILD.getCode());
        vAcctRefundLogService.updateById(vAcctRefundLog);
    }


    /**
     * 更新分账结果
     * @param responseDto
     * @param vAcctTransferLog
     * @param vAcctRechargeLog
     */
    private void handlerAllocationResultByPay(ResponseDto responseDto, VAcctTransferLog vAcctTransferLog, VAcctRechargeLog vAcctRechargeLog){
        if (responseDto.isSuccess() && responseDto.getBizContent()!=null) {
            SeparateAccountProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), SeparateAccountProvideRespDto.class);
            log.info("分账结果查询，解析分账查询返回数据：{}", JSONObject.toJSON(provideRespDto));
            // 处理分账结果数据
            provideRespDto.getTransferResults()
                .stream()
                .forEach(obj -> {
                    vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                        case SUCCESS:
                            vAcctTransferLog.setRefBackId(provideRespDto.getAllocationId());
                            vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto));
                            vAcctTransferLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            // 支付记账，分账手续费，分账成功
                            allocationAcctHandler.updateAllocationPayResult(vAcctTransferLog, vAcctRechargeLog);
                            break;
                        case EXECUTE:
                            // 分账中，不做任何处理
                            break;
                        default:
                            // 分账失败
                            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            vAcctTransferLog.setErrMessage(obj.getReason());
                            vAcctTransferLogService.updateById(vAcctTransferLog);
                            // 分账失败，需进一步进行补分账处理
                            vAcctRechargeLog.setAllocationFlag(AcctStatusEnum.WAIT.getCode());
                            vAcctRechargeLogService.updateById(vAcctRechargeLog);
                            break;
                    }
                });
        } else if(responseDto.isFail()){
            // 分账失败，需进一步进行补分账处理
            vAcctRechargeLog.setAllocationFlag(AcctStatusEnum.WAIT.getCode());
            vAcctRechargeLogService.updateById(vAcctRechargeLog);
            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctTransferLog.setErrCode(responseDto.getSubCode());
            vAcctTransferLog.setErrMessage(responseDto.getSubMsg());
            vAcctTransferLogService.updateById(vAcctTransferLog);
        }
    }

    private void refundRechargeAllocationFaild(VAcctTransferLog vAcctTransferLog) {
        // 更新分账结果，退回手续费，执行退款下账
        VAcctRefundRechargeLog vAcctRefundRechargeLog = vAcctRefundRechargeLogService.getOne(
                Wrappers.<VAcctRefundRechargeLog>lambdaQuery()
                        .eq(VAcctRefundRechargeLog::getRefundRechargeId, vAcctTransferLog.getTransferOrderId()));
        // 处理退款结果
        VAcctRefundLog vAcctRefundLog = vAcctRefundLogService.getOne(
                Wrappers.<VAcctRefundLog>lambdaQuery()
                        .eq(VAcctRefundLog::getRefundId,vAcctRefundRechargeLog.getRefundId()));
        vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.ALLOCATION_FAILD.getCode());
        vAcctRefundLogService.updateById(vAcctRefundLog);
    }

}


