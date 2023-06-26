package com.sunyard.woopay.service.core.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.service.core.dto.req.AcctRechargeReqContent;
import com.sunyard.woopay.service.core.dto.req.AutoWithdrawReq;
import com.sunyard.woopay.service.core.dto.req.WithdrawReqDto;
import com.sunyard.woopay.service.core.dto.req.SmsReqDto;
import com.sunyard.woopay.service.core.manager.AcctRechargeManager;
import com.sunyard.woopay.service.core.manager.AcctWithdrawManager;
import com.sunyard.woopay.service.core.manager.SmsCodeManager;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @author ：hwx
 * @date ：Created in 2022/9/8 10:29
 * @description：商户管理端接口
 * @modified By：
 * @version:
 */
@RestController
@Slf4j
@RequestMapping("/core/merchant")
public class MerchantController {

    @Autowired
    private AcctWithdrawManager acctWithdrawManager;

    @Autowired
    private AcctRechargeManager acctRechargeManager;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private SmsCodeManager smsSendManager;

    /**
     * 管理控制台提现_商户
     *
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "管理控制台提现_商户", notes = "管理控制台提现_商户")
    @PostMapping(value = "/withdraw")
    @PreAuthorize("@pms.hasPermission('merchant_withdraw')" )
    public NewApiRespDto platWithdrawInner(@RequestBody WithdrawReqDto reqDto) {
        log.info("商户-控制台提现请求参数:{}", JSON.toJSON(reqDto));
        return acctWithdrawManager.withdraw(reqDto);
    }

    /**
     * 管理控制台充值_商户
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "管理控制台充值_商户", notes = "管理控制台充值_商户")
    @PostMapping(value = "/recharge")
    @PreAuthorize("@pms.hasPermission('merchant_recharge')" )
    public NewApiRespDto platAcctRecharge(@RequestBody AcctRechargeReqContent reqDto) {
        log.info("商户-管理控制台充值入参(新):{}", JSON.toJSON(reqDto));
        return (acctRechargeManager.recharge(reqDto));
    }

    /**
     * 获取账户账簿信息
     *
     * @return
     */
    @ApiOperation(value = "获取账户账簿信息", notes = "获取账户账簿信息")
    @GetMapping("/getDetail")
    public NewApiRespDto queryPlatAcct() {
        return acctInfoMainService.getDetailAcct();
    }

    /**
     * 管理控制台充值_商户
     * @param reqDto
     * @return
     */
    @ApiOperation(value = "管理控制台自动提现开关_商户", notes = "管理控制台自动提现开关_商户")
    @PostMapping(value = "/autoWithdraw")
//    @PreAuthorize("@pms.hasPermission('merchant_autoWithdraw')" )
    public NewApiRespDto autoWithdraw(@RequestBody AutoWithdrawReq reqDto) {
        log.info("商户-管理控制台自动提现开关:{}", JSON.toJSON(reqDto));
        return (acctInfoMainService.autoWithdraw(reqDto));
    }

    /**
     * 发送短信验证码
     *
     * @param smsReqDto
     * @return
     */
//	@Inner(value = false)
    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
    @PostMapping("/smsCode/send")
    public NewApiRespDto sendCodeSms(@RequestBody SmsReqDto smsReqDto) {
        log.info("发送短信验证码接口入参:{}", smsReqDto);
        return smsSendManager.phoneSmsCode(smsReqDto);
    }
}
