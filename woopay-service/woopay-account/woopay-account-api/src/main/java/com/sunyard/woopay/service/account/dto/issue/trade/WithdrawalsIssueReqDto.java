package com.sunyard.woopay.service.account.dto.issue.trade;

import com.sunyard.woopay.service.account.dto.detail.info.BankAcctInfo;
import com.sunyard.woopay.service.account.dto.issue.BaseReqDto;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 提现交易请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Data
public class WithdrawalsIssueReqDto implements BaseReqDto {

    /**
     * 业务系统请求订单号
     */
    private String reqWithdrawalsId;

    /**
     * 业务系统编号
     */
    private String bizSysId;

    /**
     * 业务系统用户
     */
    private String bizUsrId;

    /**
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 手续费金额
     */
    private BigDecimal feeAmount;

    /**
     * 业务类型（提现、转账）
     */
    private String businessType;

    /**
     * 默认提现到绑定账户（0-是 1-否）
     */
    private String useDafultBank;

    /**
     * 电子账簿ID
     */
    private String balanceId;

    /**
     * 银行账户信息
     */
    private BankAcctInfo bankAcctInfo;

    /**
     * 手机号
     */
    private String mobileNumber;

    /**
     * 自定义参数(JSON)
     */
    private String metadata;

    @Override
    public void validateParam() {

    }
}
