package com.sunyard.woopay.service.account.dto.detail;

import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/17 0017 11:24
 * @Description: TODO
 */
@Getter
@Setter
@ApiModel(value = "分账响应DTO")
public class TransferResults {

    @ApiModelProperty(value = "收款电子账簿ID")
    private String recvBalanceAcctId;

    @ApiModelProperty(value = "分账金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "失败原因")
    private String reason;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "自定义参数")
    private Object metadata;

    @ApiModelProperty(value = "扩展参数")
    private Extra extra;
}
