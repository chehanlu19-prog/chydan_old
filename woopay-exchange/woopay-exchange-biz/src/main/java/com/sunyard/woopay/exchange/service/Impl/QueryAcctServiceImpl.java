package com.sunyard.woopay.exchange.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 电子账簿查询
 * @Author : zyf
 * @Date : 2021/11/25 14:27
 * @Version : 1.0
 */
@Slf4j
@Service("queryAcctService")
public class QueryAcctServiceImpl extends AbstractCommonReqService<QueryAcctReqDto> {


	@Override
	public void bizValidate(ApiReqDto request, QueryAcctReqDto reqContentDto, Map<String, Object> context) {
		//校验所属源类型是否存在
		// TODO: 2021/11/26
		//校验所属源编号是否存在
		// TODO: 2021/11/26
		//校验该所属源是否拥有该账簿类型
		// TODO: 2021/11/26
		//校验该所属源是否拥有该账簿编号
		// TODO: 2021/11/26
	}

	@Override
	public ApiRespDto doBiz(ApiReqDto request, QueryAcctReqDto reqContentDto, Map<String, Object> context) {

		return null;
	}



}
