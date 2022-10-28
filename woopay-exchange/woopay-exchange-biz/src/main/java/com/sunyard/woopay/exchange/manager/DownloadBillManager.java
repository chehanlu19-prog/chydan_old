package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.core.dto.resp.CoreOrganInfoResDto;
import com.kuye.chydan.service.recon.api.feign.ChydanReconFeign;
import com.kuye.chydan.service.recon.dto.DownloadBillReqDto;
import com.kuye.chydan.service.recon.dto.DownloadBillRespDto;
import com.sunyard.woopay.common.core.dto.*;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.dto.DownloadReconBillReqDto;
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
@Service
public class DownloadBillManager{

	@Autowired(required = false)
	private ChydanCoreFeign coreFeign;

	@Autowired
	private ChydanReconFeign chydanReconFeign;


	public NewApiRespDto<DownloadBillRespDto> downloadBillQuery(DownloadReconBillReqDto reqDto) {
		reqDto.validateParam();
//		verifyOrgInfo(reqDto.getMerchantId());
		//调用对账服务获取对账单文件的下载链接
		log.info("请求对账服务获取对账单下载链接的请求参数：{}", JSONUtil.toJsonStr(reqDto));
		DownloadBillReqDto downloadBillReqDto = new DownloadBillReqDto();
		BeanUtils.copyProperties(reqDto,downloadBillReqDto);
		downloadBillReqDto.setOrganId(reqDto.getMerchantId());
		SingleResponse<DownloadBillRespDto> r = chydanReconFeign.getReconBillFileLog(downloadBillReqDto);
		log.info("接收到对账服务返回的对账单下载链接的结果为：{}",JSONUtil.toJsonStr(r));
		NewResponseDto responseDto = null;
		if(!r.isSuccess()){
			responseDto = NewResponseDto.failureResp(r.getErrCode(),r.getErrMessage());
			return NewApiRespDto.fail(NewResponseDto.failureResp(r.getErrCode(),r.getErrMessage()));

		} else {
			responseDto = NewResponseDto.successResp(r.getData());
			return NewApiRespDto.success(NewResponseDto.successResp(r.getData()));
		}
//		return NewApiRespDto.success(responseDto);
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
