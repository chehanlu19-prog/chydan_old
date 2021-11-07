package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.UseApplyProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.res.MchApplyQueryProvideRespDto;

public interface MchApplicationService {
	ResponseDto<UseApplyProvideRespDto> mchApplications(MchApplyProvideReqDto req);

	ResponseDto<MchApplyQueryProvideRespDto> mchApplicationsSysQuery(MchApplyQueryProvideReqDto req);

//	ResponseDto<MchApplicationResp> mchApplicationsRenew(MchApplicationsRenewReq req);
}
