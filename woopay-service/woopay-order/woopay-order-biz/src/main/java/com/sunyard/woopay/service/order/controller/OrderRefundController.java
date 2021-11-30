package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.service.order.dto.req.OrderRefundCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.manager.OrderRefundManage;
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
 * @description: 订单退款
 * @author: ali.lv
 * @create: 2021/11/30 9:43 上午
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/exchange")
@Api(value = "ord", tags = " 退款订单管理")
public class OrderRefundController {

	@Autowired
	private OrderRefundManage orderRefundManage;

	/**
	 * 订单退款创建
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "订单退款创建", notes = "订单退款创建")
	@PostMapping( value = "/order/refund" )
	@ParamVerify
	public R updateById(@RequestBody OrderRefundCreateReqDto req) {
		log.info("订单退款创建请求参数:{}", JSON.toJSON(req));
		return R.ok(orderRefundManage.orderRefundCreate(req));
	}


	/**
	 * 退款结果通知
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "退款结果通知", notes = "退款结果通知")
	@PostMapping( value = "/refund/notice" )
	@ParamVerify
	public R refundResultNotify(@RequestBody RefundResultNotifyReqDto req) {
		log.info("退款结果通知请求参数:{}", JSON.toJSON(req));
		return orderRefundManage.refundResultNotify(req);
	}



}
