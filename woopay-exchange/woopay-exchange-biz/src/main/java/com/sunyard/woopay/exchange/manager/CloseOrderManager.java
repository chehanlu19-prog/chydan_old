package com.sunyard.woopay.exchange.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.MerchantOrderCloseReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.exchange.dto.order.close.ColseOrderReqDto;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author hanlu.che
 * @date 2023/2/23 10:18
 */
@Slf4j
@Service
public class CloseOrderManager {

	@Resource
	private ChydanOrderFeign orderFeign;

	public NewApiRespDto merchantOrderClose(NewApiReqDto<ColseOrderReqDto> reqDto ){

		//参数校验
		reqDto.validateParam();

		MerchantOrderCloseReqDto orderCloseReqDto = new MerchantOrderCloseReqDto();

		//请求参数
		BeanUtils.copyProperties(reqDto.getContent(),orderCloseReqDto);
		//商户号为空则从请求头获取商户号
		orderCloseReqDto.setMerchantId(StringUtil.isBlank(reqDto.getContent().getMerchantId())?reqDto.getSourceId():reqDto.getContent().getMerchantId());

		//远程调用
		SingleResponse response = orderFeign.merchantOrderClose(orderCloseReqDto, SecurityConstants.FROM_IN);

		//结果返回
		if( response.isSuccess() ){
			return NewApiRespDto.success();
		}else {
			return NewApiRespDto.fail(response.getErrCode(),response.getErrMessage());
		}
	}
}
