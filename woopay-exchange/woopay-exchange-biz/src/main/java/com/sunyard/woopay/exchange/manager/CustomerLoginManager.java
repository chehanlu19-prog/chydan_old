package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginReqDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CustomerLoginDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/6/13 14:10
 */
@Slf4j
@Service
public class CustomerLoginManager {

	@Autowired(required = false)
	private CoreFeign coreFeign;


	/**
	 * 小程序用户登录
	 *
	 * @param reqDto
	 */
	public ApiRespDto service(CustomerLoginReqDto reqDto) {
		//此处只做简单的参数检查，其他的业务逻辑交给具体的模块处理
		CustomerLoginDto customerLoginDto = new CustomerLoginDto();
		BeanUtils.copyProperties(reqDto, customerLoginDto);
		log.info("调用核心用户登录入参：{}", customerLoginDto);
		Rresult result = coreFeign.customerLogin(customerLoginDto, SecurityConstants.FROM);
		log.info("响应结果：{}", result);
		if (result == null) {
			return ApiRespDto.fail(ResultCode.FAIL.getCode(), ResultCode.FAIL.getMsg());
		}
		return ApiRespDto.success();
	}

}
