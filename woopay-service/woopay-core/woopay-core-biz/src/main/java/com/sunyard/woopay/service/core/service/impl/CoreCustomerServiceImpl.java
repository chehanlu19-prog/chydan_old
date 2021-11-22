package com.sunyard.woopay.service.core.service.impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.service.core.service.CustomerService;
import org.springframework.stereotype.Service;
import com.sunyard.woopay.service.core.dto.*;

/**
 * @description: 客户相关ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:52
 **/
@Service
public class CoreCustomerServiceImpl implements CustomerService {
    @Override
    public ApiRespDto<ApiRespContentDto> sync(ApiReqDto<CustomerSyncDto> apiReqDto) {
        CustomerSyncDto syncDto = apiReqDto.getBizContent();
        CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
        coreCustomerInf.setCustomerId(syncDto.getCustomerId());
        coreCustomerInf.setCustomerName(syncDto.getCustomerName());
        coreCustomerInf.setPhoneNumber(syncDto.getPhoneNumber());



        return null;
    }

    @Override
    public ApiRespDto<ApiRespContentDto> auth(ApiReqDto<CustomerAuthDto> apiReqDto) {
        return null;
    }

    @Override
    public ApiRespDto<ApiRespContentDto> face(ApiReqDto<CustomerFaceDto> apiReqDto) {
        return null;
    }

    @Override
    public ApiRespDto<CustomerResultDto> query(ApiReqDto<CustomerQueryDto> apiReqDto) {
        return null;
    }
}
