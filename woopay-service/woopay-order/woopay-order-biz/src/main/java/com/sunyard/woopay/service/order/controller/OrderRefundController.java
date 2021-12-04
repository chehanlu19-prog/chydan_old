package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.service.order.dto.req.OrderRefundCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.manager.OrderRefundManage;
import com.sunyard.woopay.service.order.manager.QueryManager;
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
@RequestMapping("/order")
@Api(value = "ord", tags = " 退款订单管理")
public class OrderRefundController {

	@Autowired
	private OrderRefundManage orderRefundManage;

	@Autowired
	private QueryManager queryManager;

	/**
	 * 退款订单创建
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "发起退款", notes = "发起退款")
	@PostMapping( value = "/refund/create" )
	@ParamVerify
	public R orderRefundCreate(@RequestBody OrderRefundCreateReqDto req) {
		log.info("订单退款请求参数:{}", JSON.toJSON(req));
		return R.ok(orderRefundManage.orderRefundCreate(req));
	}

	/**
	 * 发起退款
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "发起退款", notes = "发起退款")
	@PostMapping( value = "/initiate/refund" )
	@ParamVerify
	public R orderRefund(@RequestBody OrderRefundReqDto req) {
		log.info("订单退款请求参数:{}", JSON.toJSON(req));
		return R.ok(orderRefundManage.orderRefund(req));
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

	/**
	 * 退款订单查询
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "退款结果通知", notes = "退款结果通知")
	@PostMapping( value = "/refund/query" )
	@ParamVerify
	public R queryOrderRefund(@RequestBody OrderRefundQueryReqDto req) {
		log.info("退款订单请求参数:{}", JSON.toJSON(req));
		return queryManager.queryOrderRefund(req);
	}


}
