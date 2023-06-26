package com.sunyard.woopay.service.core.dto.req;

import lombok.Data;

@Data
public class AutoWithdrawReq {
    //账户号
    private String acctNo;

    //机构编号
    private String organId;

    //机构类型
    private String organType;

    //是否开启
    private String autoWithdraw;

    //自动提现绑定银行卡id
    private String autoBankCard;

    //短信验证码
    private String smsCode;

}
