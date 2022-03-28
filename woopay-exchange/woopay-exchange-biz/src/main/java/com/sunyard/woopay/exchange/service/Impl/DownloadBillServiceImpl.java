package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.recon.api.feign.WoopayReconfeign;
import com.sunyard.woopay.service.recon.dto.DownloadBillReqDto;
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

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Autowired
	private WoopayReconfeign woopayReconfeign;

	@Override
	public void bizValidate(ApiReqDto request, DownloadBillReqDto reqContentDto, Map<String, Object> context) {
		//请求业务参数校验
		reqContentDto.validateParam();
		// 检验商户
		verifyOrgInfo(reqContentDto.getOrganId());
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, DownloadBillReqDto reqContentDto, Map<String, Object> context) {
		//调用对账服务获取对账单文件的下载链接
		log.info("请求对账服务获取对账单下载链接的请求参数：{}", JSONUtil.toJsonStr(reqContentDto));
		R r = woopayReconfeign.getReOrganBillFileLog(reqContentDto);
		log.info("接收到对账服务返回的对账单下载链接的结果为：{}",JSONUtil.toJsonStr(r));
		ResponseDto responseDto = null;
		if(r.isFail()){
			responseDto = ResponseDto.failureResp("REQ_RECON_SERVICE_ERROR",r.getMsg());
		} else {
			responseDto = ResponseDto.successResp(r.getData());
		}
		return ApiRespDto.success(responseDto);
	}

	/**
	 * 校验商户
	 * @param merchantId
	 */
	private void verifyOrgInfo(String merchantId) {
		// 查询商户信息
		R<CoreOrganInfo> result = coreFeign.queryOrgInfoByCondition(OrganInfoQueryDto.build("M", merchantId));
		if (result.isFail() || result==null || result.getData()==null) {
			throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_NOT_EXIST);
		}
		// 校验商户状态
		if (!StringUtils.equals("00", result.getData().getStatus())) {
			throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_STATUS_ABNORMAL);
		}
	}



}
