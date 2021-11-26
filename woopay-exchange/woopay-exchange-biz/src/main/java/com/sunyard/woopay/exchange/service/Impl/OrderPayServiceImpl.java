package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.exchange.dto.OrderPayReqDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 通道订单创建
 * @Author : zyf
 * @Date : 2021/11/25 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("orderPayService")
public class OrderPayServiceImpl extends AbstractCommonReqService<OrderPayReqDto> {


	@Override
	public void bizValidate(ApiReqDto request, OrderPayReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, OrderPayReqDto reqContentDto, Map<String, Object> context) {

		return null;
	}



}
