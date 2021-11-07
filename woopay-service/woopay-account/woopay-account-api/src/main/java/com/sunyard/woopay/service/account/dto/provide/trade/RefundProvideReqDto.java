package com.sunyard.woopay.service.account.dto.provide.trade;

import com.sunyard.woopay.service.account.dto.provide.BaseReqDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 退款请求
 * Created by Administrator on 2021/3/29 0029.
 */
@Getter
@Setter
public class RefundProvideReqDto extends BaseReqDto {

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
    private String refundId;

    /**
     * 渠道交易流水号
     */
    @ApiModelProperty(value = "渠道交易流水号")
    private String refBackId;

    /**
     * 退款金额
     */
    @ApiModelProperty(value = "退款金额")
    private BigDecimal amount;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;
}
