package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.ResetPwdSmsCodeResponse;
import lombok.Data;

/**
 * @Description 交易授权码重置-获取短信验证码
 * @Version : 1.0
 */
@Data
public class ResetPwdSmsCodeRequest implements WoopayRequestContent<ResetPwdSmsCodeResponse> {

    /**
     * 用户ID
     */
    private String bizUserId;

    /**
     * 电子账簿ID
     */
    private String balanceAcctId;

    @Override
    public String getTxnCode() {
        return "AI0006";
    }

    @Override
    public String getUrl() {
        return "/balance/resetPwd/smsCode";
    }

    @Override
    public Class<ResetPwdSmsCodeResponse> getResponseClass() {
        return ResetPwdSmsCodeResponse.class;
    }

    @Override
    public void validateParam() {

    }

}
