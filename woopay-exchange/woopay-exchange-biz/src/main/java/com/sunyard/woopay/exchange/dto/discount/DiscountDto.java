package com.sunyard.woopay.exchange.dto.discount;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 营销调整
 * @Author : ali.lv
 * @Date : 2021/11/26 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "营销调整")
public class DiscountDto implements ApiReqContentDto {
	/**
	 * 调整流水编号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 8, max = 128)
	@ApiModelProperty(value="调整流水编号")
	private String discountMktId;

	/**
	 * 调整金额
	 */
	@NotNull
	@MaxLength(32)
	@Amount
	@ApiModelProperty(value="调整金额")
	private String discountAmt;

	/**
	 * 调整活动编号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 8, max = 128)
	@ApiModelProperty(value="调整活动编号")
	private String activityId;


	/**
	 * 出账帐薄号
	 */
	@NotNull
	@ApiModelProperty(value="出账帐薄号")
	private String outAcctNo;

	/**
	 * 调整名称
	 */
	@ApiModelProperty(value="调整名称")
	private String discountName;

	/**
	 * 营销类型
	 */
	@ApiModelProperty(value="营销类型")
	private String discountType;


	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
