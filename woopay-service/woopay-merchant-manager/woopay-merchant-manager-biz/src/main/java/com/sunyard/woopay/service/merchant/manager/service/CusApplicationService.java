package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.CusApplyQueryProvideRespDto;

public interface CusApplicationService {

	ResponseDto cusApplications(CusApplyProvideReqDto req);

	ResponseDto<CusApplyQueryProvideRespDto> cusApplicationsQuery(CusApplyQueryProvideReqDto req);

//	ResponseDto<CusApplicationResp> cusApplicationsRenew(CusApplicationsRenewReq req);

	ResponseDto cusApplySmsCode(CusSmsCodeProvideReqDto cusSmsCodeProvideReqDto);
}
