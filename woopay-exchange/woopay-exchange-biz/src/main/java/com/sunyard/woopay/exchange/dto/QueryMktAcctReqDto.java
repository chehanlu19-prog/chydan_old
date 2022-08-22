package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 营销账簿信息查询
 * @Author : zyf
 * @Date : 2022/01/06 15:13
 * @Version : 1.0
 */
@Data
@ApiModel(value = "营销账簿信息查询请求业务参数")
public class QueryMktAcctReqDto implements ApiReqContentDto {

	/**
	 * 机构编号
	 */
	@NotNull
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(max = 32)
	@ApiModelProperty(value="机构编号")
	private String organId;

	public void validateParam() {
		ParamValidateUtils.validate(this);
	}



}
