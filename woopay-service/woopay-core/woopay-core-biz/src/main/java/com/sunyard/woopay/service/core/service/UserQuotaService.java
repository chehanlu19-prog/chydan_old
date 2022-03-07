package com.sunyard.woopay.service.core.service;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.core.dto.RiskControlDto;
import com.sunyard.woopay.service.core.dto.req.CoreCreditQuotaQueryReqDto;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;

/**
 * @description: 用户授信Service
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:33
 **/
public interface UserQuotaService {

//    ApiRespDto<UserQuotaResultDto> apply(ApiReqDto<UserQuotaDto> apiReqDto);

	/**
	 * 用户授信
	 * @param apiReqDto
	 * @return
	 */
	ApiRespDto<UserQuotaResultDto> userApply(ApiReqDto<UserQuotaDto> apiReqDto);

	/**
	 * 用户授信查询
 	 * @param apiReqDto
	 * @return
	 */
	ResponseDto<UserQuotaResultDto> userCreditQuotaQuery(ApiReqDto<CoreCreditQuotaQueryReqDto> apiReqDto);

	/**
	 * 支用检查
	 * @param apiReqDto
	 * @return
	 */
	ResponseDto<UserQuotaResultDto> orderRiskControl(ApiReqDto<RiskControlDto> apiReqDto);
}
