/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */

package com.sunyard.woopay.data.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资金操作订单流水表
 *
 * @author pigx code generator
 * @date 2021-12-16 17:33:04
 */
@Data
@TableName("order_log_fund")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "资金操作订单流水表")
public class OrderLogFund extends Model<OrderLogFund> {

    private static final long serialVersionUID = 1L;

    /**
     * 订单编号
     */
    @TableId
    @ApiModelProperty(value = "订单编号")
    private String orderId;

    /**
     * 外部订单编号
     */
    @ApiModelProperty(value = "外部订单编号")
    private String outOrderId;

    /**
     * 操作类型:0-充值  1-提现
     */
    @ApiModelProperty(value = "操作类型:0-充值  1-提现")
    private String actionType;

    /**
     * 请求日期:yyyyMMdd
     */
    @ApiModelProperty(value = "请求日期:yyyyMMdd")
    private String requestDate;

    /**
     * 请求时间:HHmmss
     */
    @ApiModelProperty(value = "请求时间:HHmmss")
    private String requestTime;

    /**
     * 所属源类型
     */
    @ApiModelProperty(value = "所属源类型")
    private String blngSrcTp;

    /**
     * 做属源编号
     */
    @ApiModelProperty(value = "做属源编号")
    private String blngSrcId;

    /**
     * 账户编号
     */
    @ApiModelProperty(value = "账户编号")
    private String acctNo;

    /**
     * 账簿号
     */
    @ApiModelProperty(value = "账簿号")
    private String bookNo;

    /**
     * 操作金额
     */
    @ApiModelProperty(value = "操作金额")
    private BigDecimal actionAmt;

    /**
     * 手续费
     */
    @ApiModelProperty(value = "手续费")
    private BigDecimal feeAmt;

    /**
     * 绑定银行账户编号
     */
    @ApiModelProperty(value = "绑定银行账户编号")
    private String bkAcctId;

    /**
     * 银行账户号
     */
    @ApiModelProperty(value = "银行账户号")
    private String bkAcctNo;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String currency;

    /**
     * 订单状态:0-已下单 1-通道处理中 2-通道处理完成 3-账户处理中 4-已完成
     */
    @ApiModelProperty(value = "订单状态:0-已下单 1-通道处理中 2-通道处理完成 3-账户处理中 4-已完成 5-已关闭 6-已失败")
    private String orderStatus;

    /**
     * 订单状态备注
     */
    @ApiModelProperty(value = "订单状态备注")
    private String orderStatusDesc;

    /**
     * 资金状态  0-默认未冻结  1-已冻结  该字段用于提现
     */

    @ApiModelProperty(value = "资金状态")
    private String fundStatus;

    /**
     * 操作来源
     */
    @ApiModelProperty(value = "操作来源")
    private String operatorSource;

    /**
     * 操作者编号
     */
    @ApiModelProperty(value = "操作者编号")
    private String operatorId;

    /**
     * 操作者名称
     */
    @ApiModelProperty(value = "操作者名称")
    private String operatorName;

    /**
     * 对账状态:0-未对账 1-已对账
     */
    @ApiModelProperty(value = "对账状态:0-未对账 1-已对账")
    private String reconStatus;

    /**
     * 对账日期yyyyMMdd
     */
    @ApiModelProperty(value = "对账日期yyyyMMdd")
    private String reconDate;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 最后更新时间
     */
    @ApiModelProperty(value = "最后更新时间")
    private LocalDateTime updatedTime;

    /**
     * 删除标记:0-未删除  1-删除
     */
    @ApiModelProperty(value = "删除标记:0-未删除  1-删除")
    private String deletedFlag;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 提现方式:0-快速到账 1-普通到账
     */
    @ApiModelProperty(value = "备用1")
    private String reserve1;

    /**
     * 备用2
     */
    @ApiModelProperty(value = "备用2")
    private String reserve2;

    /**
     * 备用3
     */
    @ApiModelProperty(value = "备用3")
    private String reserve3;

    /**
     * 备用4
     */
    @ApiModelProperty(value = "备用4")
    private String reserve4;

    @ApiModelProperty(value = "账簿类型")
    private String bookType;

    @ApiModelProperty(value = "记账状态:0-未记账  1-已记账")
    private String acctStatus;

    private String ebankPayUrl;

    private String bankId;

    private String bankAccountType;

	@ApiModelProperty(value = "付款方编号")
	private String payerId;

	@ApiModelProperty(value = "付款方名称")
	private String payerName;

	@ApiModelProperty(value = "收款方编号")
	private String cashierId;

	@ApiModelProperty(value = "收款方名称")
	private String cashierName;

    @ApiModelProperty(value = "完成时间")
    private LocalDateTime compTime;

    @ApiModelProperty(value = "返回码")
    private String respCode;

    @ApiModelProperty(value = "返回描述")
    private String respMsg;

}
