package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.exchange.dto.DownloadBillReqDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 对账单查询
 * @Author : zyf
 * @Date : 2021/11/28 10:07
 * @Version : 1.0
 */
@Slf4j
@Service("downloadBillService")
public class DownloadBillServiceImpl extends AbstractCommonReqService<DownloadBillReqDto> {


	@Override
	public void bizValidate(ApiReqDto request, DownloadBillReqDto reqContentDto, Map<String, Object> context) {

	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, DownloadBillReqDto reqContentDto, Map<String, Object> context) {

		return null;
	}



}
