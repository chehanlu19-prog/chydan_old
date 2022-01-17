package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.Amount;
import com.sunyard.woopay.common.core.annotation.MatchPatternList;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 静态码订单-商品信息
 * @Author: hwx
 * Date: 2022-01-17 00:40:05
 * @Version: 1.0.0
 */
public class StaticGoodInfo {


    /**
     * 品牌名称
     */
    @MaxLength(256)
    @ApiModelProperty(value = "品牌名称")
    private String mrchntName;

    /**
     * 商品名称
     */
    @NotNull
    @MaxLength(256)
    @ApiModelProperty(value = "商品名称")
    private String goodName;

    /**
     * 商品图片
     */
    @NotNull
    @MatchPatternList(regexp = {"", Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    @ApiModelProperty(value = "商品图片")
    private String goodImage;

    /**
     * 商品描述
     */
    @NotNull
    @MaxLength(255)
    @ApiModelProperty(value = "商品描述")
    private String goodDesc;

    /**
     * 商品价格
     */
    @NotNull
    @Amount
    @ApiModelProperty(value = "商品价格")
    private String goodPrice;
}
