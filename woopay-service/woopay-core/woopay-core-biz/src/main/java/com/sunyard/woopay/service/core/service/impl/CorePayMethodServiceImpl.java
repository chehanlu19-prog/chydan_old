package com.sunyard.woopay.service.core.service.impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.service.core.dto.PayMethQueryDto;
import com.sunyard.woopay.service.core.dto.PayMethResultDto;
import com.sunyard.woopay.service.core.service.PayMethodService;
import org.springframework.stereotype.Service;

/**
 * @description: 支付方式查询ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:17
 **/
@Service
public class CorePayMethodServiceImpl implements PayMethodService {
    @Override
    public ApiRespDto<PayMethResultDto> queryPayMethods(ApiReqDto<PayMethQueryDto> apiReqDto) {
        return null;
    }
}
