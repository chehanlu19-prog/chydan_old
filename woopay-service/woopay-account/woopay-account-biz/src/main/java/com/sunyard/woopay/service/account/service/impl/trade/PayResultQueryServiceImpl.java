package com.sunyard.woopay.service.account.service.impl.trade;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.service.account.dto.issue.trade.PaymentQueryIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.PaymentQueryIssueRespDto;
import com.sunyard.woopay.service.account.entity.VAcctLog;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.service.VAcctLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 记账结果查询
 */
@Slf4j
@Service("payResultQueryService")
public class PayResultQueryServiceImpl extends AbstractCommonReqService<PaymentQueryIssueReqDto>{

    @Autowired
    private VAcctLogService vAcctLogService;

    @Override
    public void bizValidate(PaymentQueryIssueReqDto reqDto, Map<String, Object> context) {}

    @Override
    public ResponseDto doBiz(PaymentQueryIssueReqDto reqDto, Map<String, Object> context) {

        VAcctLog vAcctLog = vAcctLogService.getOne(Wrappers.<VAcctLog>lambdaQuery()
                .eq(VAcctLog::getBizSysId, reqDto.getBizSysId())
                .eq(VAcctLog::getSrcTransId, reqDto.getSrcTransId()));

        if(null == vAcctLog){
            throw new AccountException(AcctBusinessError.ACCT_LOG_NO_EXIST);
        }

        PaymentQueryIssueRespDto issueRespDto = BeanUtils.copyProperties(vAcctLog, PaymentQueryIssueRespDto.class);

        // 详情是否需要，待定

        return ResponseDto.successResp(issueRespDto);

    }
}
