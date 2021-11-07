package com.sunyard.woopay.service.account.controller.trade;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeReceiptIssueReqDto;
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
 * @Description: 担保下单交易
 */
@Slf4j
@RestController
@AllArgsConstructor
@Api(value = "account", tags = "担保下单交易")
public class PayGuaranteeController {


    @Autowired
    @Qualifier(value="payGuaranteeCombinedService")
    private AbstractCommonReqService payGuaranteeCombinedService;

    /**
     * 担保下单交易（合单）
     * @param issueReqDto
     * @return
     */
    @ApiOperation(value = "担保下单交易（合单）", notes = "担保下单交易（合单）")
    @Inner(false)
    @PostMapping("/guarantee/receipt/combinedCreate")
    public ResponseDto combinedCreate(@RequestBody GuaranteeReceiptIssueReqDto issueReqDto){
        log.info("担保下单交易（合单），请求数据：{}", JSONObject.toJSON(issueReqDto));
        return payGuaranteeCombinedService.service(issueReqDto);
    }

}
