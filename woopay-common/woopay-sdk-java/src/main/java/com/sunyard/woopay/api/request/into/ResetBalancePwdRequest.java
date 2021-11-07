package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.ResetBalancePwdResponse;
import lombok.Data;

/**
 * @Description 交易授权码重置
 * @Version : 1.0
 */
@Data
public class ResetBalancePwdRequest implements WoopayRequestContent<ResetBalancePwdResponse> {

    /**
     * 用户ID
     */
    private String bizUserId;

    /**
     * 电子账簿ID
     */
    private String balanceAcctId;

    /**
     * 手机验证码
     */
    private String smsCode;

    /**
     * 新密码
     */
    private String newPassword;

    @Override
    public String getTxnCode() {
        return "AI0007";
    }

    @Override
    public String getUrl() {
        return "/balance/resetPassword";
    }

    @Override
    public Class<ResetBalancePwdResponse> getResponseClass() {
        return ResetBalancePwdResponse.class;
    }

    @Override
    public void validateParam() {

    }

}
