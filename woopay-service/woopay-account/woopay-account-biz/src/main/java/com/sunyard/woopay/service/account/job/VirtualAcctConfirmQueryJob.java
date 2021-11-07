package com.sunyard.woopay.service.account.job;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsConfirmQueryProvideRespDto;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VGuaranteeConfirmLog;
import com.sunyard.woopay.service.account.handler.GuaranteeConfirmHandler;
import com.sunyard.woopay.service.account.service.VAcctConsumeLogService;
import com.sunyard.woopay.service.account.service.VGuaranteeConfirmLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 担保确认结果查询
 */
@Slf4j
@Component
public class VirtualAcctConfirmQueryJob {

    @Autowired
    private GuaranteeConfirmHandler guaranteeConfirmHandler;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VGuaranteeConfirmLogService vGuaranteeConfirmLogService;

    /**
     * 轮询担保确认结果
     */
    public void executeVirtualAcctConfirmQueryJob(){

        List<VGuaranteeConfirmLog> vGuaranteeConfirmLogs = vGuaranteeConfirmLogService.list(
                Wrappers.lambdaQuery(VGuaranteeConfirmLog.class)
                        .eq(VGuaranteeConfirmLog::getStatus, "E")
                        .or().eq(VGuaranteeConfirmLog::getStatus, "I"));

        log.info("担保确认结果查询，等待处理数据 size：{}", vGuaranteeConfirmLogs.size());
        for (VGuaranteeConfirmLog vGuaranteeConfirmLog : vGuaranteeConfirmLogs){
            try {
                ResponseDto responseDto = guaranteeConfirmHandler.queryConfirmResult(vGuaranteeConfirmLog);
                if (responseDto.isSuccess() && responseDto.getBizContent()!=null) {
                    CombinedDepositsConfirmQueryProvideRespDto provideRespDto = ConvertUtils
                            .convertData(responseDto.getBizContent(), CombinedDepositsConfirmQueryProvideRespDto.class);
                    log.info("解析分账查询返回数据：{}", JSONObject.toJSON(provideRespDto));

                    // 处理分账结果数据
                    if(StringUtils.equals(provideRespDto.getStatus(), AcctStatusEnum.SUCCESS.getCode())){
                        VAcctConsumeLog vAcctConsumeLog = vAcctConsumeLogService.getOne(
                                Wrappers.<VAcctConsumeLog>lambdaQuery()
                                        .eq(VAcctConsumeLog::getBizSysId, vGuaranteeConfirmLog.getBizSysId())
                                        .eq(VAcctConsumeLog::getBizUsrId, vGuaranteeConfirmLog.getBizUsrId())
                                        .eq(VAcctConsumeLog::getSrcTransId, vGuaranteeConfirmLog.getConfirmOrderId()));
                        vGuaranteeConfirmLog.setRefBackData(JSONObject.toJSONString(provideRespDto));
                        guaranteeConfirmHandler.dealConfirmSuccess(vAcctConsumeLog, vGuaranteeConfirmLog);

                    } else if(StringUtils.equals(provideRespDto.getStatus(), AcctStatusEnum.FAIL.getCode())){
                        vGuaranteeConfirmLog.setStatus(AcctStatusEnum.FAIL.getCode());
                        vGuaranteeConfirmLog.setErrCode(responseDto.getSubCode());
                        vGuaranteeConfirmLog.setErrMessage(responseDto.getSubMsg());
                        vGuaranteeConfirmLogService.updateById(vGuaranteeConfirmLog);
                    }
                } else if(responseDto.isFail()){
                    // 明确失败
                    vGuaranteeConfirmLog.setStatus(AcctStatusEnum.FAIL.getCode());
                    vGuaranteeConfirmLog.setErrCode(responseDto.getSubCode());
                    vGuaranteeConfirmLog.setErrMessage(responseDto.getSubMsg());
                    vGuaranteeConfirmLogService.updateById(vGuaranteeConfirmLog);
                }
            } catch (Exception e){
                log.error("担保确认结果查询，处理失败", e);
            }
        }
    }
}
