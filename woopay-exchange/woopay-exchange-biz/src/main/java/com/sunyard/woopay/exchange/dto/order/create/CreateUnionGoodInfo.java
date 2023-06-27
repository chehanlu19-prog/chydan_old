package com.sunyard.woopay.exchange.dto.order.create;

import com.sunyard.woopay.common.core.annotation.Amount;
import com.sunyard.woopay.common.core.annotation.MatchPatternList;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

 /**
  * @Description 
  *   @Author lvzhen
  *   @Date 2023/06/27 12:16:31
  *  @version 1.0
  */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "商品")
public class CreateUnionGoodInfo {

	/**
	 * 商品名称
	 */
	@NotNull
	@MaxLength(256)
	@ApiModelProperty(value = "商品名称")
	private String goodsName;

	/**
	 * 商品价格
	 */
	@NotNull
	@Amount
	@ApiModelProperty(value = "商品价格")
	private String goodsPrice;

	/**
	 * 商品数量
	 */
	@Validated
	@MaxLength(64)
	@ApiModelProperty(value = "商品数量")
	private String quantity;


	/**
	 * 商品图片
	 */
	@MatchPatternList(regexp = {"", Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
	@ApiModelProperty(value = "商品图片")
	private String goodsImage;

	/**
	 * 品牌名称
	 */
	@MaxLength(256)
	@ApiModelProperty(value = "品牌名称")
	private String brandName;

	private String goodsCategory;

	@NotNull
	private String goodsId;

	private String goodsDesc;
}
