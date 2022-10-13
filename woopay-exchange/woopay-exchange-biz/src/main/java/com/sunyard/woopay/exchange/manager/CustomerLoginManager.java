package com.sunyard.woopay.exchange.manager;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.req.CustomerLoginDto;
import com.kuye.chydan.service.core.dto.req.DevcInfo;
import com.kuye.chydan.service.core.dto.req.LoginInfo;
import com.kuye.chydan.service.order.dto.req.CustOperateLogReqDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginResDto;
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
	private ChydanCoreFeign coreFeign;

	@Autowired(required = false)
	private ChydanOrderFeign chydanOrderFeign;


	/**
	 * 小程序用户登录
	 *
	 * @param reqDto
	 */
	public ApiRespDto<CustomerLoginResDto> service(CustomerLoginReqDto reqDto) {
		//此处只做简单的参数检查，其他的业务逻辑交给具体的模块处理
		ApiRespDto<CustomerLoginResDto> apiRespDto;
		CustomerLoginResDto customerLoginResDto = new CustomerLoginResDto();
		try {
			// 为了捕获异常。
			ParamValidateUtils.validate(reqDto);
			CustomerLoginDto customerLoginDto = new CustomerLoginDto();
			BeanUtils.copyProperties(reqDto, customerLoginDto);
			customerLoginDto.setOrderId(reqDto.getOutOrderId());
			DevcInfo devcInfo = new DevcInfo();
			BeanUtils.copyProperties(reqDto.getDevcInfo(), devcInfo);
			LoginInfo loginInfo = new LoginInfo();
			BeanUtils.copyProperties(reqDto.getLoginInfo(), loginInfo);
			customerLoginDto.setDevcInfo(devcInfo);
			customerLoginDto.setLoginInfo(loginInfo);
			log.info("调用核心用户登录入参：{}", customerLoginDto);
			R result = coreFeign.customerLogin(customerLoginDto, SecurityConstants.FROM);
			log.info("响应结果：{}", result);
			if (result != null && result.isSuccess()) {
				customerLoginResDto.setResult("S");
				customerLoginResDto.setResultMsg("成功");
				apiRespDto = ApiRespDto.success();
				apiRespDto.build(customerLoginResDto);
			} else {
				String subMsg = result == null ? null : result.getMsg();
				customerLoginResDto.setResult("F");
				customerLoginResDto.setResultMsg(subMsg);
				apiRespDto = ApiRespDto.fail(ResponseDto.failureResp(null, subMsg));
			}
		} catch (Exception e) {
			log.error("用户登录异常：{}", e.getMessage());
			customerLoginResDto.setResult("F");
			customerLoginResDto.setResultMsg(e.getMessage());
			apiRespDto = ApiRespDto.fail(ApiRespCode.MISS_PARAM.getCode(), ApiRespCode.MISS_PARAM.getMsg());
		}

		apiRespDto.build(customerLoginResDto);

//		saveLog(reqDto, apiRespDto);

		return apiRespDto;
	}

	/**
	 * 保存日志：有个问题就是如果customerId为空，那用户操作流水就插入不进去，只能默认给个0。
	 *
	 * @param dto
	 * @param result
	 */
	public void saveLog(CustomerLoginReqDto dto, NewApiRespDto result) {
		CustOperateLogReqDto reqDto = new CustOperateLogReqDto();
		reqDto.setCustomerId(dto.getCustomerId() == null ? "0" : dto.getCustomerId());
		reqDto.setOrderId(dto.getOutOrderId());
		reqDto.setInvokeDrctn(InvokeTypeEnum.APPLET_TO_PAY.getCode());
		reqDto.setInvokeType(InvokeTypeEnum.USER_LOGIN.getCode());
		reqDto.setInvokeStatus(ApiRespCode.SUCCESS.equals(result.getCode()) ? "00" : "01");
		reqDto.setReqInfo(JSONUtil.toJsonStr(dto));
		reqDto.setRespInfo(JSONUtil.toJsonStr(result));
		log.info("用户登录》》》记录客户操作流水：{}", JSONUtil.toJsonStr(reqDto));
		// TODO 没有地方记
//		chydanOrderFeign.custOperate(reqDto);
	}

}
