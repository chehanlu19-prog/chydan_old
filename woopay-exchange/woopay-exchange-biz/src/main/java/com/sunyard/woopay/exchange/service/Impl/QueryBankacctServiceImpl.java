package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.exchange.dto.QueryBankacctReqDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 机构绑定银行账户查询
 * @Author : zyf
 * @Date : 2021/11/25 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("queryBankacctService")
public class QueryBankacctServiceImpl extends AbstractCommonReqService<QueryBankacctReqDto> {


	@Override
	public void bizValidate(ApiReqDto request, QueryBankacctReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryBankacctReqDto reqContentDto, Map<String, Object> context) {

		return null;
	}



}
