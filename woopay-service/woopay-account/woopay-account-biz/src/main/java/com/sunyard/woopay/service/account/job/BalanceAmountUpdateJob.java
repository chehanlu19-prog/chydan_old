package com.sunyard.woopay.service.account.job;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceAcctRespDto;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.handler.BalanceHandler;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 电子账簿余额定时刷新
 */
@Slf4j
@Component
public class BalanceAmountUpdateJob {

    @Autowired
    private BalanceHandler balanceHandler;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    /**
     * 每日定时更新电子账簿余额，保证资金同步
     */
    public void executeBalanceAmountUpdateJob(){
        List<VBalanceAcctInfo> vBalanceAcctInfos = vBalanceAcctInfoService.list();
        for (VBalanceAcctInfo vBalanceAcctInfo : vBalanceAcctInfos){
            try {
                ResponseDto responseDto = balanceHandler.queryBalanceData(vBalanceAcctInfo);
                log.info("电子账簿查询响应结果：{}", JSONObject.toJSON(responseDto));
                if (responseDto.isSuccess() && responseDto.getBizContent()!=null) {
                    // 解析数据
                    BalanceAcctRespDto balanceAcctRespDto = ConvertUtils.convertData(responseDto.getBizContent(), BalanceAcctRespDto.class);
                    vBalanceAcctInfo.setSettledAmount(NumberUtils.centToYuan(balanceAcctRespDto.getSettledAmount()));
                    BigDecimal expensingAmount = NumberUtils.centToYuan(balanceAcctRespDto.getExpensingAmount());
                    BigDecimal pendingAmount = NumberUtils.centToYuan(balanceAcctRespDto.getPendingAmount());
                    // 在途不可用余额（支付平台） = 在途余额（云直通） + 不可用余额（云直通）
                    vBalanceAcctInfo.setExpensingAmount(expensingAmount.add(pendingAmount));
                    vBalanceAcctInfoService.updateById(vBalanceAcctInfo);
                }
            } catch (Exception e){
                log.error("电子账簿数据：{}", JSONObject.toJSON(vBalanceAcctInfo));
                log.error("轮电子账簿余额定时刷新，执行失败", e);
            }
        }
    }
}


