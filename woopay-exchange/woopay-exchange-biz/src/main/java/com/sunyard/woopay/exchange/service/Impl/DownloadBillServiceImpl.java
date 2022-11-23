package com.sunyard.woopay.exchange.service.Impl;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.core.dto.resp.CoreOrganInfoResDto;
import com.kuye.chydan.service.recon.api.feign.ChydanReconFeign;
import com.kuye.chydan.service.recon.dto.DownloadBillReqDto;
import com.kuye.chydan.service.recon.dto.DownloadBillRespDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.dto.DownloadReconBillReqDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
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
public class DownloadBillServiceImpl extends AbstractCommonReqService<DownloadReconBillReqDto> {

	@Autowired(required = false)
	private ChydanCoreFeign coreFeign;

	@Autowired
	private ChydanReconFeign chydanReconFeign;

	@Override
	public void bizValidate(ApiReqDto request, DownloadReconBillReqDto reqContentDto, Map<String, Object> context) {
		//请求业务参数校验
		reqContentDto.validateParam();
		// 检验商户
//		verifyOrgInfo(reqContentDto.getMerchantId());
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, DownloadReconBillReqDto reqContentDto, Map<String, Object> context) {
		//调用对账服务获取对账单文件的下载链接
		log.info("请求对账服务获取对账单下载链接的请求参数：{}", JSONUtil.toJsonStr(reqContentDto));
		DownloadBillReqDto reqDto = new DownloadBillReqDto();
		BeanUtils.copyProperties(reqContentDto,reqDto);
		reqDto.setOrganId(reqContentDto.getMerchantId());
		SingleResponse<DownloadBillRespDto> r = chydanReconFeign.getReconBillFileLog(reqDto);
		log.info("接收到对账服务返回的对账单下载链接的结果为：{}",JSONUtil.toJsonStr(r));
		ResponseDto responseDto = null;
		if(!r.isSuccess()){
			responseDto = ResponseDto.failureResp(r.getErrCode(),r.getErrMessage());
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
		R<CoreOrganInfoResDto> result = coreFeign.queryOrgInfoByCondition(OrganInfoQueryDto.build("M", merchantId));
		if (result.isFail() || result==null || result.getData()==null) {
			throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_NOT_EXIST);
		}
		// 校验商户状态
		if (!StringUtils.equals("00", result.getData().getStatus())) {
			throw new BusinessProcessFailException(OrderPayDealError.MERCHANT_STATUS_ABNORMAL);
		}
	}



}
