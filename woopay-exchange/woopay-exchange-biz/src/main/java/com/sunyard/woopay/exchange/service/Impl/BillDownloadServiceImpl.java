package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.security.util.JsonUtils;
import com.sunyard.woopay.exchange.dto.BillDownloadReqDto;
import com.sunyard.woopay.exchange.dto.BillDownloadRespDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.recon.api.feign.WoopayBoafeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单下载业务处理
 * @date 2021-06-01 10:25:54
 * @Version 1.0
 */
@Slf4j
@Service("billDownloadService")
public class BillDownloadServiceImpl extends AbstractCommonReqService<BillDownloadReqDto> {

	@Autowired
	private WoopayBoafeign woopayBoafeign;

	@Override
	public void bizValidate(ApiReqDto request, BillDownloadReqDto reqContentDto, Map<String, Object> context) {
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, BillDownloadReqDto reqContentDto, Map<String, Object> context) {
		//请求对账服务下载相关对账单，返回对账单下载地址链接
		log.info("请求对账服务,系统编号：{},账单类型：{},对账日期：{}",request.getSourceId(),reqContentDto.getBillType(),reqContentDto.getBoaDate());
		ResponseDto responseDto = woopayBoafeign.downloadBill(request.getSourceId(),reqContentDto.getBillType(),reqContentDto.getBoaDate());
		log.info("对账服务返回的响应结果为：{}", JsonUtils.toJsonString(responseDto));
		if(responseDto ==null){
			throw new OrderPayDealException(OrderPayDealError.BOA_SERVICE_ERROR);
		}
		if(responseDto.isSuccess()){
			BillDownloadRespDto billDownloadRespDto =  ConvertUtils.convertData(responseDto.getBizContent(), BillDownloadRespDto.class);
			responseDto.setBizContent(billDownloadRespDto);
			return ApiRespDto.success(responseDto);
		}else{
			return ApiRespDto.fail(responseDto);
		}

	}

}
