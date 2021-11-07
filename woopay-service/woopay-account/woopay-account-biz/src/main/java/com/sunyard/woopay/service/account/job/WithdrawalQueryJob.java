package com.sunyard.woopay.service.account.job;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.VAcctWithdrawalsLog;
import com.sunyard.woopay.service.account.handler.WithdrawalHandler;
import com.sunyard.woopay.service.account.service.VAcctWithdrawalsLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 轮询提现流水结果
 */
@Slf4j
@Component
public class WithdrawalQueryJob {

    @Autowired
    private WithdrawalHandler withdrawalHandler;

    @Autowired
    private VAcctWithdrawalsLogService vAcctWithdrawalsLogService;

    /**
     * 查询提现结果
     */
    public void executeWithdrawalQueryJob(){
        // 统计待查询结果提现流水总数
        int count = vAcctWithdrawalsLogService.countWithdrawalsLog();
        log.info("等待查询处理数据 size：{}", count);
        for(int i=0; i<count; i+=500){
            List<VAcctWithdrawalsLog> vAcctWithdrawalsLogs = vAcctWithdrawalsLogService.pageQueryWithdrawalsLog(500, i);
            for (VAcctWithdrawalsLog vAcctWithdrawalsLog : vAcctWithdrawalsLogs){
                try {
                    // 组装查询请求参数，调用记账通道服务接口
                    ResponseDto responseDto = withdrawalHandler.withdrawalQuery(vAcctWithdrawalsLog);
                    // 更新处理查询结果
                    withdrawalHandler.updateWithdrawalsResult(responseDto, vAcctWithdrawalsLog);

                } catch (Exception e){
                    log.error("提现结果查询任务，处理失败", e);
                }
            }
        }
    }
}
