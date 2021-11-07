package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.UpdateBalancePwdResponse;
import lombok.Data;

/**
 * @Description 交易授权码修改
 * @Version : 1.0
 */
@Data
public class UpdateBalancePwdRequest implements WoopayRequestContent<UpdateBalancePwdResponse> {

    /**
     * 用户ID
     */
    private String bizUserId;

    /**
     * 电子账簿ID
     */
    private String balanceAcctId;

    /**
     * 原密码
     */
    private String originalPassword;

    /**
     * 新密码
     */
    private String newPassword;

    @Override
    public String getTxnCode() {
        return "AI0008";
    }

    @Override
    public String getUrl() {
        return "/balance/updatePassword";
    }

    @Override
    public Class<UpdateBalancePwdResponse> getResponseClass() {
        return UpdateBalancePwdResponse.class;
    }

    @Override
    public void validateParam() {

    }

}
