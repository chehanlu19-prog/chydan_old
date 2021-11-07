package com.sunyard.woopay.service.account.controller.trade;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.issue.trade.PaymentQueryIssueReqDto;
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
 * @Description: 记账查询
 */
@Slf4j
@RestController
@AllArgsConstructor
@Api(value = "query", tags = "记账查询管理")
public class PayResultQueryController {

    @Autowired
    @Qualifier(value="payResultQueryService")
    private AbstractCommonReqService payResultQueryService;

    /**
     * 支付记账查询
     * @param issueReqDto
     * @return
     */
    @ApiOperation(value = "支付记账查询", notes = "支付记账查询")
    @Inner(false)
    @PostMapping("/payment/query")
    public ResponseDto query(@RequestBody PaymentQueryIssueReqDto issueReqDto){
        log.info("支付记账查询，请求数据：{}", JSONObject.toJSON(issueReqDto));
        return payResultQueryService.service(issueReqDto);
    }

}
