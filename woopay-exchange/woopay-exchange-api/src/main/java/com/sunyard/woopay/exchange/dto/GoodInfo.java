package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.Amount;
import com.sunyard.woopay.common.core.annotation.MatchPatternList;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 商品信息
 * @Author : zyf
 * @Date : 2021/12/06 14:13
 * @Version : 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商品")
public class GoodInfo {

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
