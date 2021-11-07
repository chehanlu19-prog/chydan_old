package com.sunyard.woopay.service.account.service.impl.trade;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundQueryIssueRespDto;
import com.sunyard.woopay.service.account.entity.VAcctRefundLog;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.service.VAcctRefundLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 退款下账结果查询
 */
@Slf4j
@Service("refundResultQueryService")
public class RefundResultQueryServiceImpl extends AbstractCommonReqService<RefundQueryIssueReqDto>{

    @Autowired
    private VAcctRefundLogService vAcctRefundLogService;


    @Override
    public void bizValidate(RefundQueryIssueReqDto reqDto, Map<String, Object> context) {}

    @Override
    public ResponseDto doBiz(RefundQueryIssueReqDto reqDto, Map<String, Object> context) {

        VAcctRefundLog vAcctRefundLog = vAcctRefundLogService.getOne(
                Wrappers.<VAcctRefundLog>lambdaQuery()
                        .eq(VAcctRefundLog::getBizSysId, reqDto.getBizSysId())
                        .eq(VAcctRefundLog::getReqRefundId, reqDto.getReqRefundId())
                        .eq(VAcctRefundLog::getSrcTransId, reqDto.getSrcTransId()));
        if(null == vAcctRefundLog){
            throw new AccountException(AcctBusinessError.ACCT_REFUND_LOG_NO_EXIST);
        }
        RefundQueryIssueRespDto issueRespDto = new RefundQueryIssueRespDto();
        issueRespDto.setAmount(vAcctRefundLog.getAmount());
        issueRespDto.setBizSysId(vAcctRefundLog.getBizSysId());
        issueRespDto.setBizUsrId(vAcctRefundLog.getBizUsrId());
        issueRespDto.setRefundId(vAcctRefundLog.getRefundId());
        issueRespDto.setReqRefundId(vAcctRefundLog.getReqRefundId());
        issueRespDto.setStatus(vAcctRefundLog.getStatus());
        issueRespDto.setSrcTransId(vAcctRefundLog.getSrcTransId());
        return ResponseDto.successResp(issueRespDto);
    }
}
