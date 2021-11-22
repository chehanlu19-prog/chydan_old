package com.sunyard.woopay.service.core.service.impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.service.core.dto.CustomerAuthDto;
import com.sunyard.woopay.service.core.dto.CustomerFaceDto;
import com.sunyard.woopay.service.core.dto.CustomerSyncDto;
import com.sunyard.woopay.service.core.service.CustomerService;
import org.springframework.stereotype.Service;

/**
 * @description: 客户相关ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:52
 **/
@Service
public class CustomerServiceImpl implements CustomerService {
    @Override
    public ApiRespContentDto sync(ApiReqDto<CustomerSyncDto> apiReqDto) {
        return null;
    }

    @Override
    public ApiRespContentDto auth(ApiReqDto<CustomerAuthDto> apiReqDto) {
        return null;
    }

    @Override
    public ApiRespContentDto face(ApiReqDto<CustomerFaceDto> apiReqDto) {
        return null;
    }
}
