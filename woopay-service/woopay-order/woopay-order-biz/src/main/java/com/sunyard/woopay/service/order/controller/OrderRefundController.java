package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.dto.req.InvokeRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderReconQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.manager.RefundManage;
import com.sunyard.woopay.service.order.manager.RefundNotifyManager;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
	private RefundManage refundManage;

	@Autowired
	private RefundNotifyManager refundNotifyManager;

	@Autowired
	private OrderLogRefundService orderLogRefundService;

	/**
	 * 发起退款
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "发起退款", notes = "发起退款")
	@PostMapping( value = "/invoke/refund" )
	@ParamVerify
	public R invokeRefund(@RequestBody InvokeRefundReqDto req) {
		log.info("订单退款请求参数:{}", JSON.toJSON(req));
		return refundManage.invokeRefund(req);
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
		return refundNotifyManager.refundResultNotify(req);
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
		return refundManage.queryOrderRefund(req);
	}

	/**
	 * 对账退款订单查询
	 * @param pageQueryRecon
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "对账退款订单查询", notes = "对账退款订单查询")
	@PostMapping( value = "/refund/recon/page/query" )
	public R<List<OrderLogRefund>> refundOrderPageQuery(@RequestBody OrderReconQueryReqDto pageQueryRecon) {
		log.info("对账退款订单查询请求参数:{}", JSON.toJSON(pageQueryRecon));
		return R.ok(orderLogRefundService.pageQueryRecon(pageQueryRecon));
	}

}
