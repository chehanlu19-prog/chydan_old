package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.JsonUtil;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.recon.api.feign.WoopayReconfeign;
import com.sunyard.woopay.service.recon.dto.DownloadBillReqDto;
import com.sunyard.woopay.service.recon.dto.DownloadBillRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 对账单查询
 * @Author : wd2228 10:07
 * @Version : 1.0
 */
@Slf4j
@Service("downloadBillService")
public class DownloadBillServiceImpl extends AbstractCommonReqService<DownloadBillReqDto> {

	@Autowired
	private WoopayReconfeign woopayReconfeign;


	@Override
	public void bizValidate(ApiReqDto request, DownloadBillReqDto reqContentDto, Map<String, Object> context) {
		//请求业务参数校验
		reqContentDto.validateParam();
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, DownloadBillReqDto reqContentDto, Map<String, Object> context) {
		//调用对账服务获取对账单文件的下载链接
		log.info("请求对账服务获取对账单下载链接的请求参数：{}", JsonUtil.beanToJsonAsStr(reqContentDto));
		R<DownloadBillRespDto> r = woopayReconfeign.getReOrganBillFileLog(reqContentDto);
		log.info("接收到对账服务返回的对账单下载链接的结果为：{}",JsonUtil.beanToJsonAsStr(r));
		ResponseDto responseDto = null;
		if(r.isFail()){
			responseDto = ResponseDto.failureResp("REQ_RECON_SERVICE_ERROR",r.getMsg());
		}
		responseDto = ResponseDto.successResp(r.getData());
		return ApiRespDto.success(responseDto);
	}



}
