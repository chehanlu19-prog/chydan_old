package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description: 营销调整信息
 * @author: hwx
 * @create: 2022/2/16-02-16 10:01:05
 * @version: 1.0.0
 */
@Data
public class MkadjustDto {

	/**
	 * 调整流水编号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 8, max = 128)
	@ApiModelProperty(value="调整流水编号")
	private String adjustMktId;


	/**
	 * 调整状态
	 */
	@ApiModelProperty(value="调整状态")
	private String status;
}
