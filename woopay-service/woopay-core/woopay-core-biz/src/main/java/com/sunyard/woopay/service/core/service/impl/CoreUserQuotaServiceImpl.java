package com.sunyard.woopay.service.core.service.impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;
import com.sunyard.woopay.service.core.service.UserQuotaService;
import org.springframework.stereotype.Service;

/**
 * @description: 用户授信ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:33
 **/
@Service
public class CoreUserQuotaServiceImpl implements UserQuotaService {
    @Override
    public ApiRespDto<UserQuotaResultDto> apply(ApiReqDto<UserQuotaDto> apiReqDto) {
        return null;
    }
}
