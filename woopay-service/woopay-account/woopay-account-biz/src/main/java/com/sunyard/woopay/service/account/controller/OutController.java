package com.sunyard.woopay.service.account.controller;

import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.dto.req.ImageFileCollectReqDto;
import com.sunyard.woopay.service.account.dto.req.WithdrawalSmsReqDto;
import com.sunyard.woopay.service.account.manager.SmsCodeManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ：hwx
 * @date ：Created in 2022/5/20 15:36
 * @description：
 * @modified By：
 * @version: 1.0
 */
@RestController
@AllArgsConstructor
@RequestMapping("/outCommon" )
@Api(value = "outCommon", tags = "提供外部/管理端接口")
public class OutController {

    @Autowired
    private SmsCodeManager smsSendManager;

    /**
     * 发送短信验证码
     * @param withdrawalSmsReqDto
     * @return
     */
    @Inner(value = false)
    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
    @PostMapping("/smsCode/send" )
    public Rresult imageFileCollect(@RequestBody WithdrawalSmsReqDto withdrawalSmsReqDto) {
        return smsSendManager.sendSmsCode(withdrawalSmsReqDto.getPhoneNumber(),withdrawalSmsReqDto.getType(),withdrawalSmsReqDto.getAmount());
    }
}
