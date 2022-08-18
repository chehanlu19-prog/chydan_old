package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.FirstPayResultQueryReqDto;
import com.sunyard.woopay.exchange.manager.FirstPayResultQueryManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:支付接口
 * @author: ali.lv
 * @create: 2022/8/16 3:52 下午
 **/
@Slf4j
@RequestMapping(value = "/exchange/")
@RestController
public class OrderApiController {

	@Autowired
	private FirstPayResultQueryManager firstPayResultQueryManager;


	/**
	 * 首款支付结果查询
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/firstpay/result/query")
	public NewApiRespDto<String> FirstPayResultQuery(@RequestBody ApiReqDto<FirstPayResultQueryReqDto> reqDto) {
		log.info("首款支付结果查询请求参数:{}", JSON.toJSON(reqDto));
		return firstPayResultQueryManager.firstPayResultQuery(reqDto.getContent());
	}


}
