package com.sunyard.woopay.service.core.service;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.service.core.dto.CustomerAuthDto;
import com.sunyard.woopay.service.core.dto.CustomerFaceDto;
import com.sunyard.woopay.service.core.dto.CustomerQueryDto;
import com.sunyard.woopay.service.core.dto.CustomerSyncDto;

/**
 * @description: 客户相关Service
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:51
 **/
public interface CustomerService {

    ApiRespContentDto sync(ApiReqDto<CustomerSyncDto> apiReqDto);

    ApiRespContentDto auth(ApiReqDto<CustomerAuthDto> apiReqDto);

    ApiRespContentDto face(ApiReqDto<CustomerFaceDto> apiReqDto);

    ApiRespContentDto query(ApiReqDto<CustomerQueryDto> apiReqDto);
}
