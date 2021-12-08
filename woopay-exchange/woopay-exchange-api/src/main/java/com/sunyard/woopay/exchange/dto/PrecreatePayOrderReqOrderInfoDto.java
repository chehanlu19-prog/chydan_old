package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-订单信息
 * @date 2021-11-22 11:09:01
 */
@Data
@ApiModel(value = "订单信息")
public class PrecreatePayOrderReqOrderInfoDto {

    /**
     * 订单标题
     */
    @ApiModelProperty(value = "订单标题")
    private String subject;

    /**
     * 商户编号
     */
    @ApiModelProperty(value = "商户编号")
    private String merchantId;

    /**
     * 收款账簿号
     */
    @ApiModelProperty(value = "收款账簿号")
    private String inAcctNo;

    /**
     * 订单总金额
     */
    @ApiModelProperty(value = "订单总金额")
    private String sumAmt;

    /**
     * 禁用分期标识
     */
    @ApiModelProperty(value = "禁用分期标识")
    private String disableStg;


}
