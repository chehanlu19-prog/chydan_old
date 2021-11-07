package com.sunyard.woopay.service.account.controller.trade;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.issue.trade.ImmediateReceiptIssueReqDto;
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
 * @Description: 即时到账交易
 */
@Slf4j
@RestController
@AllArgsConstructor
@Api(value = "account", tags = "即时到账交易")
public class PayImmediateController {

    @Autowired
    @Qualifier(value="payImmediateCombinedService")
    private AbstractCommonReqService payImmediateCombinedService;

    /**
     * 即时到账交易（合单）
     * @param issueReqDto
     * @return
     */
    @ApiOperation(value = "即时到账交易（合单）", notes = "即时到账交易（合单）")
    @Inner(false)
    @PostMapping("/immediate/receipt/combinedCreate")
    public ResponseDto combinedCreate(@RequestBody ImmediateReceiptIssueReqDto issueReqDto){
        log.info("即时到账交易（合单），请求数据：{}", JSONObject.toJSON(issueReqDto));
        return payImmediateCombinedService.service(issueReqDto);
    }
}
