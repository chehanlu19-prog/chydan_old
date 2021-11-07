package com.sunyard.woopay.service.account.controller.trade;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsQueryIssueReqDto;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/23 0023 16:54
 * @Description: 提现
 */
@Slf4j
@RestController
@AllArgsConstructor
@Api(value = "withdrawals", tags = "提现管理")
public class WithdrawalsController {

    @Autowired
    @Qualifier(value="withdrawalService")
    private AbstractCommonReqService withdrawalService;

    @Autowired
    @Qualifier(value="withdrawalQueryService")
    private AbstractCommonReqService withdrawalQueryService;

    /**
     * 提现创建
     * @param issueReqDto
     * @return
     */
    @ApiOperation(value = "提现创建", notes = "提现创建")
    @Inner(false)
    @PostMapping("/withdrawals/create")
    public ResponseDto create(@RequestBody WithdrawalsIssueReqDto issueReqDto){
        log.info("提现交易，请求数据：{}", JSONObject.toJSON(issueReqDto));
        return withdrawalService.service(issueReqDto);
    }

    /**
     * 提现查询
     * @param issueReqDto
     * @return
     */
    @ApiOperation(value = "提现查询", notes = "提现查询")
    @Inner(false)
    @PostMapping("/withdrawals/query")
    public ResponseDto query(@RequestBody WithdrawalsQueryIssueReqDto issueReqDto){
        log.info("提现交易结果查询，请求数据：{}", JSONObject.toJSON(issueReqDto));
        return withdrawalQueryService.service(issueReqDto);
    }
}
