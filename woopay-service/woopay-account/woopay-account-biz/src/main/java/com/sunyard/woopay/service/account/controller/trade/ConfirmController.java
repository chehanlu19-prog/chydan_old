package com.sunyard.woopay.service.account.controller.trade;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeConfirmIssueReqDto;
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
 * @Description: 担保确认
 */
@Slf4j
@RestController
@AllArgsConstructor
@Api(value = "account", tags = "担保确认")
public class ConfirmController {

    @Autowired
    @Qualifier(value="confirmGuaranteeService")
    private AbstractCommonReqService confirmGuaranteeService;

    /**
     * 担保确认
     * @param issueReqDto
     * @return
     */
    @ApiOperation(value = "担保确认", notes = "担保确认")
    @Inner(false)
    @PostMapping("/guarantee/confirm")
    public ResponseDto confirm(@RequestBody GuaranteeConfirmIssueReqDto issueReqDto){
        log.info("担保确认，请求数据：{}", JSONObject.toJSON(issueReqDto));
        return confirmGuaranteeService.service(issueReqDto);
    }

}
