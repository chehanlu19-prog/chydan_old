package com.sunyard.woopay.service.core.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description
 * @Author : zyf
 * @Date : 2021/11/28 09:35
 * @Version : 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "通道订单创建响应业务参数")
public class AcctWithdrawRespDto {

    /**
     * 外部提现订单号
     */
    @ApiModelProperty(value = "外部提现订单号")
    private String outWithdrawId;
    /**
     * 提现订单号
     */
    @ApiModelProperty(value = "提现订单号")
    private String withdrawId;
    /**
     * 提现金额
     */
    @ApiModelProperty(value = "提现金额")
    private BigDecimal amt;
    /**
     * 交易状态
     */
    @ApiModelProperty(value = "交易状态")
    private String status;

    /**
     * 描述
     */
    private String message;

}
