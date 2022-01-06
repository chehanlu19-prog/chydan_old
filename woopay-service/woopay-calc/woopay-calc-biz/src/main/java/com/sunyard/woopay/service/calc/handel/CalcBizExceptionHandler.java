package com.sunyard.woopay.service.calc.handel;

import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/7 15:56
 */
@Slf4j
@RestController
@RestControllerAdvice
public class CalcBizExceptionHandler {

	/**
	 * 全局异常.
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(Exception.class)
	public ApiRespDto handleException(Exception e) {
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.FAIL.getCode(), e.getMessage());
		// TODO 签名
		log.error("缺少必须参数 ex={}", e);
		return resp;
	}

	/**
	 * ParamValidateMissException
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(ParamValidateMissException.class)
	public ApiRespDto handleParamValidateMissException(ParamValidateMissException e) {
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.MISS_PARAM, e);
		// TODO 签名
		log.error("缺少必须参数 ex={}", e.getMessage());
		return resp;
	}

	/**
	 * ParamValidateIllegalException
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(ParamValidateIllegalException.class)
	public ApiRespDto handleParamValidateIllegalException(ParamValidateIllegalException e) {
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.ILLEGAL_PARAM, e);
		// TODO 签名
		log.error("非法参数 ex={}", e.getMessage());
		return resp;
	}

	/**
	 * OrderPayDealException
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(OrderPayDealException.class)
	public ApiRespDto handleOrderPayDealException(OrderPayDealException e) {
		ApiRespDto resp = ApiRespDto.fail(ApiRespCode.DEAL_BIZ_ERROR, e);
		// TODO 签名
		log.error("业务处理失败 ex={}", e.getMessage());
		return resp;
	}
}
