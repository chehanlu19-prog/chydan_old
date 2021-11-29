package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.service.order.dto.req.PayOrderCreateReqDto;
import com.sunyard.woopay.service.order.manager.PayOrderManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/28
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/ord")
@Api(value = "ord", tags = " 支付订单管理")
public class PayOrderController {
	@Autowired
	private PayOrderManager payOrderManager;
	/**
	 * 支付订单创建
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付订单创建", notes = "支付订单创建")
	@PostMapping( value = "/pay/create" )
	@ParamVerify
	public R payOrderCreate(@RequestBody PayOrderCreateReqDto req) {
		log.info("支付订单创建请求参数:{}", JSON.toJSON(req));
		return payOrderManager.payOrderCreate(req);
	}


}
