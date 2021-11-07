package com.sunyard.woopay.service.account.handler.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.AllocationFlagEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.service.account.dto.detail.TransferParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.detail.info.ProductInfo;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountQueryProvideReqDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.AllocationAcctHandler;
import com.sunyard.woopay.service.account.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/6 0006 17:56
 * @Description: 资金分账
 */
@Slf4j
@Service
public class AllocationAcctHandlerImpl implements AllocationAcctHandler {

    @Autowired
    private OutAccountSystemApi outAccountSystemApi;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VAcctTransferLogService vAcctTransferLogService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VAcctRefundLogService vAcctRefundLogService;

    @Override
    public ResponseDto sendTransferRequest(VAcctTransferLog vAcctTransferLog, String passWord) {
        // 组装请求参数
        SeparateAccountProvideReqDto provideReqDto = packParam(vAcctTransferLog, passWord);
        log.info("资金分账请求，参数：{}", JSONObject.toJSON(provideReqDto));
        try {
            ResponseDto responseDto = outAccountSystemApi.separateAccount(provideReqDto);
            log.info("资金分账请求，响应结果：{}", JSONObject.toJSON(responseDto));
            return responseDto;
        } catch (Exception e){
            log.error("发送资金分账请求，异常失败：", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }

    /**
     * 组装分账请求参数
     * @param vAcctTransferLog
     * @return
     */
    private SeparateAccountProvideReqDto packParam(VAcctTransferLog vAcctTransferLog, String passWord) {
        try {
            SeparateAccountProvideReqDto provideReqDto = new SeparateAccountProvideReqDto();
            provideReqDto.setReqOrderId(vAcctTransferLog.getAcctTransferId());
            provideReqDto.setPayBalanceAcctId(vAcctTransferLog.getRefPayBalanceAcctId());
            provideReqDto.setPassword(passWord);
            // 分账信息
            List<TransferParam> transferParams = new ArrayList<>();
            TransferParam transferParam = new TransferParam();
            transferParam.setAmount(vAcctTransferLog.getAmount());
            transferParam.setRecvBalanceId(vAcctTransferLog.getRefRecvBalanceAcctId());
            transferParam.setMetadata(vAcctTransferLog.getMetadata());
            // 扩展参数
            String extraJsonStr = JSONObject.toJSONString(vAcctTransferLog.getExtra());
            String extraStr = extraJsonStr.replace("\\", "").substring(1, extraJsonStr.replace("\\", "").length() - 1);
            JSONArray extraDetailsArray = JSONObject.parseObject(extraStr).getJSONArray("productInfos");
            Extra extra = new Extra();
            List<ProductInfo> productInfos = new ArrayList<>();
            if(null != extraDetailsArray){
                productInfos  = JSON.parseArray(extraDetailsArray.toJSONString(), ProductInfo.class);
            }
            extra.setProductInfos(productInfos);
            transferParam.setExtra(extra);
            transferParams.add(transferParam);
            provideReqDto.setTransferParams(transferParams);
            return provideReqDto;

        } catch (Exception e) {
            log.error("分账参数组装处理失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_PARAMS_ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllocationPayResult(VAcctTransferLog vAcctTransferLog, VAcctConsumeLog vAcctConsumeLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        // 更新担保确认收货流水
        vAcctTransferLog.setUpdatedTime(currentTime);
        vAcctTransferLogService.updateById(vAcctTransferLog);

        // 更新平台手续费收取商户电子账簿，增加手续费金额到电子账簿可用余额中
        VBalanceAcctInfo recvBalanceAcctInfo = new VBalanceAcctInfo();
        recvBalanceAcctInfo.setUpdatedTime(currentTime);
        recvBalanceAcctInfo.setSubBalanceAcctId(vAcctTransferLog.getRecvBalanceAcctId());
        recvBalanceAcctInfo.setFeeAllocationAmount(vAcctTransferLog.getAmount());
        vBalanceAcctInfoService.updateRecvAllocationAmount(recvBalanceAcctInfo);

        // 更新被收取手续费的二级商户电子账簿，扣减手续费余额
        VBalanceAcctInfo payBalanceAcctInfo = new VBalanceAcctInfo();
        payBalanceAcctInfo.setSubBalanceAcctId(vAcctTransferLog.getPayBalanceAcctId());
        payBalanceAcctInfo.setFeeAllocationAmount(vAcctTransferLog.getAmount());
        payBalanceAcctInfo.setUpdatedTime(currentTime);
        vBalanceAcctInfoService.updatePayAllocationAmount(payBalanceAcctInfo);

        // 更新账户充值明细流水
        vAcctConsumeLog.setAllocationFlag(AllocationFlagEnum.YES.getCode());
        vAcctConsumeLog.setUpdatedTime(currentTime);
        vAcctConsumeLogService.updateById(vAcctConsumeLog);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllocationPayResult(VAcctTransferLog vAcctTransferLog, VAcctRechargeLog vAcctRechargeLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        // 更新担保确认收货流水
        vAcctTransferLog.setUpdatedTime(currentTime);
        vAcctTransferLogService.updateById(vAcctTransferLog);

        // 更新平台手续费收取商户电子账簿，增加手续费金额到电子账簿可用余额中
        VBalanceAcctInfo recvBalanceAcctInfo = new VBalanceAcctInfo();
        recvBalanceAcctInfo.setSubBalanceAcctId(vAcctTransferLog.getRecvBalanceAcctId());
        recvBalanceAcctInfo.setFeeAllocationAmount(vAcctTransferLog.getAmount());
        recvBalanceAcctInfo.setUpdatedTime(currentTime);
        vBalanceAcctInfoService.updateRecvAllocationAmount(recvBalanceAcctInfo);

        // 更新被收取手续费的二级商户电子账簿，扣减手续费余额
        VBalanceAcctInfo payBalanceAcctInfo = new VBalanceAcctInfo();
        payBalanceAcctInfo.setSubBalanceAcctId(vAcctTransferLog.getPayBalanceAcctId());
        payBalanceAcctInfo.setFeeAllocationAmount(vAcctTransferLog.getAmount());
        payBalanceAcctInfo.setUpdatedTime(currentTime);
        vBalanceAcctInfoService.updatePayAllocationAmount(payBalanceAcctInfo);

        // 更新账户充值明细流水
        vAcctRechargeLog.setAllocationFlag(AllocationFlagEnum.YES.getCode());
        vAcctRechargeLog.setUpdatedTime(currentTime);
        vAcctRechargeLogService.updateById(vAcctRechargeLog);
    }

    @Override
    public void updateAllocationRefundResult(VAcctTransferLog vAcctTransferLog, VAcctRefundLog vAcctRefundLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        vAcctTransferLog.setUpdatedTime(currentTime);
        vAcctTransferLogService.updateById(vAcctTransferLog);

        // 分账退回手续费，从平台手续费商户电子账簿，退给原手续费付款商户电子账簿中
        VBalanceAcctInfo feeBalanceAcctInfo = new VBalanceAcctInfo();
        feeBalanceAcctInfo.setSubBalanceAcctId(vAcctTransferLog.getPayBalanceAcctId());
        feeBalanceAcctInfo.setSettledAmount(vAcctTransferLog.getAmount());
        feeBalanceAcctInfo.setUpdatedTime(currentTime);
        vBalanceAcctInfoService.updateBackAllocationAmount(feeBalanceAcctInfo);

        vAcctRefundLog.setUpdatedTime(currentTime);
        vAcctRefundLogService.updateById(vAcctRefundLog);
    }

    @Override
    public ResponseDto queryTransferResult(VAcctTransferLog vAcctTransferLog) {
        // 组装请求参数
        SeparateAccountQueryProvideReqDto provideReqDto = new SeparateAccountQueryProvideReqDto();
        provideReqDto.setReqOrderId(vAcctTransferLog.getAcctTransferId());
        log.info("资金分账结果查询请求，参数：{}", JSONObject.toJSON(provideReqDto));
        try {
            ResponseDto responseDto = outAccountSystemApi.separateAccountQuery(provideReqDto);
            log.info("资金分账结果查询请求，响应结果：{}", JSONObject.toJSON(responseDto));
            return responseDto;
        } catch (Exception e){
            log.error("发送资金分账结果查询请求，异常失败：", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }
}
