package com.sunyard.woopay.service.account.service.impl.trade;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsQueryIssueRespDto;
import com.sunyard.woopay.service.account.entity.VAcctWithdrawalsLog;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.service.VAcctWithdrawalsLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 账户余额提现查询
 */
@Slf4j
@Service("withdrawalQueryService")
public class WithdrawalQueryServiceImpl extends AbstractCommonReqService<WithdrawalsQueryIssueReqDto>{

    @Autowired
    private VAcctWithdrawalsLogService vAcctWithdrawalsLogService;

    @Override
    public void bizValidate(WithdrawalsQueryIssueReqDto reqDto, Map<String, Object> context) {}


    @Override
    public ResponseDto doBiz(WithdrawalsQueryIssueReqDto reqDto, Map<String, Object> context) {

        VAcctWithdrawalsLog vAcctWithdrawalsLog = vAcctWithdrawalsLogService.getOne(Wrappers.<VAcctWithdrawalsLog>lambdaQuery()
                .eq(VAcctWithdrawalsLog::getReqWithdrawalsId, reqDto.getReqWithdrawalsId())
                .or().eq(VAcctWithdrawalsLog::getWithdrawalsId, reqDto.getWithdrawalsId()));
        if(null == vAcctWithdrawalsLog){
            throw new AccountException(AcctBusinessError.WITHDRAWALS_LOG_NO_EXIST);
        }

        WithdrawalsQueryIssueRespDto issueRespDto = new WithdrawalsQueryIssueRespDto();
        issueRespDto.setReqWithdrawalsId(vAcctWithdrawalsLog.getReqWithdrawalsId());
        issueRespDto.setWithdrawalsId(vAcctWithdrawalsLog.getWithdrawalsId());
        issueRespDto.setAmount(vAcctWithdrawalsLog.getAmount());
        issueRespDto.setStatus(vAcctWithdrawalsLog.getStatus());

        return ResponseDto.successResp(issueRespDto);
    }
}
