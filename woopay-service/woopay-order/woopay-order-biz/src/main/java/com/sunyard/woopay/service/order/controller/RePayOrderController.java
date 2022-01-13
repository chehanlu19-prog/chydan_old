package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.service.order.dto.req.AdjustCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.RePayOrderQueryReqDto;
import com.sunyard.woopay.service.order.manager.RepayOrderManager;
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
 * @ClassName: RePayOrderController
 * @Deescription: 还款订单管理
 * @Author: guangw.dang
 * @Date: 2022/1/7 9:18
 * @Version: V1.0
 **/
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/order")
@Api(value = "order", tags = " 还款订单管理")
public class RePayOrderController {

	@Autowired
	private RepayOrderManager repayOrderManager;

	/**
	 * 还款订单查询
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "还款订单查询", notes = "还款订单查询")
	@PostMapping( value = "/repay/query/info" )
	@ParamVerify
	public R rePayOrderQueryInfo(@RequestBody RePayOrderQueryReqDto req) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(req));
		return repayOrderManager.rePayOrderQueryInfo(req);
	}

	/**
	 * 更新原支付订单还款状态
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "更新原支付订单还款状态", notes = "更新原支付订单还款状态")
	@PostMapping( value = "/repay/update/repay/status" )
	@ParamVerify
	public R updateOrderRepayStatus(@RequestBody RePayOrderQueryReqDto req) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(req));
		return repayOrderManager.rePayOrderQueryInfo(req);
	}

	/**
	 * 创建订单调整表
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "创建订单调整表", notes = "创建订单调整表")
	@PostMapping( value = "/adjust/create" )
	@ParamVerify
	public R repayAdjustCreate(@RequestBody AdjustCreateReqDto req) {
		log.info("创建订单调整表请求参数:{}", JSON.toJSON(req));
		return repayOrderManager.repayAdjustCreate(req);
	}
}
