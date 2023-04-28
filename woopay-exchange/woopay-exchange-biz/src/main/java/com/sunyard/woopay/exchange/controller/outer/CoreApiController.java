package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.common.sign.util.MD5Utils;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerRepayRemindPopupReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.TestDto;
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


	@Inner(value = false)
	@PostMapping(value = "sign/test")
	public Rresult signTest(@RequestBody TestDto signData) {
		// 根据上送参数+md5密钥值计算签名
		String ourSign = MD5Utils.MD5(signData.getData());
		log.info("接口请求的sign:{}，平台计算的sign:{}", signData.getSign(),ourSign);
		if(StringUtils.equals(ourSign, signData.getSign())){
			return Rresult.ok();
		}
		// 比较签名
		return Rresult.failed("1","验签失败");

	}
}
