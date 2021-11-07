package com.sunyard.woopay.service.order.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.order.service.BoaOrderDataService;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 待对账订单数据
 * @Author : daoq.c
 * @Date : 2021/5/12 14:25
 * @Version : 1.0
 */
@AllArgsConstructor
@RequestMapping("/boa")
@RestController
public class BoaOrderDataController {

	@Autowired
	private BoaOrderDataService boaOrderDataService;

	/**
	 * 查询统计待对账的支付订单总数
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "统计待对账的支付订单总数", notes = "统计待对账的支付订单总数")
	@PostMapping("/getBoaPayOrderCount" )
	public R getBoaPayOrderCount(@RequestParam(value = "boaDate") String boaDate,
								 @RequestParam(value = "bizSysId") String bizSysId,
								 @RequestParam(value = "gateChnId") String gateChnId) {
		return R.ok(boaOrderDataService.countPayOrder(boaDate, bizSysId, gateChnId));
	}

	/**
	 * 分页查询待对账的支付订单数据
	 * @param boaDate
	 * @param gateChnId
	 * @param pageSize
	 * @param startIndex
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "分页查询待对账的支付订单数据", notes = "分页查询待对账的支付订单数据")
	@PostMapping("/pageBoaPayOrder" )
	public R getBoaBillTaskPage(@RequestParam(value = "boaDate") String boaDate,
								@RequestParam(value = "bizSysId") String bizSysId,
								@RequestParam(value = "gateChnId") String gateChnId,
								@RequestParam(value = "pageSize") int pageSize,
								@RequestParam(value = "startIndex") int startIndex) {
		return R.ok(boaOrderDataService.pageQueryPayOrder(pageSize, startIndex, boaDate, bizSysId, gateChnId));
	}

	/**
	 * 查询统计待对账的退款订单总数
	 * @param boaDate
	 * @param gateChnId
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "统计待对账的退款订单总数", notes = "统计待对账的退款订单总数")
	@PostMapping("/getBoaRefundOrderCount" )
	public R getBoaRefundOrderCount(@RequestParam(value = "boaDate") String boaDate,
									@RequestParam(value = "bizSysId") String bizSysId,
									@RequestParam(value = "gateChnId") String gateChnId) {
		return R.ok(boaOrderDataService.countRefundOrder(boaDate, bizSysId, gateChnId));
	}

	/**
	 * 分页查询待对账的退款订单数据
	 * @param boaDate
	 * @param gateChnId
	 * @param pageSize
	 * @param startIndex
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "分页查询待对账的退款订单数据", notes = "分页查询待对账的退款订单数据")
	@PostMapping("/pageBoaRefundOrder")
	public R pageBoaRefundOrder(@RequestParam(value = "boaDate") String boaDate,
								@RequestParam(value = "bizSysId") String bizSysId,
								@RequestParam(value = "gateChnId") String gateChnId,
								@RequestParam(value = "pageSize") int pageSize,
								@RequestParam(value = "startIndex") int startIndex) {
		return R.ok(boaOrderDataService.pageQueryRefundOrder(pageSize, startIndex, boaDate, bizSysId, gateChnId));
	}
}
