package com.sunyard.woopay.service.account.dto.provide.open.cusApplications;

import com.sunyard.woopay.service.account.dto.detail.info.IdCardInfo;
import com.sunyard.woopay.service.account.dto.detail.info.SettleAcctInfo;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 个人用户进件请求
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class CusApplyProvideReqDto extends BaseReqDto {

    /**
     * 平台进件订单号
     */
    private String applyId;

    /**
     * 手机号码
     */
    private String mobileNumber;

    /**
     * 证件信息
     */
    private IdCardInfo idCardInfo;

    /**
     * 绑定账户信息
     */
    private SettleAcctInfo settleAcctInfo;

    /**
     * 短信验证码
     */
    private String smsCode;

    /**
     * 交易授权码
     */
    private String password;

    /**
     * 自定义参数
     */
    private Map metadata;

}
