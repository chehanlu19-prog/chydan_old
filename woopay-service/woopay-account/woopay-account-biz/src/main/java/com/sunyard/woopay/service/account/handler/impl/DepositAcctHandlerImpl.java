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
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.detail.DepositReqParam;
import com.sunyard.woopay.service.account.dto.detail.DepositRespParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.detail.info.ProductInfo;
import com.sunyard.woopay.service.account.dto.provide.trade.*;
import com.sunyard.woopay.service.account.entity.VAcctLog;
import com.sunyard.woopay.service.account.entity.VAcctRechargeDetailLog;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.DepositAcctHandler;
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
 * @DateTime: 2021/4/27 0027 10:58
 * @Description: 即时到账交易
 */
@Slf4j
@Service
public class DepositAcctHandlerImpl implements DepositAcctHandler {

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private ResultRabbitConfig rabbitDirectConfig;

    @Autowired
    private OutAccountSystemApi outAccountSystemApi;

    @Autowired
    private VAcctLogService vAcctLogService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VAcctRechargeDetailLogService vAcctRechargeDetailLogService;

    @Autowired
    private VAcctSumInfoService vAcctSumInfoService;

    /**
     * 合单支付充值（主流程）
     * @param vAcctRechargeLogs
     * @param vAcctLog
     */
    @Async
    @Override
    public void combinedDepositAsync(List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, List<VAcctRechargeLog> vAcctRechargeLogs, VAcctLog vAcctLog) {
        // 调用接口
        ResponseDto responseDto = this.combinedDepositHandler(vAcctRechargeDetailLogs, vAcctLog);
        // 更新结果
        updateCombinedDepositsResult(responseDto, vAcctLog, vAcctRechargeLogs, vAcctRechargeDetailLogs);
    }

    @Override
    public void precreate(VAcctLog vAcctLog, List<VAcctRechargeLog> vAcctRechargeLogs, List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs) {
        // 创建记账主流水
        vAcctLogService.saveVacctLog(vAcctLog);
        // 批量创建记账充值流水
        vAcctRechargeLogService.saveBatch(vAcctRechargeLogs);
        // 批量创建记账充值明细流水
        vAcctRechargeDetailLogService.saveBatch(vAcctRechargeDetailLogs);
    }

    /**
     * 组装支付充值请求参数
     * @param vAcctRechargeLog
     * @return
     */
    public DepositsProvideReqDto packDepositParam(VAcctRechargeLog vAcctRechargeLog) {
        // 组装请求参数
        DepositsProvideReqDto provideReqDto = new DepositsProvideReqDto();
        try {
            BeanUtils.copyProperties(vAcctRechargeLog, DepositsProvideReqDto.class);
            provideReqDto.setAmount(vAcctRechargeLog.getAmount());
            provideReqDto.setBalanceId(vAcctRechargeLog.getRefBalanceAcctId());
            provideReqDto.setDepositType("1");
            provideReqDto.setBackSeqId(vAcctRechargeLog.getBackSeqId());
            provideReqDto.setBackSeqTime(vAcctRechargeLog.getBackSeqTime());
            provideReqDto.setGateBankId(vAcctRechargeLog.getGateBankId());
            provideReqDto.setReqOrderId(vAcctRechargeLog.getAcctRechargeId());
            // 扩展参数
            Extra extra = new Extra();
            List<ProductInfo> productInfos = new ArrayList<>(1);
            ProductInfo productInfo = new ProductInfo();
            productInfo.setOrderAmount(vAcctRechargeLog.getAmount());
            productInfo.setOrderNo(vAcctRechargeLog.getSrcTransId());
            productInfo.setProductCount("1");
            productInfo.setProductName("");
            productInfos.add(productInfo);
            extra.setProductInfos(productInfos);
            provideReqDto.setExtra(extra);
        } catch (Exception e) {
            log.error("组装支付充值请求参数，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_PARAMS_ERROR);
        }
        return provideReqDto;
    }

    /**
     * 更新结果
     * @param responseDto
     * @param vAcctLog
     * @param vAcctRechargeLog
     * @param vBalanceAcctInfo
     */
    private void updateDepositsResult(ResponseDto responseDto, VAcctLog vAcctLog,
                                      VAcctRechargeLog vAcctRechargeLog, VBalanceAcctInfo vBalanceAcctInfo){
        if(responseDto.isSuccess() && responseDto.getBizContent()!=null){
            // 解析支付充值结果
            DepositsProvideRespDto depositsProvideRespDto = ConvertUtils
                    .convertData(responseDto.getBizContent(), DepositsProvideRespDto.class);
            vAcctRechargeLog.setRefBackData(JSONObject.toJSONString(depositsProvideRespDto.getOutbackData()));
            switch (AcctStatusEnum.get(depositsProvideRespDto.getStatus())){
                case SUCCESS:
                    // 成功
                    vAcctRechargeLog.setRefBackId(depositsProvideRespDto.getDepositId());
                    // 更新支付充值流水状态
                    vAcctRechargeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    // 更新主流水状态
                    vAcctLog.setStatus(AcctStatusEnum.EXECUTE.getCode());
                    break;
                case FAIL:
                    // 失败
                    vAcctRechargeLog.setErrMessage(depositsProvideRespDto.getReason());
                    vAcctRechargeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    // 更新主流水状态
                    vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    break;
                default:
                    vAcctRechargeLog.setErrMessage(depositsProvideRespDto.getReason());
                    vAcctRechargeLog.setStatus(AcctStatusEnum.EXECUTE.getCode());
                    // 更新主流水状态
                    vAcctLog.setStatus(AcctStatusEnum.EXECUTE.getCode());
                    break;
            }
            // 更新结果
            updateImmediateReceipt(vAcctLog, vAcctRechargeLog, vBalanceAcctInfo);
        } else {
            // 支付充值未成功
            throw new AccountException(responseDto.getSubCode(), responseDto.getSubMsg());
        }
    }

    /**
     * 更新结果
     * @param vAcctLog
     * @param vAcctRechargeLog
     * @param vBalanceAcctInfo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateImmediateReceipt(VAcctLog vAcctLog, VAcctRechargeLog vAcctRechargeLog, VBalanceAcctInfo vBalanceAcctInfo){
        if(null != vAcctLog){
            vAcctLogService.updateVacctLog(vAcctLog);
        }
        if(null != vAcctRechargeLog){
            vAcctRechargeLogService.updateRechargeLog(vAcctRechargeLog);
        }
        if(null != vBalanceAcctInfo){
            // 电子账簿更新在途资金
            vBalanceAcctInfo.setPendingAmount(vBalanceAcctInfo.getPendingAmount().add(vAcctRechargeLog.getAmount()));
            vBalanceAcctInfoService.update(vBalanceAcctInfo);
        }
    }



    /**
     * 发送结果通知队列
     * @param vAcctRechargeLogs
     * @param vAcctLog
     */
    public void sendMsgToMq(List<VAcctRechargeLog> vAcctRechargeLogs, VAcctLog vAcctLog){
        // 组装消息内容
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        // 处理记账结果
        List<OrderStatusDealDto> orderStatusDealDtos = new ArrayList<>();
        for (VAcctRechargeLog vAcctRechargeLog : vAcctRechargeLogs){
            if(StringUtils.equals(vAcctRechargeLog.getStatus(), AcctStatusEnum.SUCCESS.getCode())){
                OrderStatusDealDto orderStatusDealDto = new OrderStatusDealDto();
                orderStatusDealDto.setFunctionFlag(AsyncFunctionFlagEnum.PAYACCT.getCode());
                orderStatusDealDto.setMchOrdId(vAcctRechargeLog.getSrcTransId());
                orderStatusDealDto.setReqOrdId(vAcctLog.getSrcTransId());
                orderStatusDealDto.setBizSysId(vAcctRechargeLog.getBizSysId());
                orderStatusDealDto.setMerChantId(vAcctRechargeLog.getBizUsrId());
                orderStatusDealDto.setAcctStatus(vAcctRechargeLog.getStatus());
                orderStatusDealDto.setAcctErrMsg(vAcctRechargeLog.getErrMessage());
                orderStatusDealDto.setAcctDate(vAcctRechargeLog.getAcctDate());
                orderStatusDealDto.setAcctSeqId(vAcctRechargeLog.getAcctRechargeId());
                orderStatusDealDtos.add(orderStatusDealDto);
            }
        }
        messageDto.setMessageData(JSONObject.toJSONString(orderStatusDealDtos));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        rabbitService.sendMsgDelay(
                rabbitDirectConfig.getAccountPaymentExchangeName(),
                rabbitDirectConfig.getAccountPaymentRouteKey(), messageDto, 0);
    }

    @Override
    public ResponseDto combinedDepositHandler(List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs,
                                              VAcctLog vAcctLog) {
        // 组装请求参数
        CombinedDepositsProvideReqDto provideReqDto = buildParam(vAcctRechargeDetailLogs, vAcctLog);
        log.info("调用合并支付充值接口，组装请求参数：{}", JSONObject.toJSON(provideReqDto));
        try {
            // 发送请求
            ResponseDto responseDto = outAccountSystemApi.combinedDeposit(provideReqDto, SecurityConstants.FROM_IN);
            log.info("调用合并支付充值接口，返回响应参数：{}", JSONObject.toJSON(responseDto));
            return responseDto;
        } catch (Exception e) {
            log.error("调用合并支付充值接口，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }

    private CombinedDepositsProvideReqDto buildParam(List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, VAcctLog vAcctLog) {
        try {
            // 组装请求参数
            CombinedDepositsProvideReqDto provideReqDto = new CombinedDepositsProvideReqDto();
            BeanUtils.copyProperties(vAcctLog, DepositsProvideReqDto.class);

            provideReqDto.setCombinedReqOrderId(vAcctLog.getAcctId());
            provideReqDto.setDepositType("1");
            provideReqDto.setBackSeqId(vAcctLog.getChnBackId());
            provideReqDto.setBackSeqTime(vAcctLog.getChnBackTime());
            provideReqDto.setGateBankId(vAcctLog.getGateBankId());

            List<DepositReqParam> depositParams = vAcctRechargeDetailLogs
                    .stream()
                    .map(obj -> {
                        DepositReqParam depositReqParam = new DepositReqParam();
                        depositReqParam.setSrcMchTransId(obj.getSrcTransId());
                        depositReqParam.setBalanceAcctId(obj.getRefBalanceAcctId());
                        depositReqParam.setAmount(obj.getAmount());
                        depositReqParam.setFeeAmount(obj.getFeeAmount());
                        depositReqParam.setActualAmount(obj.getActualAmount());
                        // 充值类型：1.充值 2.消费
                        depositReqParam.setDepositType("2");
                        depositReqParam.setGateBankId(obj.getGateBankId());
                        depositReqParam.setBackSeqId(obj.getBackSeqId());
                        depositReqParam.setBackSeqTime(obj.getBackSeqTime());
                        depositReqParam.setMetadata(JSONObject.toJSONString(obj.getMetadata()));
                        if(obj.getExtra() != null){
                            depositReqParam.setExtra(buildExtra(JSONObject.toJSONString(obj.getExtra())));
                        }
                        if(obj.getMetadata() != null){
                            depositReqParam.setMetadata(JSONObject.toJSONString(obj.getMetadata()));
                        }
                        return depositReqParam;
                    })
                    .collect(Collectors.toList());
            provideReqDto.setDepositParams(depositParams);
            return provideReqDto;

        } catch (Exception e) {
            log.error("合并支付充值请求参数，组装失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_PARAMS_ERROR);
        }
    }

    /**
     * 组装扩展参数
     * @param extraJsonStr
     * @return
     */
    private Extra buildExtra(String extraJsonStr){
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

    @Override
    public void updateCombinedDepositsResult(ResponseDto responseDto, VAcctLog vAcctLog, List<VAcctRechargeLog> vAcctRechargeLogs, List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs) {
        if(responseDto.isSuccess()){
            // 解析支付充值结果
            CombinedDepositsProvideRespDto provideRespDto = ConvertUtils
                    .convertData(responseDto.getBizContent(), CombinedDepositsProvideRespDto.class);
            // 电子账簿集合
            List<VBalanceAcctInfo> vBalanceAcctInfos = new ArrayList<>();
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    vAcctLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    // 处理明细结果集
                    handlerResultRechargeDetailLog(vAcctRechargeDetailLogs, provideRespDto);
                    handlerCombinedDeposits(vAcctRechargeLogs, vBalanceAcctInfos, provideRespDto);
                    break;
                case PARTIALLY_SUCCEE:
                    vAcctLog.setStatus(AcctStatusEnum.PARTIALLY_SUCCEE.getCode());
                    // 处理明细结果集
                    handlerResultRechargeDetailLog(vAcctRechargeDetailLogs, provideRespDto);
                    handlerResultRecharge(vAcctRechargeDetailLogs, vAcctRechargeLogs, vBalanceAcctInfos);
                    break;
                case FAIL:
                    // 记账结果失败，更新记账流水
                    vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctRechargeDetailLogs.stream().forEach(vAcctRechargeDetailLog -> {
                        vAcctRechargeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                        vAcctRechargeDetailLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    });
                    vAcctRechargeLogs.stream().forEach(vAcctRechargeLog -> {
                        vAcctRechargeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                        vAcctRechargeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    });
                    break;
                default:
                    break;
            }
            // 更新结果
            vAcctLog.setMetadata(provideRespDto.getCombinedDepositId());
            updateCombinedDeposits(vAcctLog, vAcctRechargeLogs, vAcctRechargeDetailLogs, vBalanceAcctInfos);

        } else {

            vAcctLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctRechargeLogs.stream().forEach(vAcctRechargeLog -> {
                vAcctRechargeLog.setErrCode(responseDto.getSubCode());
                vAcctRechargeLog.setErrMessage(responseDto.getSubMsg());
                vAcctRechargeLog.setStatus(AcctStatusEnum.FAIL.getCode());
            });
            vAcctRechargeDetailLogs.stream().forEach(vAcctRechargeDetailLog -> {
                vAcctRechargeDetailLog.setErrCode(responseDto.getSubCode());
                vAcctRechargeDetailLog.setErrMessage(responseDto.getSubMsg());
                vAcctRechargeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
            });
            // 更新结果
            updateCombinedDeposits(vAcctLog, vAcctRechargeLogs, vAcctRechargeDetailLogs, null);
        }
        // 存放结果通知队列
        sendMsgToMq(vAcctRechargeLogs, vAcctLog);
    }

    /**
     * 处理充值结果
     * @param vAcctRechargeDetailLogs
     * @param vAcctRechargeLogs
     * @param vBalanceAcctInfos
     */
    private void handlerResultRecharge(List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, List<VAcctRechargeLog> vAcctRechargeLogs, List<VBalanceAcctInfo> vBalanceAcctInfos) {
        for(VAcctRechargeLog vAcctRechargeLog : vAcctRechargeLogs){
            for(int i = 0; i < vAcctRechargeDetailLogs.size(); i ++){
                if(!StringUtils.equals(vAcctRechargeLog.getAcctRechargeId(), vAcctRechargeDetailLogs.get(i).getAcctRechargeId())){
                    continue;
                }
                vAcctRechargeLog.setRefBackId(vAcctRechargeDetailLogs.get(i).getRefBackId());
                vAcctRechargeLog.setStatus(vAcctRechargeDetailLogs.get(i).getStatus());
                if(StringUtils.equals(AcctStatusEnum.SUCCESS.getCode(), vAcctRechargeDetailLogs.get(i).getStatus())){
                    VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
                    vBalanceAcctInfo.setSubBalanceAcctId(vAcctRechargeLog.getBalanceAcctId());
                    // 二级商户实收金额
                    BigDecimal expensingAmount = vAcctRechargeDetailLogs.get(i).getActualAmount() == null ? BigDecimal.ZERO : vAcctRechargeDetailLogs.get(i).getActualAmount();
                    vBalanceAcctInfo.setExpensingAmount(expensingAmount);

                    // 平台收取手续费金额
                    BigDecimal feeAllocationAmount = vAcctRechargeDetailLogs.get(i).getFeeAmount() == null ? BigDecimal.ZERO : vAcctRechargeDetailLogs.get(i).getFeeAmount();
                    vBalanceAcctInfo.setFeeAllocationAmount(feeAllocationAmount);
                    vBalanceAcctInfos.add(vBalanceAcctInfo);
                }
            }
        }
    }

    /**
     * 处理即时到账交易明细
     * @param vAcctRechargeDetailLogs
     * @param provideRespDto
     */
    private List<VAcctRechargeDetailLog> handlerResultRechargeDetailLog(List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, CombinedDepositsProvideRespDto provideRespDto) {
        // 获取响应结果明细数据
        List<DepositRespParam> depositResults = provideRespDto.getDepositResults();
        for(VAcctRechargeDetailLog vAcctRechargeDetailLog : vAcctRechargeDetailLogs){
            for(int i = 0; i < depositResults.size(); i ++){
                // 根据商户订单号，匹配数据是否同一笔
                if(StringUtils.equals(vAcctRechargeDetailLog.getSrcTransId(), depositResults.get(i).getSrcMchTransId()))
                {
                    switch (AcctStatusEnum.get(depositResults.get(i).getStatus())) {
                        case SUCCESS:
                            vAcctRechargeDetailLog.setRefBackId(depositResults.get(i).getDepositId());
                            vAcctRechargeDetailLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            break;
                        case FAIL:
                            vAcctRechargeDetailLog.setRefBackId(depositResults.get(i).getDepositId());
                            vAcctRechargeDetailLog.setErrMessage(depositResults.get(i).getReason());
                            vAcctRechargeDetailLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            break;
                        default:
                            break;
                    }
                }
            }
            vAcctRechargeDetailLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
        }
        return vAcctRechargeDetailLogs;
    }

    /**
     * 更新交易结果
     * @param vAcctLog
     * @param vAcctRechargeLogs
     * @param vBalanceAcctInfos
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCombinedDeposits(VAcctLog vAcctLog, List<VAcctRechargeLog> vAcctRechargeLogs,
                                       List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs, List<VBalanceAcctInfo> vBalanceAcctInfos) {
        if(null != vAcctLog){
            vAcctLogService.updateVacctLog(vAcctLog);
        }
        if(CollectionUtils.isNotEmpty(vAcctRechargeLogs)){
            vAcctRechargeLogService.updateBatchById(vAcctRechargeLogs);
        }
        if(CollectionUtils.isNotEmpty(vAcctRechargeDetailLogs)){
            vAcctRechargeDetailLogService.updateBatchById(vAcctRechargeDetailLogs);
        }
        if(CollectionUtils.isNotEmpty(vBalanceAcctInfos)){
            // 处理数据
            for(VBalanceAcctInfo vBalanceAcctInfo : vBalanceAcctInfos){
                // 更新电子账簿-在途资金、待分账手续费资金
                log.info("更新电子账簿：{}", JSONObject.toJSON(vBalanceAcctInfo));
                vBalanceAcctInfoService.updateAddAmount(vBalanceAcctInfo);
            }
        }
    }

    private void handlerCombinedDeposits(List<VAcctRechargeLog> vAcctRechargeLogs, List<VBalanceAcctInfo> vBalanceAcctInfos, CombinedDepositsProvideRespDto provideRespDto) {
        List<DepositRespParam> depositResults = provideRespDto.getDepositResults();
        for(VAcctRechargeLog vAcctRechargeLog : vAcctRechargeLogs){
            for(int i = 0; i < depositResults.size(); i ++){
                if(StringUtils.equals(vAcctRechargeLog.getSrcTransId(), depositResults.get(i).getSrcMchTransId()))
                {
                    switch (AcctStatusEnum.get(depositResults.get(i).getStatus())) {
                        case SUCCESS:
                            vAcctRechargeLog.setRefBackId(depositResults.get(i).getDepositId());
                            vAcctRechargeLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                            VBalanceAcctInfo vBalanceAcctInfo = new VBalanceAcctInfo();
                            vBalanceAcctInfo.setSubBalanceAcctId(vAcctRechargeLog.getBalanceAcctId());
                            // 二级商户实收金额
                            BigDecimal expensingAmount = vAcctRechargeLog.getActualAmount() == null ? BigDecimal.ZERO : vAcctRechargeLog.getActualAmount();
                            vBalanceAcctInfo.setExpensingAmount(expensingAmount);
                            // 平台收取手续费金额
                            BigDecimal feeAllocationAmount = vAcctRechargeLog.getFeeAmount() == null ? BigDecimal.ZERO : vAcctRechargeLog.getFeeAmount();
                            vBalanceAcctInfo.setFeeAllocationAmount(feeAllocationAmount);
                            vBalanceAcctInfos.add(vBalanceAcctInfo);
                            log.info("汇总当日交易数据总额");
                            // 汇总进当日交易数据表，主要用于后续退款下账控制
                            vAcctSumInfoService.addPayAcctSumInfo(vAcctRechargeLog.getAcctDate(), depositResults.get(i).getAmount());
                            break;
                        case FAIL:
                            vAcctRechargeLog.setRefBackId(depositResults.get(i).getDepositId());
                            vAcctRechargeLog.setErrMessage(depositResults.get(i).getReason());
                            vAcctRechargeLog.setStatus(AcctStatusEnum.FAIL.getCode());
                            break;
                        default:
                            break;
                    }
                }
            }
            vAcctRechargeLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
        }
    }

    @Override
    public ResponseDto queryCombinedDepositHandler(VAcctLog vAcctLog) {
        // 组装请求参数
        CombinedDepositsQueryProvideReqDto provideReqDto = buildQueryParam(vAcctLog);
        log.info("调用合并支付充值查询接口，组装请求参数：{}", JSONObject.toJSON(provideReqDto));

        try {
            // 发送请求
            ResponseDto responseDto = outAccountSystemApi.combinedDepositQuery(provideReqDto, SecurityConstants.FROM_IN);
            log.info("调用合并支付充值查询接口，返回响应参数：{}", JSONObject.toJSON(responseDto));
            return responseDto;

        } catch (Exception e) {
            log.error("调用合并支付充值查询接口，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }

    private CombinedDepositsQueryProvideReqDto buildQueryParam(VAcctLog vAcctLog) {
        CombinedDepositsQueryProvideReqDto provideReqDto = new CombinedDepositsQueryProvideReqDto();
        provideReqDto.setCombinedReqOrderId(vAcctLog.getAcctId());
//        provideReqDto.setCombinedDepositId();
        return provideReqDto;
    }
}
