package com.sunyard.woopay.service.core.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description: 支付方式
 * @author: jiaB.Jin
 * @create: 2021-11-24 19:38
 **/
@Data
@ApiModel(value = "支付方式")
public class PayMeth {

    @ApiModelProperty(value = "支付方式编号")
    private String payMethId;

    @ApiModelProperty(value = "支付方式名称")
    private String payMethName;

    @ApiModelProperty(value = "子支付方式列表")
    private List<PayMeth> subMethList;
}
