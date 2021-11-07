package com.sunyard.woopay.service.account.handler.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ConfirmFlagEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.detail.info.ProductInfo;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsConfirmProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsConfirmQueryProvideReqDto;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.entity.VGuaranteeConfirmLog;
import com.sunyard.woopay.service.account.enums.AcctAuthError;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.GuaranteeConfirmHandler;
import com.sunyard.woopay.service.account.service.VAcctConsumeLogService;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import com.sunyard.woopay.service.account.service.VGuaranteeConfirmLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/17 0017 16:22
 * @Description: TODO
 */
@Slf4j
@Service
public class GuaranteeConfirmHandlerImpl implements GuaranteeConfirmHandler {

    @Autowired
    private OutAccountSystemApi outAccountSystemApi;

    @Autowired
    private VGuaranteeConfirmLogService vGuaranteeConfirmLogService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Override
    public ResponseDto sendConfirmRequest(VGuaranteeConfirmLog vGuaranteeConfirmLog, VAcctConsumeLog vAcctConsumeLog) {
        // 组装请求参数
        CombinedDepositsConfirmProvideReqDto provideReqDto = packCombinedParam(vGuaranteeConfirmLog, vAcctConsumeLog);
        log.info("担保交易确认，请求参数：{}", JSONObject.toJSON(provideReqDto));
        // 发送消息
        ResponseDto result = null;
        try {
            result = outAccountSystemApi.combinedGuaranteeConfirm(provideReqDto);
            log.info("担保交易确认请求，响应结果：{}", JSONObject.toJSON(result));
        } catch (Exception e){
            log.error("发送担保交易确认，请求出现异常:{}", provideReqDto, e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
        return result;
    }

    /**
     * 组装担保确认请求参数
     * @param vGuaranteeConfirmLog
     * @param vAcctConsumeLog
     * @return
     */
    public CombinedDepositsConfirmProvideReqDto packCombinedParam(VGuaranteeConfirmLog vGuaranteeConfirmLog, VAcctConsumeLog vAcctConsumeLog){
        CombinedDepositsConfirmProvideReqDto provideReqDto = new CombinedDepositsConfirmProvideReqDto();
        // 确认金额
        provideReqDto.setAmount(vGuaranteeConfirmLog.getAmount());
        provideReqDto.setConfirmId(vGuaranteeConfirmLog.getConfirmId());
        provideReqDto.setGuaranteeDepositId(vAcctConsumeLog.getRefBackId());

        String extraJsonStr = JSONObject.toJSONString(vAcctConsumeLog.getExtra());
        String extraStr = extraJsonStr.replace("\\", "").substring(1, extraJsonStr.replace("\\", "").length() - 1);
        JSONArray extraDetailsArray = JSONObject.parseObject(extraStr).getJSONArray("productInfos");
        Extra extra = new Extra();
        List<ProductInfo> productInfos = new ArrayList<>();
        if(null != extraDetailsArray){
            productInfos  = JSON.parseArray(extraDetailsArray.toJSONString(), ProductInfo.class);
        }
        extra.setProductInfos(productInfos);
        provideReqDto.setExtra(extra);

        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(Wrappers.<VBalanceAcctInfo>lambdaQuery()
                .eq(VBalanceAcctInfo::getSubBalanceAcctId, vAcctConsumeLog.getRecvBalanceAcctId()));
        if(null == vBalanceAcctInfo){
            throw new AuthValidateException(AcctAuthError.BIZSYS_BALANCE_NOT_CONFIGURED);
        }
        provideReqDto.setPassword(vBalanceAcctInfo.getPassword());

        return provideReqDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dealConfirmSuccess(VAcctConsumeLog vAcctConsumeLog, VGuaranteeConfirmLog vGuaranteeConfirmLog) {
        LocalDateTime currentTime = LocalDateTime.now();
        vGuaranteeConfirmLog.setStatus(AcctStatusEnum.SUCCESS.getCode());
        vGuaranteeConfirmLog.setUpdatedTime(currentTime);
        vGuaranteeConfirmLogService.updateById(vGuaranteeConfirmLog);
        // 更新账户充值明细流水
        vAcctConsumeLog.setConfirmFlag(ConfirmFlagEnum.YES.getCode());
        vAcctConsumeLog.setUpdatedTime(currentTime);
        vAcctConsumeLogService.updateById(vAcctConsumeLog);
    }

    @Override
    public ResponseDto queryConfirmResult(VGuaranteeConfirmLog vGuaranteeConfirmLog) {
        // 组装请求参数
        CombinedDepositsConfirmQueryProvideReqDto provideReqDto = new CombinedDepositsConfirmQueryProvideReqDto();
        provideReqDto.setConfirmId(vGuaranteeConfirmLog.getConfirmId());
        provideReqDto.setGuaranteeDepositId(vGuaranteeConfirmLog.getRefBackId());
        log.info("担保交易确认结果查询，请求参数：{}", JSONObject.toJSON(provideReqDto));
        // 发送消息
        ResponseDto result = null;
        try {
            result = outAccountSystemApi.combinedGuaranteeConfirmQuery(provideReqDto);
            log.info("担保交易确认结果查询，响应结果：{}", JSONObject.toJSON(result));
        } catch (Exception e){
            log.error("发送担保交易确认结果查询，请求出现异常:{}", provideReqDto, e);
            throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
        }
        return result;
    }
}
