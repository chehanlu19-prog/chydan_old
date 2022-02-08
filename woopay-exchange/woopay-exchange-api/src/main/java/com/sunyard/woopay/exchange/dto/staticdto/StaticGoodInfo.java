package com.sunyard.woopay.exchange.dto.staticdto;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 静态码订单-商品信息
 * @Author: hwx
 * Date: 2022-01-17 00:40:05
 * @Version: 1.0.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StaticGoodInfo {


    /**
     * 品牌名称
     */
    @MaxLength(256)
	@Validated
    @ApiModelProperty(value = "品牌名称")
    private String mrchntName;

    /**
     * 商品名称
     */
    @NotNull
    @MaxLength(256)
	@Validated
    @ApiModelProperty(value = "商品名称")
    private String goodName;

    /**
     * 商品图片
     */
    @NotNull
	@Validated
    @MatchPatternList(regexp = {"", Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    @ApiModelProperty(value = "商品图片")
    private String goodImage;

    /**
     * 商品描述
     */
    @NotNull
    @MaxLength(255)
	@Validated
    @ApiModelProperty(value = "商品描述")
    private String goodDesc;

    /**
     * 商品价格
     */
    @NotNull
    @Amount
	@Validated
    @ApiModelProperty(value = "商品价格")
    private String goodPrice;
}
