package com.sunyard.woopay.service.core.service;

import com.kuye.chydan.service.core.dto.req.PayMethQueryReqDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.data.po.PayMethResultDto;
import com.sunyard.woopay.service.core.dto.req.PayMethQueryDto;

/**
 * @description: 支付方式查询Service
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:16
 **/
public interface PayMethodService {

    ApiRespDto<PayMethResultDto> queryPayMethods(ApiReqDto<PayMethQueryDto> apiReqDto);

	String queryPayMethName(PayMethQueryReqDto reqDto);

}
