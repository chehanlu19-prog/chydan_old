package com.sunyard.woopay.service.account.handler.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AsyncFunctionFlagEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentParam;
import com.sunyard.woopay.service.account.dto.detail.GuaranteePaymentResult;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.detail.info.ProductInfo;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeDepositProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeDepositProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedGuaranteeQueryProvideReqDto;
import com.sunyard.woopay.service.account.entity.VAcctConsumeDetailLog;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VAcctLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.GuaranteeAcctHandler;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.ResultRabbitConfig;
import com.sunyard.woopay.service.account.service.*;
import com.sunyard.woopay.service.order.dto.OrderStatusDealDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/27 0027 10:45
 * @Description: 担保交易
 */
@Slf4j
@Service
public class GuaranteeAcctHandlerImpl implements GuaranteeAcctHandler {

    @Autowired
    private OutAccountSystemApi outAccountSystemApi;

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private ResultRabbitConfig rabbitDirectConfig;

    @Autowired
    private VAcctLogService vAcctLogService;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctConsumeDetailLogService vAcctConsumeDetailLogService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VAcctSumInfoService vAcctSumInfoService;

    /**
     * 合并支付担保下单主流程
     * @param vAcctConsumeLogs
     * @param vAcctLog
     */
    @Async
    @Override
    public void combinedGuaranteeAsync(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, List<VAcctConsumeLog> vAcctConsumeLogs, VAcctLog vAcctLog) {
        // 合并支付担保下单
        ResponseDto responseDto = this.combinedGuaranteeHandler(vAcctConsumeDetailLogs, vAcctLog);
        // 更新数据库状态
        updateGuaranteeResult(responseDto, vAcctLog, vAcctConsumeLogs, vAcctConsumeDetailLogs);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void precreate(VAcctLog vAcctLog, List<VAcctConsumeLog> vAcctConsumeLogs, List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs) {
        // 担保下单明细
        vAcctConsumeLogService.saveBatch(vAcctConsumeLogs);
        // 创建记账主流水
        vAcctLogService.saveVacctLog(vAcctLog);
        // 创建记账明细流水
        vAcctConsumeDetailLogService.saveBatch(vAcctConsumeDetailLogs);
    }

    /**
     * 调用合并支付担保下单接口
     * @param vAcctConsumeDetailLogs
     * @param vAcctLog
     * @return
     */
    @Override
    public ResponseDto combinedGuaranteeHandler(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, VAcctLog vAcctLog) {
        // 组装请求参数
        CombinedGuaranteeDepositProvideReqDto provideReqDto = buildCombinedParam(vAcctConsumeDetailLogs, vAcctLog);
        log.info("调用合并支付担保下单接口，组装请求参数：{}", JSONObject.toJSON(provideReqDto));
        try {
            ResponseDto responseDto = outAccountSystemApi.combinedGuaranteeDeposit(provideReqDto, SecurityConstants.FROM_IN);
            log.info("调用合并支付担保下单接口，响应结果：{}", JSONObject.toJSON(responseDto));
            return responseDto;
        } catch (Exception e) {
            log.error("调用合并支付担保下单接口，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }

    /**
     * 组装请求参数
     * @param vAcctConsumeDetailLogs
     * @param vAcctLog
     * @return
     */
    private CombinedGuaranteeDepositProvideReqDto buildCombinedParam(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, VAcctLog vAcctLog){
        try {
            // 处理数据
            CombinedGuaranteeDepositProvideReqDto provideReqDto = new CombinedGuaranteeDepositProvideReqDto();
            provideReqDto.setReqOrderId(vAcctLog.getAcctId());
            provideReqDto.setBackSeqId(vAcctLog.getChnBackId());
            provideReqDto.setBackSeqTime(vAcctLog.getChnBackTime());
            provideReqDto.setGateBankId(vAcctLog.getGateBankId());
            provideReqDto.setTotalAmount(vAcctLog.getTotalAmount());
            provideReqDto.setDepositType("1");
            // 处理明细数据
            List<GuaranteePaymentParam> guaranteeDepositReqs = vAcctConsumeDetailLogs
                    .stream()
                    .map(obj -> {
                        GuaranteePaymentParam guaranteePaymentParam = new GuaranteePaymentParam();
                        guaranteePaymentParam.setBizUsrId(obj.getBizUsrId());
                        guaranteePaymentParam.setSrcMchTransId(obj.getSrcTransId());
                        guaranteePaymentParam.setBalanceAcctId(obj.getRefRecvBalanceAcctId());
                        guaranteePaymentParam.setBackSeqId(obj.getBackSeqId());
                        guaranteePaymentParam.setBackSeqTime(obj.getBackSeqTime());
                        guaranteePaymentParam.setGateBankId(obj.getGateBankId());
                        guaranteePaymentParam.setAmount(obj.getAmount());
                        guaranteePaymentParam.setActualAmount(obj.getActualAmount());
                        guaranteePaymentParam.setFeeAmount(obj.getFeeAmount());
                        if(obj.getExtra() != null){
                            guaranteePaymentParam.setExtra(buildExtra(JSONObject.toJSONString(obj.getExtra())));
                        }
                        if(obj.getMetadata() != null){
                            guaranteePaymentParam.setMetadata(JSONObject.toJSONString(obj.getMetadata()));
                        }
                        return guaranteePaymentParam;
                        // 重组集合
                    }).collect(Collectors.toList());

            provideReqDto.setGuaranteePaymentParams(guaranteeDepositReqs);
            return provideReqDto;

        } catch (Exception e){
            log.error("担保下单交易，合并支付担保下单接口，组装请求参数失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_PARAMS_ERROR);
        }
    }

    /**
     * 组装扩展参数
     * @param extraJsonStr
     * @return
     */
    private Extra buildExtra(String extraJsonStr){
        // 解析数据
        String extraStr = extraJsonStr.replace("\\", "").substring(1, extraJsonStr.replace("\\", "").length() - 1);
        JSONArray extraDetailsArray = JSONObject.parseObject(extraStr).getJSONArray("productInfos");

        Extra extra = new Extra();
        List<ProductInfo> productInfos = new ArrayList<>();
        if(null != extraDetailsArray){
            productInfos  = JSON.parseArray(extraDetailsArray.toJSONString(), ProductInfo.class);
        }
        extra.setProductInfos(productInfos);
        return extra;
    }

    /**
     * 更新担保下单结果
     * @param guaranteeResponse
     * @param vAcctLog
     * @param vAcctConsumeLogs
     */
    @Override
    public void updateGuaranteeResult(ResponseDto guaranteeResponse, VAcctLog vAcctLog, List<VAcctConsumeLog> vAcctConsumeLogs, List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs){
        if(guaranteeResponse.isSuccess() && null!=guaranteeResponse.getBizContent()){
            // 转换响应结果
            CombinedGuaranteeDepositProvideRespDto provideRespDto = ConvertUtils
                    .convertData(guaranteeResponse.getBizContent(), CombinedGuaranteeDepositProvideRespDto.class);
            // 存放待更新的电子账簿集合
            List<VBalanceAcctInfo> vBalanceAcctInfos = new ArrayList<>();
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    vAcctLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    // 处理记账流水明细记账结果
                    handlerResultConsumeDetailLog(vAcctConsumeDetailLogs, provideRespDto);
                    // 处理记账子单结果
                    handlerAcctLogResult(vAcctConsumeDetailLogs, vAcctConsumeLogs, vBalanceAcctInfos);
                    break;
                case PARTIALLY_SUCCEE:
                    vAcctLog.setStatus(AcctStatusEnum.PARTIALLY_SUCCEE.getCode());
                    // 处理记账流水明细记账结果
                    handlerResultConsumeDetailLog(vAcctConsumeDetailLogs, provideRespDto);
                    // 处理记账子单结果
                    handlerAcctLogResult(vAcctConsumeDetailLogs, vAcctConsumeLogs, vBalanceAcctInfos);
                    break;
                case FAIL:
                    vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctConsumeDetailLogs.stream().forEach(vAcctConsumeDetailLog -> {
                        vAcctConsumeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                        vAcctConsumeDetailLog.setErrMessage(provideRespDto.getFailReason());
                        vAcctConsumeDetailLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    });
                    vAcctConsumeLogs.stream().forEach(vAcctConsumeLog -> {
                        vAcctConsumeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                        vAcctConsumeLog.setErrMessage(provideRespDto.getFailReason());
                        vAcctConsumeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    });
                    break;
                default:
                    break;
            }
            vAcctLog.setMetadata(provideRespDto.getRefBackOrderId());
            // 更新结果
            updateGuaranteePayment(vAcctLog, vAcctConsumeLogs, vAcctConsumeDetailLogs, vBalanceAcctInfos);

        } else {

            vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctConsumeLogs.stream().forEach(vAcctConsumeLog -> {
                vAcctConsumeLog.setErrCode(guaranteeResponse.getSubCode());
                vAcctConsumeLog.setErrMessage(guaranteeResponse.getSubMsg());
                vAcctConsumeLog.setStatus(AcctStatusEnum.FAIL.getCode());
            });
            vAcctConsumeDetailLogs.stream().forEach(vAcctConsumeDetailLog -> {
                vAcctConsumeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                vAcctConsumeDetailLog.setErrCode(guaranteeResponse.getSubCode());
                vAcctConsumeDetailLog.setErrMessage(guaranteeResponse.getSubMsg());
            });
            // 更新结果
            updateGuaranteePayment(vAcctLog, vAcctConsumeLogs, vAcctConsumeDetailLogs,null);
        }
        // 存放队列
        sendMsgToMq(vAcctConsumeLogs, vAcctLog);
    }

    /**
     * 处理记账子单结果
     * @param vAcctConsumeDetailLogs
     * @param vAcctConsumeLogs
     * @param vBalanceAcctInfos
     */
    public void handlerAcctLogResult(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, List<VAcctConsumeLog> vAcctConsumeLogs, List<VBalanceAcctInfo> vBalanceAcctInfos) {
        for(VAcctConsumeLog vAcctConsumeLog : vAcctConsumeLogs){
            for(int i = 0; i < vAcctConsumeDetailLogs.size(); i ++){
                if(!StringUtils.equals(vAcctConsumeLog.getAcctConsumeId(), vAcctConsumeDetailLogs.get(i).getAcctConsumeId())){
                    continue;
                }
                vAcctConsumeLog.setRefBackId(vAcctConsumeDetailLogs.get(i).getRefBackId());
                vAcctConsumeLog.setStatus(vAcctConsumeDetailLogs.get(i).getStatus());
                if(StringUtils.equals(AcctStatusEnum.SUCCESS.getCode(), vAcctConsumeDetailLogs.get(i).getStatus())){
                    VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
                    // 收款电子账簿
                    vBalanceAcctInfo.setSubBalanceAcctId(vAcctConsumeLog.getRecvBalanceAcctId());
                    // 二级商户实收金额
                    BigDecimal expensingAmount = vAcctConsumeDetailLogs.get(i).getActualAmount() == null ? BigDecimal.ZERO : vAcctConsumeDetailLogs.get(i).getActualAmount();
                    vBalanceAcctInfo.setExpensingAmount(expensingAmount);
                    // 平台收取手续费金额
                    BigDecimal feeAllocationAmount = vAcctConsumeDetailLogs.get(i).getFeeAmount() == null ? BigDecimal.ZERO : vAcctConsumeDetailLogs.get(i).getFeeAmount();
                    vBalanceAcctInfo.setFeeAllocationAmount(feeAllocationAmount);
                    vBalanceAcctInfos.add(vBalanceAcctInfo);

                    // 汇总进当日交易数据表，主要用于后续退款下账控制
                    vAcctSumInfoService.addPayAcctSumInfo(vAcctConsumeLog.getAcctDate(), vAcctConsumeDetailLogs.get(i).getAmount());
                }
            }
        }
    }

    /**
     * 更新担保下单结果
     * @param vAcctLog
     * @param vAcctConsumeLogList
     * @param vBalanceAcctInfos
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGuaranteePayment(VAcctLog vAcctLog, List<VAcctConsumeLog> vAcctConsumeLogList, List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, List<VBalanceAcctInfo> vBalanceAcctInfos) {
        if(null != vAcctLog){
            vAcctLogService.updateVacctLog(vAcctLog);
        }
        if(CollectionUtils.isNotEmpty(vAcctConsumeLogList)){
            vAcctConsumeLogService.updateBatchById(vAcctConsumeLogList);
        }
        if(CollectionUtils.isNotEmpty(vAcctConsumeDetailLogs)){
            vAcctConsumeDetailLogService.updateBatchById(vAcctConsumeDetailLogs);
        }
        if(CollectionUtils.isNotEmpty(vBalanceAcctInfos)){
            for(VBalanceAcctInfo vBalanceAcctInfo : vBalanceAcctInfos){
                // 更新电子账簿-在途资金、待分账手续费资金
                vBalanceAcctInfoService.updateAddAmount(vBalanceAcctInfo);
            }
        }
    }

    /**
     * 处理记账结果
     * @param vAcctConsumeDetailLogs
     * @param provideRespDto
     * @return
     */
    public List<VAcctConsumeDetailLog> handlerResultConsumeDetailLog(List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs, CombinedGuaranteeDepositProvideRespDto provideRespDto){
        // 获取担保结果集
        List<GuaranteePaymentResult> guaranteePaymentResults = provideRespDto.getGuaranteePaymentResults();
        // 遍历数据，处理记账结果
        for(VAcctConsumeDetailLog vAcctConsumeDetailLog : vAcctConsumeDetailLogs){
            for(int i = 0; i < guaranteePaymentResults.size(); i ++){
                if(StringUtils.equals(vAcctConsumeDetailLog.getSrcTransId(), guaranteePaymentResults.get(i).getSrcMchTransId())){
                    switch (AcctStatusEnum.get(guaranteePaymentResults.get(i).getStatus())) {
                        case SUCCESS:
                            vAcctConsumeDetailLog.setRefBackId(guaranteePaymentResults.get(i).getGuaranteeDepositId());
                            vAcctConsumeDetailLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            break;
                        case FAIL:
                            vAcctConsumeDetailLog.setRefBackId(guaranteePaymentResults.get(i).getGuaranteeDepositId());
                            vAcctConsumeDetailLog.setErrMessage(guaranteePaymentResults.get(i).getReason());
                            vAcctConsumeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            break;
                        default:
                            break;
                    }
                }
            }
            vAcctConsumeDetailLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
        }
        return vAcctConsumeDetailLogs;
    }



    @Override
    public ResponseDto queryCombinedGuaranteeHandler(VAcctLog vAcctLog) {
        // 组装请求参数
        CombinedGuaranteeQueryProvideReqDto provideReqDto = buildQueryCombinedParam(vAcctLog);
        log.info("调用合并支付担保下单查询接口，组装请求参数：{}", JSONObject.toJSON(provideReqDto));

        try {
            ResponseDto responseDto = outAccountSystemApi.combinedGuaranteeDepositQuery(provideReqDto, SecurityConstants.FROM_IN);
            log.info("调用合并支付担保下单查询接口，响应结果：{}", JSONObject.toJSON(responseDto));
            return responseDto;

        } catch (Exception e) {
            log.error("调用合并支付担保下单查询接口，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }

    private CombinedGuaranteeQueryProvideReqDto buildQueryCombinedParam(VAcctLog vAcctLog) {
        CombinedGuaranteeQueryProvideReqDto reqDto = new CombinedGuaranteeQueryProvideReqDto();
        reqDto.setReqOrderId(vAcctLog.getAcctId());
//        reqDto.setVAccountSystemInfo();
        return reqDto;

    }


    /**
     * 发送消息至队列
     * @param vAcctConsumeLogs
     */
    public void sendMsgToMq(List<VAcctConsumeLog> vAcctConsumeLogs, VAcctLog vAcctLog){
        // 组装消息内容
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        List<OrderStatusDealDto> orderStatusDealDtos = new ArrayList<>();
        for (VAcctConsumeLog vAcctConsumeLog : vAcctConsumeLogs){
            OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
            orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.PAYACCT.getCode());
            orderStatusDealDto.setMchOrdId(vAcctConsumeLog.getSrcTransId());
            orderStatusDealDto.setReqOrdId(vAcctLog.getSrcTransId());
            orderStatusDealDto.setBizSysId(vAcctConsumeLog.getBizSysId());
            orderStatusDealDto.setMerChantId(vAcctConsumeLog.getBizUsrId());
            orderStatusDealDto.setAcctStatus(vAcctConsumeLog.getStatus());
            orderStatusDealDto.setAcctErrMsg(vAcctConsumeLog.getErrMessage());
            orderStatusDealDto.setAcctDate(vAcctConsumeLog.getAcctDate());
            orderStatusDealDto.setAcctSeqId(vAcctConsumeLog.getAcctConsumeId());
            orderStatusDealDtos.add(orderStatusDealDto);
        }
        messageDto.setMessageData(JSONObject.toJSONString(orderStatusDealDtos));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        // 发送队列
        rabbitService.sendMsgDelay(
                rabbitDirectConfig.getAccountPaymentExchangeName(),
                rabbitDirectConfig.getAccountPaymentRouteKey(), messageDto, 0);
    }
}
