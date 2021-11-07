package com.sunyard.woopay.service.account.dto.issue.trade;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 担保确认响应
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Data
@ApiModel(value = "担保确认响应DTO")
public class GuaranteeConfirmIssueRespDto {

    /**
     * 请求订单号
     */
    @ApiModelProperty(value = "请求订单号")
    private String reqConfirmId;

    /**
     * 确认订单号（商户支付单号）
     */
    @ApiModelProperty(value = "确认订单号（商户支付单号）")
    private String confirmOrderId;

    /**
     * 平台担保确认流水号
     */
    @ApiModelProperty(value = "确认订单号（由账户服务生成）")
    private String confirmId;

    /**
     * 业务系统编号
     */
    @ApiModelProperty(value = "业务系统编号")
    private String bizSysId;

    /**
     * 业务系统用户
     */
    @ApiModelProperty(value = "业务系统用户（商户号）")
    private String bizUsrId;

    /**
     * 确认金额
     */
    @ApiModelProperty(value = "确认金额")
    private BigDecimal amount;

    /**
     * 确认状态
     */
    @ApiModelProperty(value = "确认状态：I-未确认 S-确认成功 F-确认失败 E-确认中")
    private String status;

}
