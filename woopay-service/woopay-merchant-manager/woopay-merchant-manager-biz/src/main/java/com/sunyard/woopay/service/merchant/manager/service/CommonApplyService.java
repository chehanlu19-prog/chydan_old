package com.sunyard.woopay.service.merchant.manager.service;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideRespDto;

public interface CommonApplyService {
	ResponseDto<UploadImgProvideRespDto> mediaImages(UploadImgProvideReqDto req);
}
