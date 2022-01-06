package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
@ApiModel(value = "文件上传请求参数")
public class UploadFilesReqDto implements ApiReqContentDto {
	@ApiModelProperty(value="文件名称")
	private String fileName;

	@ApiModelProperty(value="用户Id")
	private String createdUserId;

	@ApiModelProperty(value="文件字节流转Base64字符串")
	private String fileString;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(fileName)){
			throw IntoException.FILE_NAME_NO_DATA;
		}
		if(StringUtils.isEmpty(createdUserId)){
			throw IntoException.CREATED_USER_ID_NO_DATA;
		}
		if(StringUtils.isEmpty(fileString)){
			throw IntoException.FILE_STRING_NO_DATA;
		}

	}
}
