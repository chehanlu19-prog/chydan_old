package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.Amount;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeValues;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * @author zyf
 * @program: woopay
 * @description: 支付订单预创建-订单信息
 * @date 2021-11-22 11:09:01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "订单信息")
public class PrecreatePayOrderReqOrderInfoDto {

    /**
     * 订单标题
     */
    @NotNull
    @MaxLength(255)
    @ApiModelProperty(value = "订单标题")
    private String subject;

    /**
     * 商户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "商户编号")
    private String merchantId;

    /**
     * 收款账簿号
     */
    @MaxLength(64)
    @ApiModelProperty(value = "收款账簿号")
    private String inAcctNo;

    /**
     * 订单总金额
     */
    @NonNull
    @MaxLength(32)
    @Amount
    @ApiModelProperty(value = "订单总金额")
    private String sumAmt;

    /**
     * 禁用分期标识
     */
    @NotNull
    @RangeValues({"0", "1"})
    @ApiModelProperty(value = "禁用分期标识")
    private String disableStg;


}
