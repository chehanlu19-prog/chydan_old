package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.provide.BaseRespDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 提现查询响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Getter
@Setter
public class WithdrawalsQueryProvideRespDto extends BaseRespDto {

    /**
     * 请求订单号
     */
    private String reqOrderId;

    /**
     * 账户渠道订单号
     */
    private String withdrawalId;

    /**
     * 电子账簿ID
     */
    private String balanceAcctId;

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
     * 状态
     */
    private String status;

    /**
     * 银行附言
     */
    private String bankMemo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 扩展字段
     */
    private Extra extra;

    /**
     * 自定义参数(JSON)
     */
    private String metadata;

    /**
     * 失败原因。
     */
    private String reason;

}
