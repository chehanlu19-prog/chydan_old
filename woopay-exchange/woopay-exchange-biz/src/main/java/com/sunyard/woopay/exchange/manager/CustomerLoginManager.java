package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustOperateLogReqDto;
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

	@Autowired(required = false)
	private IntoFeign intoFeign;


	/**
	 * 小程序用户登录
	 *
	 * @param reqDto
	 */
	public ApiRespDto service(CustomerLoginReqDto reqDto) {
		//此处只做简单的参数检查，其他的业务逻辑交给具体的模块处理
		ApiRespDto apiRespDto;
		try {
			reqDto.validateParam();
			reqDto.getDevcInfo().validateParam();
			reqDto.getLoginInfo().validateParam();
			CustomerLoginDto customerLoginDto = new CustomerLoginDto();
			BeanUtils.copyProperties(reqDto, customerLoginDto);
			log.info("调用核心用户登录入参：{}", customerLoginDto);
			R result = coreFeign.customerLogin(customerLoginDto, SecurityConstants.FROM);
			log.info("响应结果：{}", result);
			if (result == null) {
				apiRespDto = ApiRespDto.fail(ResponseDto.failureResp(null, null));
			}
			if (result.isFail()) {
				apiRespDto = ApiRespDto.fail(ResponseDto.failureResp(null, result.getMsg()));
			}
			apiRespDto = ApiRespDto.success();
		} catch (Exception e) {
			log.error("用户登录异常：{}", e.getMessage());
			apiRespDto = ApiRespDto.fail(null, e.getMessage());
		}
		saveLog(reqDto, apiRespDto);
		return apiRespDto;
	}

	public void saveLog(CustomerLoginReqDto dto, ApiRespDto result) {
		CustOperateLogReqDto reqDto = new CustOperateLogReqDto();
		reqDto.setInvokeDrctn(InvokeTypeEnum.APPLET_TO_PAY.getCode());
		reqDto.setInvokeType(InvokeTypeEnum.USER_LOGIN.getCode());
		reqDto.setCustomerId(dto.getCustomerId());
		reqDto.setReqInfo(JSONUtil.toJsonStr(dto));
		reqDto.setRespInfo(JSONUtil.toJsonStr(result));
		log.info("用户登录》》》记录客户操作流水：{}", JSONUtil.toJsonStr(reqDto));
		intoFeign.custOperate(reqDto);
	}

}
