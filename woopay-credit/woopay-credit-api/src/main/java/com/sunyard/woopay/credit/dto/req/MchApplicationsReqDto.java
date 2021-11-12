package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ValidatorUtil;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *商户进件申请
 * @author li.xiang
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "商户进件申请")
public class MchApplicationsReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="商户号")
	private String merchantNo;

	@ApiModelProperty(value="客户名称")
	private String merchantName;

	@Override
	public void validateParam() {
		IntoException.isEmpty("商户号",merchantNo);
		IntoException.isEmpty("客户名称",merchantName);
	}
}
