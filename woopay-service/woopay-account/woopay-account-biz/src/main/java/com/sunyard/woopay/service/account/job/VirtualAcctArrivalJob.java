package com.sunyard.woopay.service.account.job;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.ArrivalFlagEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.service.VAcctConsumeLogService;
import com.sunyard.woopay.service.account.service.VAcctRechargeLogService;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 资金到账转账任务
 * TODO 等待云直通提供入账查询接口或入账通知
 */
@Slf4j
@Service
public class VirtualAcctArrivalJob {

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    /**
     * 资金到账定时划转任务（担保下单交易）
     * 担保确认后，超过系统设限时间，
     * 自动将资金从电子账簿不可用余额划转至可用余额中
     */
    public void executeGuaranteeArrivalJob(){

        List<VAcctConsumeLog> vAcctConsumeLogs = vAcctConsumeLogService.findNotArrival(DateUtils.getDate());
        log.info("资金到账定时划转任务（担保下单交易），等待处理数据 size：{}", vAcctConsumeLogs.size());

        for (VAcctConsumeLog vAcctConsumeLog : vAcctConsumeLogs){
            try {
                VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                        Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                                .eq(VBalanceAcctInfo::getSubBalanceAcctId, vAcctConsumeLog.getRecvBalanceAcctId()));
                if(null == vBalanceAcctInfo){
                    throw new RuntimeException("电子账簿["+vAcctConsumeLog.getRecvBalanceAcctId()+"]查询失败");
                }
                handlerGuaranteeArrivalAmt(vAcctConsumeLog, vBalanceAcctInfo);
            } catch (Exception e){
                log.error("资金到账定时划转任务（担保下单交易），处理失败", e);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    private void handlerGuaranteeArrivalAmt(VAcctConsumeLog vAcctConsumeLog, VBalanceAcctInfo vBalanceAcctInfo){
        vAcctConsumeLog.setArrivalFlag(ArrivalFlagEnum.YES.getCode());
        vAcctConsumeLogService.updateById(vAcctConsumeLog);
        // 记账流水资金，由不可用余额转到可用余额中
        vBalanceAcctInfo.setExpensingAmount(vAcctConsumeLog.getActualAmount());
        vBalanceAcctInfoService.updateArrivalAmount(vBalanceAcctInfo);
    }

    /**
     * 资金到账定时划转任务（及时到账交易）
     */
    public void executeDepositsArrivalJob(){
        List<VAcctRechargeLog> vAcctRechargeLogs = vAcctRechargeLogService.findNotArrival(DateUtils.getDate());
        log.info("资金到账定时划转任务（及时到账交易），等待处理数据 size：{}", vAcctRechargeLogs.size());
        for (VAcctRechargeLog vAcctRechargeLog : vAcctRechargeLogs){
            try {
                VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                        Wrappers.lambdaQuery(VBalanceAcctInfo.class)
                                .eq(VBalanceAcctInfo::getSubBalanceAcctId, vAcctRechargeLog.getBalanceAcctId()));
                if(null == vBalanceAcctInfo){
                    throw new RuntimeException("电子账簿["+vAcctRechargeLog.getBalanceAcctId()+"]查询失败");
                }
                handlerArrivalDepositsAmt(vAcctRechargeLog, vBalanceAcctInfo);
            } catch (Exception e){
                log.error("资金到账定时划转任务（及时到账交易），处理失败", e);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    private void handlerArrivalDepositsAmt(VAcctRechargeLog vAcctRechargeLog, VBalanceAcctInfo vBalanceAcctInfo){
        vAcctRechargeLog.setArrivalFlag(ArrivalFlagEnum.YES.getCode());
        vAcctRechargeLogService.updateById(vAcctRechargeLog);
        // 记账流水资金，由不可用余额转到可用余额中
        vBalanceAcctInfo.setExpensingAmount(vAcctRechargeLog.getActualAmount());
        vBalanceAcctInfoService.updateArrivalAmount(vBalanceAcctInfo);
    }


}
