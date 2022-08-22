package com.sunyard.woopay.service.core.service;

import com.kuye.chydan.service.core.dto.req.CustomerPhoneUpdDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.data.po.CustResultDto;
import com.sunyard.woopay.data.po.CustomerResultDto;
import com.sunyard.woopay.service.core.dto.*;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.service.core.dto.req.CustomerAuthDto;
import com.sunyard.woopay.service.core.dto.req.CustomerFaceDto;
import com.sunyard.woopay.service.core.dto.req.CustomerQueryDto;
import com.sunyard.woopay.service.core.dto.req.CustomerSyncDto;

/**
 * @description: 客户相关Service
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:51
 **/
public interface CustomerService {

    ApiRespDto<ApiRespContentDto>  sync(ApiReqDto<CustomerSyncDto> apiReqDto);

    ApiRespDto<ApiRespContentDto> auth(ApiReqDto<CustomerAuthDto> apiReqDto);

    ApiRespDto<ApiRespContentDto> face(ApiReqDto<CustomerFaceDto> apiReqDto);

    ApiRespDto<CustomerResultDto> query(ApiReqDto<CustomerQueryDto> apiReqDto);

    CustNameResultDto queryCustNameById(String customerId);

    ApiRespDto<ApiRespContentDto> authRisk(ApiReqDto<CustomerAuthDto> apiReqDto);

    ApiRespDto<ApiRespContentDto> faceRisk(ApiReqDto<CustomerFaceDto> apiReqDto);

    ApiRespDto<CustResultDto> queryRisk(ApiReqDto<CustomerQueryDto> apiReqDto);

    ApiRespContentDto phoneUpd(CustomerPhoneUpdDto customerPhoneUpdDto);
}
