package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 提现请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class WithdrawalsProvideReqDto extends BaseReqDto {

    /**
     * 请求订单号
     */
    private String reqOrderId;

    /**
     * 电子账簿ID
     */
    private String balanceId;

    /**
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 提现手续费金额
     */
    private BigDecimal feeAmount;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 提现目标银行账号
     */
    private String bankAcctNo;

    /**
     * 目标银行账号类型（1-对私银行卡， 2-对公银行账户）
     */
    private String bankAcctType;

    /**
     * 开户银行联行号
     */
    private String bankBranchCode;

    /**
     * 开户银行编码
     */
    private String bankCode;

    /**
     * 开户名称
     */
    private String name;

    /**
     * 银行附言
     */
    private String bankMemo;

    /**
     * 手机号
     */
    private String mobileNumber;

    /**
     * 交易授权码
     */
    private String password;

    /**
     * 扩展字段
     */
    private Extra extra;

    /**
     * 自定义参数(JSON)
     */
    private String metadata;

    /**
     * 备注
     */
    private String remark;

}
