package com.sunyard.woopay.service.account.dto.issue.trade;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 退款查询请求
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Data
@ApiModel(value = "退款查询应答")
public class RefundQueryIssueRespDto {

    /**
     * 业务系统
     */
    @ApiModelProperty(value = "业务系统编号")
    private String bizSysId;

    /**
     * 业务系统用户
     */
    @ApiModelProperty(value = "业务系统用户")
    private String bizUsrId;

    /**
     * 请求退款订单号
     */
    @ApiModelProperty(value = "请求退款订单号")
    private String reqRefundId;

    /**
     * 平台退款流水号
     */
    @ApiModelProperty(value = "平台退款流水号")
    private String refundId;

    /**
     * 平台交易流水号（商户）
     */
    @ApiModelProperty(value = "平台交易流水号（商户）")
    private String srcTransId;

    /**
     * 退款金额
     */
    @ApiModelProperty(value = "退款金额")
    private BigDecimal amount;

    /**
     * 交易状态
     */
    private String status;

}
