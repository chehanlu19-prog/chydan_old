package com.sunyard.woopay.service.core.service;


import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;

/**
 * @description: 用户授信Service
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:33
 **/
public interface UserQuotaService {
	/**
	 * 用户授信
	 * @param apiReqDto
	 * @return
	 */
	ApiRespDto<UserQuotaResultDto> userApply(ApiReqDto<UserQuotaDto> apiReqDto);
}
