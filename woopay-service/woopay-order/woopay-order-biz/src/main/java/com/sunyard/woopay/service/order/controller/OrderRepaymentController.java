package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.service.order.dto.req.OrderPaymentCreateReqDto;
import com.sunyard.woopay.service.order.manager.RepaymentCreateManager;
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
 * @description: 订单还款
 * @author: ali.lv
 * @create: 2021/12/5 10:37 上午
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/order")
@Api(value = "ord", tags = " 还款订单管理")
public class OrderRepaymentController {

	@Autowired
	private RepaymentCreateManager repaymentCreateManager;

	/**
	 * 还款订单预创建
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "还款订单预创建", notes = "还款订单预创建")
	@PostMapping( value = "/repayment/create" )
	@ParamVerify
	public R orderRepaymentCreate(@RequestBody OrderPaymentCreateReqDto req) {
		log.info("支付订单创建请求参数:{}", JSON.toJSON(req));
		return repaymentCreateManager.orderRepaymentCreate(req);
	}

}
