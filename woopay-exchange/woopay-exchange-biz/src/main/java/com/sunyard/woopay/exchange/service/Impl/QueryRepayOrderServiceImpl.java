package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.exchange.dto.QueryRepayOrderReqDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 还款订单查询
 * @Author : zyf
 * @Date : 2021/12/02 19:44
 * @Version : 1.0
 */
@Slf4j
@Service("queryRepayOrderService")
public class QueryRepayOrderServiceImpl extends AbstractCommonReqService<QueryRepayOrderReqDto> {

	@Override
	public void bizValidate(ApiReqDto request, QueryRepayOrderReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryRepayOrderReqDto reqContentDto, Map<String, Object> context) {
		return null;
	}

}
