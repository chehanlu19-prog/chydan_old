package com.sunyard.woopay.credit.dto.open;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class ApplicationsQueryReq implements ApiReqContentDto {
	@ApiModelProperty(value="进件申请编号")
	private String applyId;

	@ApiModelProperty(value="请求进件申请编号")
	private String reqApplyId;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(applyId) && StringUtils.isEmpty(reqApplyId)){
			throw IntoException.APPLY_ID_NO_DATA;
		}

	}
}
