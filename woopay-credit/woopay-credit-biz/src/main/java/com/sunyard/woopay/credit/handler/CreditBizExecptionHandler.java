package com.sunyard.woopay.credit.handler;

import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.credit.exception.IntoException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/19 3:42 下午
 **/
@Slf4j
@RestController
@RestControllerAdvice
public class CreditBizExecptionHandler {
	/**
	 * IntoException
	 *
	 * @param e the e
	 * @return R
	 */
	@ExceptionHandler(IntoException.class)
	public R handleOrderPayDealException(String msg,IntoException e) {
		R resp = R.failed(msg);
		// TODO 签名
		log.error("业务处理失败 ex={}", e.getMessage());
		return resp;
	}
}
