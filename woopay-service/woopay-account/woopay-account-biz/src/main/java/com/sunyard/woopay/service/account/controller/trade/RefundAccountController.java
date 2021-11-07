package com.sunyard.woopay.service.account.controller.trade;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundQueryIssueReqDto;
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
 * @DateTime: 2021/4/7 0007 14:31
 * @Description: 退款交易
 */
@Slf4j
@RestController
@AllArgsConstructor
@Api(value = "refund", tags = "交易退款管理")
public class RefundAccountController {

    @Autowired
    @Qualifier(value="refundAccountService")
    private AbstractCommonReqService refundAccountService;

    @Autowired
    @Qualifier(value="refundResultQueryService")
    private AbstractCommonReqService refundResultQueryService;

    /**
     * 退款下账交易
     * @param issueReqDto
     * @return
     */
    @ApiOperation(value = "退款下账交易", notes = "退款下账交易")
    @Inner(false)
    @PostMapping("/refund/create")
    public ResponseDto create(@RequestBody RefundIssueReqDto issueReqDto){
        log.info("退款下账交易，请求数据：{}", JSONObject.toJSON(issueReqDto));
        return refundAccountService.service(issueReqDto);
    }

    /**
     * 退款下账查询
     * @param issueReqDto
     * @return
     */
    @ApiOperation(value = "退款下账查询", notes = "退款下账查询")
    @Inner(false)
    @PostMapping("/refund/query")
    public ResponseDto query(@RequestBody RefundQueryIssueReqDto issueReqDto){
        log.info("退款下账查询，请求数据：{}", JSONObject.toJSON(issueReqDto));
        return refundResultQueryService.service(issueReqDto);
    }

}
