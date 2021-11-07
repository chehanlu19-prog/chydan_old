package com.sunyard.woopay.service.account.handler.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.RefundQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideRespDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctAuthError;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.AllocationAcctHandler;
import com.sunyard.woopay.service.account.handler.RefundAcctHandler;
import com.sunyard.woopay.service.account.rabbitmq.config.ResultRabbitConfig;
import com.sunyard.woopay.service.account.service.*;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/7 0007 23:22
 * @Description: TODO
 */
@Slf4j
@Service
public class RefundAcctHandlerImpl implements RefundAcctHandler {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private OutAccountSystemApi outAccountSystemApi;

    @Autowired
    private VAcctRefundLogService vAcctRefundLogService;

    @Autowired
    private VAcctRefundConsumeLogService vAcctRefundConsumeLogService;

    @Autowired
    private VAcctRefundRechargeLogService vAcctRefundRechargeLogService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private ResultRabbitConfig rabbitDirectConfig;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AllocationAcctHandler allocationAcctHandler;

    @Autowired
    private VAcctTransferLogService vAcctTransferLogService;

    @Autowired
    private VBalanceAcctPlatService vBalanceAcctPlatService;

    /**
     * 退款下账（即时到账）
     * @param vAcctRefundLog
     * @param vAcctRefundRechargeLog
     * @param vAcctLog
     * @param vAcctRechargeLog
     */
    @Async
    @Override
    public void refundHandlerAsync(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog, VAcctLog vAcctLog, VAcctRechargeLog vAcctRechargeLog) {
        try {
            // 原记账流水有手续费，并且已经完成分账，退款时需要将手续费由平台再分账给原收款商户
            if(vAcctRechargeLog.getFeeAmount().compareTo(BigDecimal.ZERO) != 0
                    && StringUtils.equals(vAcctRechargeLog.getAllocationFlag(), AllocationFlagEnum.YES.getCode())){

                log.info("退款下账，创建手续费分账退回流水");
                VAcctTransferLog vAcctTransferLog = buildTransferLog(vAcctRefundRechargeLog, vAcctRechargeLog);
                vAcctTransferLogService.record(vAcctTransferLog);
                log.info("开始进行手续费分账退回处理");
                ResponseDto responseDto = allocationHandler(vAcctTransferLog);
                log.info("更新处理手续费分账退回结果：{}", JSONObject.toJSON(responseDto));
                handlerRefundAllocationResult(responseDto, vAcctTransferLog, vAcctLog, vAcctRechargeLog, vAcctRefundLog, vAcctRefundRechargeLog);

            } else {
                log.info("进行退款下账处理");
                ResponseDto responseDto = refundHandler(vAcctRefundRechargeLog.getRefundId(), vAcctRefundRechargeLog.getOriRefBackId(), vAcctRefundRechargeLog.getAmount());
                log.info("返回退款下账处理结果：{}", JSONObject.toJSON(responseDto));
                log.info("退款下账主流水（vAcctRefundLog）：{}", JSONObject.toJSON(vAcctRefundLog));
                log.info("退款下账流水（vAcctRefundRechargeLog）：{}", JSONObject.toJSON(vAcctRefundRechargeLog));
                log.info("退款下账，原支付记账明细（vAcctRechargeLog）流水：{}", JSONObject.toJSON(vAcctRechargeLog));
                handlerRefundRechargeResult(vAcctRefundLog, vAcctRefundRechargeLog, vAcctRechargeLog, responseDto);
            }

        } catch (Exception e){
            log.error("退款下账业务，执行异常失败", e);
            // 处理失败
//            sendRefundRechargeMsgToMq(vAcctRefundLog, vAcctRefundRechargeLog, AcctStatusEnum.FAIL.getCode(), e.getMessage());
        }
    }

    private void handlerRefundAllocationResult(ResponseDto responseDto, VAcctTransferLog vAcctTransferLog,
                                               VAcctLog vAcctLog, VAcctRechargeLog vAcctRechargeLog,
                                               VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog){
        if(responseDto.isSuccess()){
            SeparateAccountProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), SeparateAccountProvideRespDto.class);
            log.info("解析分账结果数据：{}", JSONObject.toJSON(provideRespDto));
            // 处理分账结果数据
            provideRespDto.getTransferResults()
                .stream()
                .forEach(obj -> {
                    vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                        case SUCCESS:
                            // 分账成功
                            vAcctTransferLog.setRefBackId(provideRespDto.getAllocationId());
                            vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto));
                            vAcctTransferLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            // 更新分账结果
                            vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.REFUND.getCode());
                            allocationAcctHandler.updateAllocationRefundResult(vAcctTransferLog, vAcctRefundLog);

                            log.info("进行退款下账处理（有手续费）");
                            ResponseDto refundResponseDto = refundHandler(vAcctRefundRechargeLog.getRefundId(), vAcctRefundRechargeLog.getOriRefBackId(), vAcctRefundRechargeLog.getAmount());
                            log.info("返回退款下账处理（有手续费）结果：{}", JSONObject.toJSON(responseDto));
                            log.info("退款下账主流水（vAcctRefundLog）：{}", JSONObject.toJSON(vAcctRefundLog));
                            log.info("退款下账流水（vAcctRefundRechargeLog）：{}", JSONObject.toJSON(vAcctRefundRechargeLog));
                            log.info("退款下账，原支付记账明细（vAcctRechargeLog）流水：{}", JSONObject.toJSON(vAcctRechargeLog));
                            handlerRefundRechargeResult(vAcctRefundLog, vAcctRefundRechargeLog, vAcctRechargeLog, refundResponseDto);
                            break;
                        case FAIL:
                            // 分账失败
                            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            vAcctTransferLog.setErrMessage(obj.getReason());
                            vAcctTransferLogService.updateById(vAcctTransferLog);
                            // 分账失败
                            vAcctRechargeLog.setAllocationFlag(AllocationFlagEnum.FAILD.getCode());
                            vAcctRechargeLogService.updateById(vAcctRechargeLog);
                            break;
                        default:
                            break;
                    }
                });
        } else {
            // 返回响应处理失败
            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctTransferLog.setErrCode(responseDto.getSubCode());
            vAcctTransferLog.setErrMessage(responseDto.getSubMsg());
            vAcctTransferLogService.updateById(vAcctTransferLog);
            vAcctRechargeLog.setAllocationFlag(AllocationFlagEnum.FAILD.getCode());
            vAcctRechargeLogService.updateById(vAcctRechargeLog);
        }
    }

    /**
     * 退款下账（担保支付）
     * @param vAcctRefundLog
     * @param vAcctRefundConsumeLog
     * @param vAcctLog
     * @param vAcctConsumeLog
     */
    @Async
    @Override
    public void refundHandlerAsync(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog, VAcctLog vAcctLog, VAcctConsumeLog vAcctConsumeLog) {
        try {
            // 原记账流水有手续费，并且已经完成手续费分账，退款时需要将手续费由平台再分账给商户
            if(vAcctConsumeLog.getFeeAmount().compareTo(BigDecimal.ZERO) != 0
                    && StringUtils.equals(vAcctConsumeLog.getAllocationFlag(), AllocationFlagEnum.YES.getCode())){
                log.info("退款下账，创建手续费分账退回流水");
                VAcctTransferLog vAcctTransferLog = buildTransferLog(vAcctRefundConsumeLog, vAcctConsumeLog);
                vAcctTransferLogService.record(vAcctTransferLog);
                log.info("开始进行手续费分账退回处理");
                ResponseDto responseDto = allocationHandler(vAcctTransferLog);
                log.info("更新处理手续费分账退回结果：{}", JSONObject.toJSON(responseDto));
                handlerRefundAllocation(responseDto, vAcctTransferLog, vAcctLog, vAcctConsumeLog, vAcctRefundLog, vAcctRefundConsumeLog);

            } else {
                log.info("进行退款下账处理");
                ResponseDto responseDto = refundHandler(vAcctRefundConsumeLog.getRefundId(), vAcctRefundConsumeLog.getOriRefBackId(), vAcctRefundConsumeLog.getAmount());
                log.info("返回退款下账处理结果：{}", JSONObject.toJSON(responseDto));
                log.info("退款下账主流水（vAcctRefundLog）：{}", JSONObject.toJSON(vAcctRefundLog));
                log.info("退款下账主流水（vAcctRefundConsumeLog）：{}", JSONObject.toJSON(vAcctRefundConsumeLog));
                log.info("退款下账，原支付记账明细（vAcctConsumeLog）流水：{}", JSONObject.toJSON(vAcctConsumeLog));
                handlerRefundConsumeResult(vAcctRefundLog, vAcctRefundConsumeLog, vAcctConsumeLog, responseDto);
            }

        } catch (Exception e){
            log.error("退款下账业务，执行异常失败", e);
            // 处理失败
//            sendConsumeRefundMsgToMq(vAcctRefundLog, vAcctRefundConsumeLog, AcctStatusEnum.FAIL.getCode(), e.getMessage());
        }
    }

    /**
     * 处理退款手续费分账退回结果
     * @param responseDto
     * @param vAcctTransferLog
     * @param vAcctLog
     * @param vAcctConsumeLog
     * @param vAcctRefundLog
     * @param vAcctRefundConsumeLog
     */
    private void handlerRefundAllocation(ResponseDto responseDto, VAcctTransferLog vAcctTransferLog,
                                         VAcctLog vAcctLog, VAcctConsumeLog vAcctConsumeLog,
                                         VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog){
        if(responseDto.isSuccess()){
            SeparateAccountProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), SeparateAccountProvideRespDto.class);
            log.info("解析分账结果数据：{}", JSONObject.toJSON(provideRespDto));
            // 处理分账结果数据
            provideRespDto.getTransferResults()
                .stream()
                .forEach(obj -> {
                    vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                        case SUCCESS:
                            // 分账成功
                            vAcctTransferLog.setRefBackId(provideRespDto.getAllocationId());
                            vAcctTransferLog.setRefBackData(JSONObject.toJSONString(provideRespDto));
                            vAcctTransferLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.REFUND.getCode());
                            allocationAcctHandler.updateAllocationRefundResult(vAcctTransferLog, vAcctRefundLog);
                            log.info("进行退款下账处理（有手续费）");
                            ResponseDto refundResponseDto = refundHandler(vAcctRefundConsumeLog.getRefundId(), vAcctRefundConsumeLog.getOriRefBackId(), vAcctRefundConsumeLog.getAmount());
                            log.info("返回退款下账处理（有手续费）结果：{}", JSONObject.toJSON(responseDto));
                            // 处理退款结果
                            log.info("退款下账主流水（vAcctRefundLog）：{}", JSONObject.toJSON(vAcctRefundLog));
                            log.info("退款下账主流水（vAcctRefundConsumeLog）：{}", JSONObject.toJSON(vAcctRefundConsumeLog));
                            log.info("退款下账，原支付记账明细（vAcctConsumeLog）流水：{}", JSONObject.toJSON(vAcctConsumeLog));
                            handlerRefundConsumeResult(vAcctRefundLog, vAcctRefundConsumeLog, vAcctConsumeLog, refundResponseDto);
                            break;
                        case FAIL:
                            // 分账失败
                            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            vAcctTransferLog.setErrMessage(obj.getReason());
                            vAcctTransferLogService.updateById(vAcctTransferLog);
                            vAcctConsumeLog.setAllocationFlag(AllocationFlagEnum.FAILD.getCode());
                            vAcctConsumeLogService.updateById(vAcctConsumeLog);
                            break;
                        default:
                            break;
                    }
                });
        } else {
            // 返回响应处理失败
            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctTransferLog.setErrCode(responseDto.getSubCode());
            vAcctTransferLog.setErrMessage(responseDto.getSubMsg());
            vAcctTransferLogService.updateById(vAcctTransferLog);
            vAcctConsumeLog.setAllocationFlag(AllocationFlagEnum.FAILD.getCode());
            vAcctConsumeLogService.updateById(vAcctConsumeLog);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void precreateRefund(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctRefundLog.setCreatedTime(currentTime);
        vAcctRefundLog.setUpdatedTime(currentTime);
        vAcctRefundLog.setQueryFlag(QueryFlagEnum.NO.getCode());
        vAcctRefundLog.setNotifyFlag(IsNotifyFlagEnum.NO.getCode());
        vAcctRefundLog.setStatus(AcctStatusEnum.INIT.getCode());
        vAcctRefundLogService.save(vAcctRefundLog);

        vAcctRefundRechargeLog.setCreatedTime(currentTime);
        vAcctRefundRechargeLog.setUpdatedTime(currentTime);
        vAcctRefundRechargeLog.setRetryFlag(RetryFlagEnum.NO.getCode());
        vAcctRefundRechargeLog.setNotifyFlag(IsNotifyFlagEnum.NO.getCode());
        vAcctRefundRechargeLog.setStatus(AcctStatusEnum.INIT.getCode());
        vAcctRefundRechargeLogService.save(vAcctRefundRechargeLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void precreateRefund(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctRefundLog.setCreatedTime(currentTime);
        vAcctRefundLog.setUpdatedTime(currentTime);
        vAcctRefundLog.setStatus(AcctStatusEnum.INIT.getCode());
        vAcctRefundLog.setQueryFlag(QueryFlagEnum.NO.getCode());
        vAcctRefundLog.setNotifyFlag(IsNotifyFlagEnum.NO.getCode());
        vAcctRefundLogService.save(vAcctRefundLog);

        vAcctRefundConsumeLog.setCreatedTime(currentTime);
        vAcctRefundConsumeLog.setUpdatedTime(currentTime);
        vAcctRefundConsumeLog.setRetryFlag(RetryFlagEnum.NO.getCode());
        vAcctRefundConsumeLog.setNotifyFlag(IsNotifyFlagEnum.NO.getCode());
        vAcctRefundConsumeLog.setStatus(AcctStatusEnum.INIT.getCode());
        vAcctRefundConsumeLogService.save(vAcctRefundConsumeLog);
    }

    /**
     * 分账处理
     * @param vAcctTransferLog
     * @return
     */
    private ResponseDto allocationHandler(VAcctTransferLog vAcctTransferLog ) {
        // 查询商户电子账簿密码
        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                        .eq(VBalanceAcctInfo::getSubBalanceAcctId, vAcctTransferLog.getRecvBalanceAcctId()));
        if(null == vBalanceAcctInfo) {
            throw new RuntimeException("用户电子账簿查询失败");
        }
        ResponseDto responseDto = allocationAcctHandler.sendTransferRequest(vAcctTransferLog, vBalanceAcctInfo.getPassword());
        log.info("分账结果：【{}】", JSONObject.toJSON(responseDto));
        return responseDto;
    }

    /**
     * 组件分账流水（及时到账）
     * @param vAcctRechargeLog
     * @return
     */
    public VAcctTransferLog buildTransferLog(VAcctRefundRechargeLog vAcctRefundRechargeLog, VAcctRechargeLog vAcctRechargeLog) {
        VBalanceAcctPlat vBalanceAcctPlat = vBalanceAcctPlatService
                .findOne(vAcctRechargeLog.getBizSysId(), "02", vAcctRechargeLog.getAcctRouteId());
        log.info("查询平台交易手续费账簿，data：{}", JSONObject.toJSON(vBalanceAcctPlat));
        if(null == vBalanceAcctPlat){
            throw new AuthValidateException(AcctAuthError.BIZSYS_TXN_BALANCE_NOT_CONFIGURED);
        }
        // 组装分账流水数据
        VAcctTransferLog vAcctTransferLog = new VAcctTransferLog();
        BeanUtils.copyProperties(vAcctRechargeLog, vAcctTransferLog);
        vAcctTransferLog.setTransferOrderId(vAcctRefundRechargeLog.getRefundRechargeId());
        vAcctTransferLog.setAmount(vAcctRechargeLog.getFeeAmount());
        vAcctTransferLog.setTxnType(TxnTypeEnum.REFUND.getCode());
        vAcctTransferLog.setAcctType(AcctTypeEnum.IMMEDIATE.getCode());
        vAcctTransferLog.setAcctTransferId(sequence.nextNo());
        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                        .eq(VBalanceAcctInfo::getRefBalanceAcctId, vBalanceAcctPlat.getBalanceAcctId()));
        if(null == vBalanceAcctInfo) {
            throw new RuntimeException("平台手续费电子账簿查询失败");
        }
        // 平台手续费电子账簿
        vAcctTransferLog.setPayBalanceAcctId(vBalanceAcctInfo.getSubBalanceAcctId());
        vAcctTransferLog.setRefPayBalanceAcctId(vBalanceAcctPlat.getBalanceAcctId());
        // 商户电子账簿
        vAcctTransferLog.setRecvBalanceAcctId(vAcctRechargeLog.getBalanceAcctId());
        vAcctTransferLog.setRefRecvBalanceAcctId(vAcctRechargeLog.getRefBalanceAcctId());
        vAcctTransferLog.setAcctDate(DateUtils.getDate());
        return vAcctTransferLog;
    }

    /**
     * 组建分账流水数据（担保下单）
     * @param vAcctConsumeLog
     * @return
     */
    public VAcctTransferLog buildTransferLog(VAcctRefundConsumeLog vAcctRefundConsumeLog, VAcctConsumeLog vAcctConsumeLog) {
        VBalanceAcctPlat vBalanceAcctPlat = vBalanceAcctPlatService
                .findOne(vAcctConsumeLog.getBizSysId(), "02", vAcctConsumeLog.getAcctRouteId());
        log.info("查询平台交易手续费账簿，data：{}", JSONObject.toJSON(vBalanceAcctPlat));
        if(null == vBalanceAcctPlat){
            throw new AuthValidateException(AcctAuthError.BIZSYS_TXN_BALANCE_NOT_CONFIGURED);
        }
        // 组装分账流水数据
        VAcctTransferLog vAcctTransferLog = new VAcctTransferLog();
        BeanUtils.copyProperties(vAcctConsumeLog, vAcctTransferLog);
        vAcctTransferLog.setTransferOrderId(vAcctRefundConsumeLog.getRefundConsumeId());
        vAcctTransferLog.setAmount(vAcctConsumeLog.getFeeAmount());
        vAcctTransferLog.setAcctType(AcctTypeEnum.GUARANTEE.getCode());
        vAcctTransferLog.setAcctTransferId(sequence.nextNo());

        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                        .eq(VBalanceAcctInfo::getRefBalanceAcctId, vBalanceAcctPlat.getBalanceAcctId()));
        if(null == vBalanceAcctInfo) {
            throw new RuntimeException("平台手续费电子账簿查询失败");
        }
        // 平台手续费电子账簿
        vAcctTransferLog.setPayBalanceAcctId(vBalanceAcctInfo.getSubBalanceAcctId());
        vAcctTransferLog.setRefPayBalanceAcctId(vBalanceAcctInfo.getRefBalanceAcctId());
        // 商户电子账簿
        vAcctTransferLog.setRecvBalanceAcctId(vAcctConsumeLog.getRecvBalanceAcctId());
        vAcctTransferLog.setRefRecvBalanceAcctId(vAcctConsumeLog.getRefRecvBalanceAcctId());

        vAcctTransferLog.setAcctDate(DateUtils.getDate());
        vAcctTransferLog.setTxnType(TxnTypeEnum.REFUND.getCode());
        return vAcctTransferLog;
    }

    /**
     * 调用退款接口
     * @param refundId
     * @param oriRefBackId
     * @param amount
     * @return
     */
    public ResponseDto refundHandler(String refundId, String oriRefBackId, BigDecimal amount){
        try {
            RefundProvideReqDto refundProvideReqDto = new RefundProvideReqDto();
            refundProvideReqDto.setRefundId(refundId);
            refundProvideReqDto.setAmount(amount);
            refundProvideReqDto.setRefBackId(oriRefBackId);
            ResponseDto responseDto = outAccountSystemApi.refund(refundProvideReqDto, SecurityConstants.FROM_IN);
            return responseDto;
        } catch (Exception e) {
            log.error("调用退款下账接口，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }

    /**
     * 发送消息至队列
     * @param vAcctRefundLog
     */
    private void sendRefundRechargeMsgToMq(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog, String acctStatus, String acctErrMsg){
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        // 退款详情
        OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
        orderStatusDealDto.setBizSysId(vAcctRefundLog.getBizSysId());
        orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.REFUNDACCT.getCode());
        orderStatusDealDto.setMerChantId(vAcctRefundLog.getBizUsrId());
		orderStatusDealDto.setMchOrdId(vAcctRefundRechargeLog.getSrcTransId());
		orderStatusDealDto.setRefOrdId(vAcctRefundLog.getReqRefundId());
        orderStatusDealDto.setReqOrdId(vAcctRefundLog.getSrcTransId());
        orderStatusDealDto.setAcctStatus(acctStatus);
        orderStatusDealDto.setAcctErrMsg(acctErrMsg);
        orderStatusDealDto.setAcctSeqId(vAcctRefundRechargeLog.getRefundRechargeId());
        orderStatusDealDto.setAcctDate(vAcctRefundRechargeLog.getAcctDate());
        orderStatusDealDto.setRefAmt(vAcctRefundLog.getAmount());
        messageDto.setMessageData(JSONObject.toJSONString(orderStatusDealDto));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        // 将消息数据，携带绑定键值，发送到交换机
        rabbitTemplate.convertAndSend(rabbitDirectConfig.getAccountRrefundExchangeName(), rabbitDirectConfig.getAccountRefundRouteKey(), messageDto);
    }

    /**
     * 更新退款结果
     * @param vAcctRefundLog
     * @param vAcctRefundRechargeLog
     * @param vAcctLog
     * @param vAcctRechargeLog
     * @param responseDto
     */
    public void handlerRefundRechargeResult(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog, VAcctRechargeLog vAcctRechargeLog, ResponseDto responseDto) {
        if(responseDto.isSuccess()){
            RefundProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), RefundProvideRespDto.class);
            vAcctRefundRechargeLog.setRefBackId(provideRespDto.getBackRefundId());
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    // 更新记账订单退款状态
                    vAcctRefundLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctRefundRechargeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctRefundRechargeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    vAcctRechargeLog.setRefundAmount(vAcctRefundRechargeLog.getAmount());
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
        log.info("更新退款下账结果");
        updateRechargeRefund(vAcctRefundLog, vAcctRefundRechargeLog, vAcctRechargeLog);
        log.info("发送退款结果至消息队列");
		sendRefundRechargeMsgToMq(vAcctRefundLog, vAcctRefundRechargeLog, vAcctRefundLog.getStatus(), vAcctRefundRechargeLog.getErrMessage());
    }


    /**
     * 更新退款结果
     * @param vAcctRefundLog
     * @param vAcctRefundConsumeLog
     * @param vAcctLog
     * @param vAcctConsumeLog
     * @param responseDto
     */
    public void handlerRefundConsumeResult(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog,
                                           VAcctConsumeLog vAcctConsumeLog, ResponseDto responseDto) {
        if(responseDto.isSuccess()){
            RefundProvideRespDto provideRespDto = ConvertUtils.convertData(responseDto.getBizContent(), RefundProvideRespDto.class);
            vAcctRefundConsumeLog.setRefBackId(provideRespDto.getBackRefundId());
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    // 更新记账订单退款状态
                    vAcctRefundLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctRefundConsumeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctRefundConsumeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    vAcctConsumeLog.setRefundAmount(vAcctRefundConsumeLog.getAmount());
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
        log.info("更新退款下账结果");
        updateConsumeRefund(vAcctRefundLog, vAcctRefundConsumeLog, vAcctConsumeLog);
        log.info("发送退款下账结果至队列");
        sendConsumeRefundMsgToMq(vAcctRefundLog, vAcctRefundConsumeLog, vAcctRefundLog.getStatus(), vAcctRefundConsumeLog.getErrMessage());
    }

    /**
     * 发送下账结果至队列
     * @param vAcctRefundLog
     * @param vAcctRefundConsumeLog
     * @param acctStatus
     * @param acctErrMsg
     */
	private void sendConsumeRefundMsgToMq(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog, String acctStatus, String acctErrMsg) {
		MessageDto messageDto = new MessageDto();
		messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
		// 退款详情
		OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
		orderStatusDealDto.setBizSysId(vAcctRefundLog.getBizSysId());
		orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.REFUNDACCT.getCode());
		orderStatusDealDto.setMerChantId(vAcctRefundLog.getBizUsrId());
		orderStatusDealDto.setMchOrdId(vAcctRefundConsumeLog.getSrcTransId());
		orderStatusDealDto.setReqOrdId(vAcctRefundLog.getSrcTransId());
		orderStatusDealDto.setRefOrdId(vAcctRefundLog.getReqRefundId());
		orderStatusDealDto.setAcctSeqId(vAcctRefundConsumeLog.getRefundConsumeId());
		orderStatusDealDto.setAcctDate(vAcctRefundConsumeLog.getAcctDate());
		orderStatusDealDto.setRefAmt(vAcctRefundLog.getAmount());
        orderStatusDealDto.setAcctStatus(acctStatus);
        orderStatusDealDto.setAcctErrMsg(acctErrMsg);
		messageDto.setMessageData(JSONObject.toJSONString(orderStatusDealDto));
		messageDto.setNotifyCount(0);
		messageDto.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		// 将消息数据，携带绑定键值，发送到交换机
		rabbitTemplate.convertAndSend(rabbitDirectConfig.getAccountRrefundExchangeName(), rabbitDirectConfig.getAccountRefundRouteKey(), messageDto);
	}

	@Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRechargeRefund(VAcctRefundLog vAcctRefundLog, VAcctRefundRechargeLog vAcctRefundRechargeLog, VAcctRechargeLog vAcctRechargeLog) {

	    // 更新退款主流水记录
        vAcctRefundLogService.updateVAcctRefundLog(vAcctRefundLog);
        // 更新退款明细数据
        vAcctRefundRechargeLogService.updateVAcctRefundRechargeLog(vAcctRefundRechargeLog);

        // 退款下账成功，更新卖家二级商电子账簿可用余额，记减
        if(StringUtils.equals(vAcctRefundRechargeLog.getStatus(), AcctStatusEnum.SUCCESS.getCode())){
            LocalDateTime currentTime = LocalDateTime.now();
            // 有手续费
            if(vAcctRechargeLog.getFeeAmount().compareTo(BigDecimal.ZERO) != 0){
                VBalanceAcctInfo recvBalanceAcctInfo = new VBalanceAcctInfo();
                recvBalanceAcctInfo.setSubBalanceAcctId(vAcctRechargeLog.getBalanceAcctId());
                // 分账失败或未完成分账，电子账簿可用余额和手续费余额都对应扣除
                if(StringUtils.equals(vAcctRechargeLog.getAllocationFlag(), AllocationFlagEnum.FAILD.getCode())
                        || StringUtils.equals(vAcctRechargeLog.getAllocationFlag(), AllocationFlagEnum.NO.getCode())){
                    recvBalanceAcctInfo.setSettledAmount(vAcctRechargeLog.getActualAmount());
                    recvBalanceAcctInfo.setFeeAllocationAmount(vAcctRechargeLog.getFeeAmount());
                    recvBalanceAcctInfo.setUpdatedTime(currentTime);
                    vBalanceAcctInfoService.updateBackRecvAmountNotAllocation(recvBalanceAcctInfo, vAcctRechargeLog.getArrivalFlag());
                } else {
                    recvBalanceAcctInfo.setExpensingAmount(vAcctRechargeLog.getActualAmount());
                    recvBalanceAcctInfo.setUpdatedTime(currentTime);
                    vBalanceAcctInfoService.updateBackRecvAmount(recvBalanceAcctInfo, vAcctRechargeLog.getArrivalFlag());
                }
            }else {
                log.info("更新电子账簿余额资金 ^_^");
                // 无手续费
                VBalanceAcctInfo recvBalanceAcctInfo = new VBalanceAcctInfo();
                recvBalanceAcctInfo.setSubBalanceAcctId(vAcctRechargeLog.getBalanceAcctId());
                recvBalanceAcctInfo.setExpensingAmount(vAcctRechargeLog.getActualAmount());
                recvBalanceAcctInfo.setUpdatedTime(currentTime);
                vBalanceAcctInfoService.updateBackRecvAmount(recvBalanceAcctInfo, vAcctRechargeLog.getArrivalFlag());
            }
            // 更新原支付记账流水
            vAcctRechargeLog.setUpdatedTime(currentTime);
            vAcctRechargeLogService.updateRefundResult(vAcctRechargeLog);
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConsumeRefund(VAcctRefundLog vAcctRefundLog, VAcctRefundConsumeLog vAcctRefundConsumeLog, VAcctConsumeLog vAcctConsumeLog) {
        // 更新退款主流水记录
        vAcctRefundLogService.updateVAcctRefundLog(vAcctRefundLog);
        // 更新退款明细数据
        vAcctRefundConsumeLogService.updateVAcctRefundConsumeLog(vAcctRefundConsumeLog);
        // 退款成功
        if(StringUtils.equals(vAcctRefundConsumeLog.getStatus(), AcctStatusEnum.SUCCESS.getCode())){
            LocalDateTime currentTime = LocalDateTime.now();
            if(vAcctConsumeLog.getFeeAmount().compareTo(BigDecimal.ZERO) != 0){
                VBalanceAcctInfo recvBalanceAcctInfo = new VBalanceAcctInfo();
                recvBalanceAcctInfo.setSubBalanceAcctId(vAcctConsumeLog.getRecvBalanceAcctId());
                // 分账失败，电子账簿可用余额和手续费余额都对应扣除
                if(StringUtils.equals(vAcctConsumeLog.getAllocationFlag(), AllocationFlagEnum.FAILD.getCode())
                        || StringUtils.equals(vAcctConsumeLog.getAllocationFlag(), AllocationFlagEnum.NO.getCode())){
                    recvBalanceAcctInfo.setSettledAmount(vAcctConsumeLog.getActualAmount());
                    recvBalanceAcctInfo.setFeeAllocationAmount(vAcctConsumeLog.getFeeAmount());
                    recvBalanceAcctInfo.setUpdatedTime(currentTime);
                    vBalanceAcctInfoService.updateBackRecvAmountNotAllocation(recvBalanceAcctInfo, vAcctConsumeLog.getArrivalFlag());
                } else {
                    recvBalanceAcctInfo.setExpensingAmount(vAcctConsumeLog.getActualAmount());
                    recvBalanceAcctInfo.setUpdatedTime(currentTime);
                    vBalanceAcctInfoService.updateBackRecvAmount(recvBalanceAcctInfo, vAcctConsumeLog.getArrivalFlag());
                }
            } else {
                log.info("更新电子账簿余额资金 ^_^");
                VBalanceAcctInfo recvBalanceAcctInfo = new VBalanceAcctInfo();
                recvBalanceAcctInfo.setSubBalanceAcctId(vAcctConsumeLog.getRecvBalanceAcctId());
                recvBalanceAcctInfo.setExpensingAmount(vAcctConsumeLog.getActualAmount());
                recvBalanceAcctInfo.setUpdatedTime(currentTime);
                vBalanceAcctInfoService.updateBackRecvAmount(recvBalanceAcctInfo, vAcctConsumeLog.getArrivalFlag());
            }
            // 更新原支付记账流水
            vAcctConsumeLog.setUpdatedTime(currentTime);
            vAcctConsumeLogService.updateRefundResult(vAcctConsumeLog);
        }
    }

    @Override
    public ResponseDto queryRefundResult(String refundId, String backRefundId) {
        try {
            RefundQueryProvideReqDto refundProvideReqDto = new RefundQueryProvideReqDto();
            refundProvideReqDto.setRefundId(refundId);
            refundProvideReqDto.setBackRefundId(backRefundId);
            log.info("调用退款查询结果接口，组装请求参数：{}", JSONObject.toJSON(refundProvideReqDto));

            ResponseDto responseDto = outAccountSystemApi.refundQuery(refundProvideReqDto, SecurityConstants.FROM_IN);
            log.info("调用退款查询结果接口，响应结果：{}", JSONObject.toJSON(responseDto));
            return responseDto;
        } catch (Exception e) {
            log.error("调用退款查询结果接口，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }
}
