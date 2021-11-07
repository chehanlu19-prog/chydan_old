package com.sunyard.woopay.service.account.listener;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AllocationFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.TxnTypeEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.config.RuleConfig;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideRespDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctAuthError;
import com.sunyard.woopay.service.account.handler.AllocationAcctHandler;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.AllocationRabbitConfig;
import com.sunyard.woopay.service.account.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 20:29
 * @Description: 分账处理队列任务
 */
@Slf4j
@Component
public class AllocationRabbitListener {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private RuleConfig ruleConfig;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private AllocationRabbitConfig allocationRabbitConfig;

    @Autowired
    private AllocationAcctHandler allocationAcctHandler;

    @Autowired
    private VBalanceAcctPlatService vBalanceAcctPlatService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VAcctTransferLogService vAcctTransferLogService;

    @Autowired
    private VAccountRouteInfoService vAccountRouteInfoService;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    /**
     * 监听队列
     * @param messageDto
     * @param channel
     * @param message
     * @throws IOException
     */
    @RabbitListener(queues="${account.allocation.queue.name}")
    @RabbitHandler
    public void allocationRabbitHandler(MessageDto messageDto, Channel channel, Message message) throws IOException {
        log.info("记账（支付）结果查询，监听队列收到：{}", messageDto);
        try {
            JSONObject jsonObject = JSONObject.parseObject(messageDto.getMessageData());
            String orderId = jsonObject.getString("orderId");
            String orderType = jsonObject.getString("orderType");

            switch (AcctTypeEnum.get(orderType)) {
                case GUARANTEE:
                    // 查找记账流水
                    VAcctConsumeLog vAcctConsumeLog = vAcctConsumeLogService.getById(orderId);
                    // 判断对否已经完成分账
                    if(StringUtils.equals(vAcctConsumeLog.getAllocationFlag(), AllocationFlagEnum.YES.getCode())){
                        return;
                    }
                    // 资金到账，进行分账处理
                    handlerAllocationFee(vAcctConsumeLog);
                    break;
                case IMMEDIATE:
                    VAcctRechargeLog vAcctRechargeLog = vAcctRechargeLogService.getById(orderId);
                    // 判断对否已经完成分账
                    if(StringUtils.equals(vAcctRechargeLog.getAllocationFlag(), AllocationFlagEnum.YES.getCode())){
                        return;
                    }
                    // 资金到账，进行分账处理
                    handlerAllocationFee(vAcctRechargeLog);
                    break;
                default:
                    break;
            }

        } catch (AccountException e) {
            // 可重试
            log.error("记账（支付）结果查询失败，data:{}", messageDto.getMessageId(), e);
            retryToMq(messageDto);

        } catch (Exception e) {
            // 不可重试
            log.error("记账（支付）结果查询，执行失败，data:{}", messageDto.getMessageId(), e);
            // TODO 记录数据库人工处理，从队列中移除

        } finally {
            // 移除队列
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        }
    }

    /**
     * 担保交易，分账（手续费）
     * @param vAcctConsumeLog
     */
    private void handlerAllocationFee(VAcctConsumeLog vAcctConsumeLog) {
        if(null == vAcctConsumeLog){
            throw new RuntimeException("记账流水不存在");
        }
        // 创建分账流水
        VAcctTransferLog vAcctTransferLog = buildAllocation(vAcctConsumeLog);
        vAcctTransferLogService.record(vAcctTransferLog);
        // 查询电子账簿密码
        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                        .eq(VBalanceAcctInfo::getSubBalanceAcctId, vAcctTransferLog.getPayBalanceAcctId()));
        if(null == vBalanceAcctInfo) {
            throw new RuntimeException("用户电子账簿查询失败");
        }
        // 分账处理
        log.info("开始进行分账处理");
        ResponseDto responseDto = allocationAcctHandler.sendTransferRequest(vAcctTransferLog, vBalanceAcctInfo.getPassword());
        log.info("返回分账处理结果：{}", JSONObject.toJSON(responseDto));
        // 更新结果
        handlerAllocationResult(responseDto, vAcctTransferLog, vAcctConsumeLog);
    }

    private void handlerAllocationFee(VAcctRechargeLog vAcctRechargeLog) {
        if(null == vAcctRechargeLog){
            throw new RuntimeException("记账流水不存在");
        }
        // 创建分账流水
        VAcctTransferLog vAcctTransferLog = buildAllocation(vAcctRechargeLog);
        vAcctTransferLogService.record(vAcctTransferLog);
        // 查询电子账簿密码
        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                        .eq(VBalanceAcctInfo::getSubBalanceAcctId, vAcctTransferLog.getPayBalanceAcctId()));
        if(null == vBalanceAcctInfo) {
            throw new RuntimeException("用户电子账簿查询失败");
        }
        // 分账处理
        log.info("开始进行分账处理");
        ResponseDto responseDto = allocationAcctHandler.sendTransferRequest(vAcctTransferLog, vBalanceAcctInfo.getPassword());
        log.info("返回分账处理结果：{}", JSONObject.toJSON(responseDto));
        // 更新结果
        handlerAllocationResult(responseDto, vAcctTransferLog, vAcctRechargeLog);
    }

    /**
     * 更新分账结果
     * @param responseDto
     * @param vAcctTransferLog
     * @param vAcctRechargeLog
     */
    private void handlerAllocationResult(ResponseDto responseDto, VAcctTransferLog vAcctTransferLog, VAcctRechargeLog vAcctRechargeLog){
        if (responseDto.isSuccess() && responseDto.getBizContent()!=null) {
            SeparateAccountProvideRespDto provideRespDto = ConvertUtils
                    .convertData(responseDto.getBizContent(), SeparateAccountProvideRespDto.class);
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
                                // 分账成功
                                allocationAcctHandler.updateAllocationPayResult(vAcctTransferLog, vAcctRechargeLog);
                                break;
                            case FAIL:
                                // 分账失败
                                vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
                                vAcctTransferLog.setErrMessage(obj.getReason());
                                vAcctTransferLogService.updateById(vAcctTransferLog);
                                vAcctRechargeLog.setAllocationFlag(AcctStatusEnum.FAIL.getCode());
                                vAcctRechargeLogService.updateById(vAcctRechargeLog);
                                break;
                            default:
                                break;
                        }
                    });
        } else if(responseDto.isFail()){
            // 明确失败
            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctTransferLog.setErrCode(responseDto.getSubCode());
            vAcctTransferLog.setErrMessage(responseDto.getSubMsg());
            vAcctTransferLogService.updateById(vAcctTransferLog);

            vAcctRechargeLog.setAllocationFlag(AcctStatusEnum.FAIL.getCode());
            vAcctRechargeLogService.updateById(vAcctRechargeLog);
        }
    }

    /**
     * 更新分账结果
     * @param responseDto
     * @param vAcctTransferLog
     * @param vAcctConsumeLog
     */
    private void handlerAllocationResult(ResponseDto responseDto, VAcctTransferLog vAcctTransferLog, VAcctConsumeLog vAcctConsumeLog){
        if (responseDto.isSuccess() && responseDto.getBizContent()!=null) {
            SeparateAccountProvideRespDto provideRespDto = ConvertUtils
                    .convertData(responseDto.getBizContent(), SeparateAccountProvideRespDto.class);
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
                                // 分账成功
                                allocationAcctHandler.updateAllocationPayResult(vAcctTransferLog, vAcctConsumeLog);
                                break;
                            case FAIL:
                                // 分账失败
                                vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
                                vAcctTransferLog.setErrMessage(obj.getReason());
                                vAcctTransferLogService.updateById(vAcctTransferLog);
                                vAcctConsumeLog.setAllocationFlag(AcctStatusEnum.FAIL.getCode());
                                vAcctConsumeLogService.updateById(vAcctConsumeLog);
                                break;
                            default:
                                break;
                        }
                    });
        } else if(responseDto.isFail()){
            // 明确失败
            vAcctTransferLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctTransferLog.setErrCode(responseDto.getSubCode());
            vAcctTransferLog.setErrMessage(responseDto.getSubMsg());
            vAcctTransferLogService.updateById(vAcctTransferLog);
            vAcctConsumeLog.setAllocationFlag(AcctStatusEnum.FAIL.getCode());
            vAcctConsumeLogService.updateById(vAcctConsumeLog);
        }
    }

    /**
     * 组建分账流水数据
     * @param vAcctConsumeLog
     * @return
     */
    public VAcctTransferLog buildAllocation(VAcctConsumeLog vAcctConsumeLog) {
        // 查询账户路由配置
        VAccountRouteInfo vAccountRouteInfo =vAccountRouteInfoService.getById(vAcctConsumeLog.getAcctRouteId());
        if(null == vAccountRouteInfo){
            throw new AccountException(AcctAuthError.INVALID_ACCOUNTSYS_ID);
        }
        // 查询平台电子账簿
        VBalanceAcctPlat vBalanceAcctPlat = vBalanceAcctPlatService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctPlat.class)
                        .eq(VBalanceAcctPlat::getBizSysId, vAcctConsumeLog.getBizSysId())
                        .eq(VBalanceAcctPlat::getAccountSysId, vAccountRouteInfo.getAccountSysId())
                        .eq(VBalanceAcctPlat::getBalanceType, "02"));
        log.info("查询平台交易手续费账簿，data：{}", JSONObject.toJSON(vBalanceAcctPlat));
        if(null == vBalanceAcctPlat){
            throw new AccountException(AcctAuthError.BIZSYS_TXN_BALANCE_NOT_CONFIGURED);
        }
        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                        .eq(VBalanceAcctInfo::getRefBalanceAcctId, vBalanceAcctPlat.getBalanceAcctId()));
        if(null == vBalanceAcctInfo) {
            throw new RuntimeException("平台手续费电子账簿查询失败");
        }
        // 组装分账流水数据
        VAcctTransferLog vAcctTransferLog = new VAcctTransferLog();
        BeanUtils.copyProperties(vAcctConsumeLog, vAcctTransferLog);
        vAcctTransferLog.setTransferOrderId(vAcctConsumeLog.getAcctConsumeId());
        vAcctTransferLog.setAmount(vAcctConsumeLog.getFeeAmount());
        vAcctTransferLog.setAcctType(AcctTypeEnum.GUARANTEE.getCode());
        vAcctTransferLog.setAcctTransferId(sequence.nextNo());
        vAcctTransferLog.setTxnType(TxnTypeEnum.PAY.getCode());
        /*vAcctTransferLog.setPayBalanceAcctId(vAcctConsumeLog.getPayBalanceAcctId());
        vAcctTransferLog.setRecvBalanceAcctId(vBalanceAcctInfo.getSubBalanceAcctId());
        vAcctTransferLog.setRefPayBalanceAcctId(vAcctConsumeLog.getRefRecvBalanceAcctId());
        vAcctTransferLog.setRefRecvBalanceAcctId(vBalanceAcctPlat.getBalanceAcctId());*/

        vAcctTransferLog.setPayBalanceAcctId(vAcctConsumeLog.getRecvBalanceAcctId());
        vAcctTransferLog.setRefPayBalanceAcctId(vAcctConsumeLog.getRefPayBalanceAcctId());
        vAcctTransferLog.setRecvBalanceAcctId(vBalanceAcctInfo.getSubBalanceAcctId());
        vAcctTransferLog.setRefRecvBalanceAcctId(vBalanceAcctPlat.getBalanceAcctId());

        vAcctTransferLog.setAcctDate(DateUtils.getDate());
        String extraJsonStr = JSONObject.toJSONString(vAcctTransferLog.getExtra());
        String extraStr = extraJsonStr.replace("\\", "").substring(1, extraJsonStr.replace("\\", "").length() - 1);
        vAcctTransferLog.setExtra(extraStr);
        return vAcctTransferLog;
    }


    /**
     * 组建分账流水数据
     * @param vAcctRechargeLog
     * @return
     */
    public VAcctTransferLog buildAllocation(VAcctRechargeLog vAcctRechargeLog) {
        // 查询账户路由配置
        VAccountRouteInfo vAccountRouteInfo =vAccountRouteInfoService.getById(vAcctRechargeLog.getAcctRouteId());
        if(null == vAccountRouteInfo){
            throw new AccountException(AcctAuthError.INVALID_ACCOUNTSYS_ID);
        }
        // 查询平台手续费收取电子账簿
        VBalanceAcctPlat vBalanceAcctPlat = vBalanceAcctPlatService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctPlat.class)
                        .eq(VBalanceAcctPlat::getBizSysId, vAcctRechargeLog.getBizSysId())
                        .eq(VBalanceAcctPlat::getAccountSysId, vAccountRouteInfo.getAccountSysId())
                        .eq(VBalanceAcctPlat::getBalanceType, "02"));
        log.info("查询平台交易手续费账簿，data：{}", JSONObject.toJSON(vBalanceAcctPlat));
        if(null == vBalanceAcctPlat){
            throw new AccountException(AcctAuthError.BIZSYS_TXN_BALANCE_NOT_CONFIGURED);
        }
        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                        .eq(VBalanceAcctInfo::getRefBalanceAcctId, vBalanceAcctPlat.getBalanceAcctId()));
        if(null == vBalanceAcctInfo) {
            throw new RuntimeException("平台手续费电子账簿查询失败");
        }
        // 组装分账流水数据
        VAcctTransferLog vAcctTransferLog = new VAcctTransferLog();
        BeanUtils.copyProperties(vAcctRechargeLog, vAcctTransferLog);
        vAcctTransferLog.setTransferOrderId(vAcctRechargeLog.getAcctRechargeId());
        vAcctTransferLog.setAmount(vAcctRechargeLog.getFeeAmount());
        vAcctTransferLog.setAcctType(AcctTypeEnum.IMMEDIATE.getCode());
        vAcctTransferLog.setAcctTransferId(sequence.nextNo());
        // 商户电子账簿
        vAcctTransferLog.setPayBalanceAcctId(vAcctRechargeLog.getBalanceAcctId());
        vAcctTransferLog.setRefPayBalanceAcctId(vAcctRechargeLog.getRefBalanceAcctId());
        // 平台手续费电子账簿
        vAcctTransferLog.setRecvBalanceAcctId(vBalanceAcctInfo.getSubBalanceAcctId());
        vAcctTransferLog.setRefRecvBalanceAcctId(vBalanceAcctPlat.getBalanceAcctId());

        vAcctTransferLog.setAcctDate(DateUtils.getDate());
        String extraJsonStr = JSONObject.toJSONString(vAcctTransferLog.getExtra());
        String extraStr = extraJsonStr.replace("\\", "")
                .substring(1, extraJsonStr.replace("\\", "").length() - 1);
        vAcctTransferLog.setExtra(extraStr);
        vAcctTransferLog.setTxnType(TxnTypeEnum.PAY.getCode());
        return vAcctTransferLog;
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
                allocationRabbitConfig.getAllocationExchangeName(),
                allocationRabbitConfig.getAllocationRouteKey(), messageDto, delayTime);
    }
}
