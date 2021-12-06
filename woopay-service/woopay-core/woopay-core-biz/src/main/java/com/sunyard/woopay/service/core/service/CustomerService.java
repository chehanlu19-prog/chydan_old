package com.sunyard.woopay.service.core.service;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.service.core.dto.*;
import com.sunyard.woopay.service.core.dto.resp.CustNameResultDto;

/**
 * @description: 客户相关Service
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:51
 **/
public interface CustomerService {

    ApiRespDto<ApiRespContentDto> sync(ApiReqDto<CustomerSyncDto> apiReqDto);

    ApiRespDto<ApiRespContentDto> auth(ApiReqDto<CustomerAuthDto> apiReqDto);

    ApiRespDto<ApiRespContentDto> face(ApiReqDto<CustomerFaceDto> apiReqDto);

    ApiRespDto<CustomerResultDto> query(ApiReqDto<CustomerQueryDto> apiReqDto);

    CustNameResultDto queryCustNameById(String customerId);
}
