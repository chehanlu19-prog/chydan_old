package com.sunyard.woopay.credit.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zhf
 * @program: woopay
 * @description: 用户信息同步
 * @date 2021-03-18 15:32:26
 * @Version 1.0
 */
@Data
@ApiModel(value = "用户信息")
public class UserInfoSyncListReqDto implements ApiReqContentDto {
	@ApiModelProperty(value="用户信息")
	private List<UserInfoSyncReqDto> userInfoList;

	@Override
	public void validateParam() {
		Integer i = 0;
		for (UserInfoSyncReqDto userInfoSyncReqDto:  userInfoList) {
			userInfoSyncReqDto.validateParamList(i++);
		}
	}
}
