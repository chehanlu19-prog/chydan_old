package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerRepayRemindPopupReqDto;
import com.sunyard.woopay.exchange.manager.core.RepayRemindPopupManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:核心
 * @author: ali.lv
 * @create: 2023/3/30 09:54
 **/
@Slf4j
@RequestMapping(value = "/exchange/core/")
@RestController
public class CoreApiController {

	@Autowired
	private RepayRemindPopupManager repayRemindPopupManager;

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "repay/remind/popup")
	public NewApiRespDto repayRemindPopup(@RequestBody NewApiReqDto<CustomerRepayRemindPopupReqDto> reqDto) {
		log.info("客户还款提醒触发入参:{}", JSON.toJSON(reqDto));
		reqDto.validateParam();
		return repayRemindPopupManager.repayRemindPopup(reqDto.getContent());
	}

}
