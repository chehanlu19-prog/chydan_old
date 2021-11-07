package com.sunyard.woopay.service.account.handler.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.service.account.dto.detail.info.BankAcctInfo;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsQueryProvideReqDto;
import com.sunyard.woopay.service.account.entity.VAcctWithdrawalsLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.WithdrawalHandler;
import com.sunyard.woopay.service.account.service.VAcctWithdrawalsLogService;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 提现处理实现
 */
@Slf4j
@Service
public class WithdrawalHandlerImpl implements WithdrawalHandler {

    @Autowired
    private OutAccountSystemApi outAccountSystemApi;

    @Autowired
    private VAcctWithdrawalsLogService vAcctWithdrawalsLogService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Override
    public ResponseDto withdrawalCreate(VAcctWithdrawalsLog vAcctWithdrawalsLog, VBalanceAcctInfo vBalanceAcctInfo) {
        // 组装请求参数
        WithdrawalsProvideReqDto provideReqDto = buildReqParam(vAcctWithdrawalsLog, vBalanceAcctInfo);
        log.info("调用提现创建接口，组装请求参数：{}", JSONObject.toJSON(provideReqDto));
        try {
            ResponseDto responseDto = outAccountSystemApi.withdrawalsCreate(provideReqDto, SecurityConstants.FROM_IN);
            log.info("调用提现创建接口，响应结果：{}", JSONObject.toJSON(responseDto));
            return responseDto;
        } catch (Exception e) {
            log.error("调用提现创建接口，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }

    /**
     * 组装请求参数
     * @param vAcctWithdrawalsLog
     * @param vBalanceAcctInfo
     * @return
     */
    private WithdrawalsProvideReqDto buildReqParam(VAcctWithdrawalsLog vAcctWithdrawalsLog, VBalanceAcctInfo vBalanceAcctInfo) {
        try {
            WithdrawalsProvideReqDto provideReqDto = new WithdrawalsProvideReqDto();
            provideReqDto.setReqOrderId(vAcctWithdrawalsLog.getWithdrawalsId());
            provideReqDto.setAmount(vAcctWithdrawalsLog.getAmount());
            provideReqDto.setFeeAmount(vAcctWithdrawalsLog.getFeeAmount());
            provideReqDto.setBalanceId(vBalanceAcctInfo.getRefBalanceAcctId());
            JSONObject jsonObject = JSONObject.parseObject(vAcctWithdrawalsLog.getBankAcctInfo().toString());
            BankAcctInfo bankAcctInfo = JSONObject.toJavaObject(jsonObject, BankAcctInfo.class);
            if(null == bankAcctInfo){
                throw new RuntimeException("解析获取绑定银行账户数据失败");
            }
            provideReqDto.setBankAcctNo(bankAcctInfo.getBankAcctNo());
            provideReqDto.setBankAcctType(bankAcctInfo.getBankAcctType());
            provideReqDto.setBankBranchCode(bankAcctInfo.getBankBranchCode());
            provideReqDto.setBankCode(bankAcctInfo.getBankCode());
            provideReqDto.setBankMemo(bankAcctInfo.getBankMemo());
            provideReqDto.setPassword(vBalanceAcctInfo.getPassword());
            return provideReqDto;
        } catch (Exception e) {
            log.error("提现交易，提现创建接口，组装请求参数失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_PARAMS_ERROR);
        }
    }

    @Override
    public void updateWithdrawalsResult(ResponseDto result, VAcctWithdrawalsLog vAcctWithdrawalsLog) {
        if(result.isSuccess() && null!=result.getBizContent()){
            // 转化
            WithdrawalsProvideRespDto provideRespDto = ConvertUtils.convertData(result.getBizContent(), WithdrawalsProvideRespDto.class);
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    vAcctWithdrawalsLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
                    vAcctWithdrawalsLog.setRefBackId(provideRespDto.getWithdrawalId());
                    vAcctWithdrawalsLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
                    // 更新提现商户账户电子账簿余额，减去本次提现金额
                    VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                            Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                                    .eq(VBalanceAcctInfo::getSubBalanceAcctId, vAcctWithdrawalsLog.getBalanceAcctId()));
                    if(null == vBalanceAcctInfo){
                        throw new RuntimeException("提现商户电子账簿查询失败");
                    }
                    vAcctWithdrawalsLogService.update(vAcctWithdrawalsLog, vBalanceAcctInfo);
                    break;
                case FAIL:
                    // 更新主流水状态
                    vAcctWithdrawalsLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vAcctWithdrawalsLog.setErrMessage(provideRespDto.getReason());
                    // 更新结果
                    vAcctWithdrawalsLogService.updateById(vAcctWithdrawalsLog);
                    break;
                default:
                    // 什么都不做
                    break;
            }
        } else {
            // 更新主流水状态
            vAcctWithdrawalsLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vAcctWithdrawalsLog.setErrCode(result.getSubCode());
            vAcctWithdrawalsLog.setErrMessage(result.getSubMsg());
            // 更新结果
            vAcctWithdrawalsLogService.updateById(vAcctWithdrawalsLog);
        }
    }

    @Override
    public ResponseDto withdrawalQuery(VAcctWithdrawalsLog vAcctWithdrawalsLog) {
        // 组装请求参数
        WithdrawalsQueryProvideReqDto provideReqDto = buildReqParam(vAcctWithdrawalsLog);
        log.info("调用提现查询接口，组装请求参数：{}", JSONObject.toJSON(provideReqDto));
        try {
            ResponseDto responseDto = outAccountSystemApi.withdrawalsQuery(provideReqDto, SecurityConstants.FROM_IN);
            log.info("调用提现查询接口，响应结果：{}", JSONObject.toJSON(responseDto));
            return responseDto;
        } catch (Exception e) {
            log.error("调用提现查询接口，失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
    }

    private WithdrawalsQueryProvideReqDto buildReqParam(VAcctWithdrawalsLog vAcctWithdrawalsLog){
        try {
            WithdrawalsQueryProvideReqDto provideReqDto = new WithdrawalsQueryProvideReqDto();
            provideReqDto.setReqOrderId(vAcctWithdrawalsLog.getWithdrawalsId());
            provideReqDto.setWithdrawalId(vAcctWithdrawalsLog.getRefBackId());
            return provideReqDto;
        } catch (Exception e) {
            log.error("提现查询接口，组装请求参数失败", e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_PARAMS_ERROR);
        }
    }
}
