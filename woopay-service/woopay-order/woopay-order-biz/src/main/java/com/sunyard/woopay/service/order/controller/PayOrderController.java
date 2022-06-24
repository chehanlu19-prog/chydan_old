package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.security.annotation.ParamVerify;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.manager.*;
import com.sunyard.woopay.service.order.schedule.QuerySchedule;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRePayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description:支付订单管理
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

	@Autowired
	private PayStaticOrderManager payStaticOrderManager;

	@Autowired
	private QuerySchedule querySchedule;

	@Autowired
	private PayNotifyManager payNotifyManager;

	@Autowired
	private QueryPayResultManager queryPayResultManager;

	@Autowired
	private AdjustReturnManage adjustReturnManage;

	@Autowired
	private OrderLogPayService orderLogPayService;

	@Autowired
	private OrderLogAdjustService orderLogAdjustService;

	@Autowired
	private PayOrderMessage payOrderMessage;

	@Autowired
	private OrderLogRePayService orderLogRePayService;

	/**
	 * 更新支付订单流水表
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "更新支付订单流水表", notes = "更新支付订单流水表")
	@PostMapping( value = "/pay/update" )
	@ParamVerify
	public R updateById(@RequestBody PayOrderUpdateReqDto req) {
		log.info("更新支付订单流水表请求参数:{}", JSON.toJSON(req));
		return payOrderManager.payOrderUpdate(req);
	}
	/**
	 * 支付订单创建
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付订单创建", notes = "支付订单创建")
	@PostMapping( value = "/pay/create" )
	@ParamVerify
	public R payOrderUpdate(@RequestBody PayOrderCreateReqDto req) {
		log.info("支付订单创建请求参数:{}", JSON.toJSON(req));
		return payOrderManager.payOrderCreate(req);
	}

	/**
	 * 恢复源还款订单流水表
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "恢复源还款订单流水表", notes = "恢复源还款订单流水表")
	@PostMapping( value = "/repay/update" )
	@ParamVerify
	public R updateRepayOrder(@RequestBody PayOrderUpdateReqDto req) {
		log.info("恢复源还款订单流水表请求参数:{}", JSON.toJSON(req));
		return payOrderManager.updateRepayOrder(req);
	}

	/**
	 * 支付订单查询
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付订单查询", notes = "支付订单查询")
	@PostMapping( value = "/pay/query" )
	@ParamVerify
	public R payOrderQuery(@RequestBody PayOrderQueryReqDto req) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(req));
		return payOrderManager.payOrderQuery(req);
	}

	/**
	 * 支付订单查询
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付订单查询", notes = "支付订单查询")
	@PostMapping( value = "/pay/query/info" )
	@ParamVerify
	public R payOrderQueryInfo(@RequestBody PayOrderQueryReqDto req) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(req));
		return payOrderManager.payOrderQueryInfo(req);
	}
	/**
	 * 查询订单列表
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询订单列表", notes = "查询订单列表")
	@PostMapping( value = "/pay/query/batch" )
	@ParamVerify
	public R payOrderQueryBatch(@RequestBody PayOrdQryBatchReqDto req) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(req));
		return payOrderManager.payOrderQueryBatch(req);
	}

	/**
	 * 用户订单列表查询
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "用户订单列表查询", notes = "用户订单列表查询")
	@PostMapping( value = "/cust/list/query" )
	@ParamVerify
	public R custOrderListQuery(@RequestBody QueryReqDto req) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(req));
		return payOrderManager.custOrderListQuery(req);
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
	public R payAdjustCreate(@RequestBody AdjustCreateReqDto req) {
		log.info("创建订单调整表请求参数:{}", JSON.toJSON(req));
		return payOrderManager.payAdjustCreate(req);
	}

	/**
	 * 更新订单调整流水表
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "更新订单调整流水表", notes = "更新订单调整流水表")
	@PostMapping( value = "/adjust/update" )
	@ParamVerify
	public R updateAdjustById(@RequestBody AdjustUpdateReqDto req) {
		log.info("更新订单调整流水表请求参数:{}", JSON.toJSON(req));
		return payOrderManager.updateAdjust(req);
	}

	/**
	 * 根据调整流水号查调整流水表
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据调整流水号查调整流水表", notes = "根据调整流水号查调整流水表")
	@PostMapping( value = "/query/adjust/mk" )
	@ParamVerify
	public R<List<OrderLogAdjust>> getByAdjustMkList(@RequestParam("adjustMktId") String adjustMktId) {
		log.info("根据订单号主动查询支付结果:{}", JSON.toJSON(adjustMktId));
		return R.ok(orderLogAdjustService.getByAdjustMktIdList(adjustMktId));
	}

	/**
	 * 创建订单支付通道流水表
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "创建订单支付通道流水表", notes = "创建订单支付通道流水表")
	@PostMapping( value = "/gallery/create" )
	@ParamVerify
	public R galleryCreate(@RequestBody GalleryCreateReqDto req) {
		log.info("创建订单支付通道流水表请求参数:{}", JSON.toJSON(req));
		return payOrderManager.galleryCreate(req);
	}

	/**
	 * 更新订单支付通道流水表
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "更新支付订单流水表", notes = "更新支付订单流水表")
	@PostMapping( value = "/gallery/update" )
	@ParamVerify
	public R galleryLogUpdate(@RequestBody GalleryLogUpdateReqDto req) {
		log.info("更新订单支付通道流水表请求参数:{}", JSON.toJSON(req));
		return payOrderManager.galleryLogUpdate(req);
	}
	/**
	 * 查询订单支付通道流水表
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询支付订单流水表", notes = "查询支付订单流水表")
	@PostMapping( value = "/gallery/query" )
	@ParamVerify
	public R galleryLogQuery(@RequestBody GalleryLogQueryReqDto req) {
		log.info("查询支付订单流水表请求参数:{}", JSON.toJSON(req));
		return payOrderManager.galleryLogQuery(req);
	}
	/**
	 * 支付结果通知
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付结果通知", notes = "支付结果通知")
	@PostMapping( value = "/pay/result/notify" )
	@ParamVerify
	public R payResultnNotify(@RequestBody PayResultnNotifyReqDto req) {
		log.info("支付结果通知请求参数:{}", JSON.toJSON(req));
		return payNotifyManager.payResultnNotify(req);
	}

	/**
	 * 支付结果查询
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付结果查询", notes = "支付结果查询")
	@PostMapping( value = "/pay/result/query" )
	public void payResultQuery() {
		log.info("支付结果查询开始：");
		querySchedule.payResultQuery();
	}

	/**
	 * 对账支付订单查询
	 * @param pageQueryRecon
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "对账支付订单查询", notes = "对账支付订单查询")
	@PostMapping( value = "/pay/recon/page/query" )
	public R<List<OrderLogPay>> payOrderPageQuery(@RequestBody OrderReconQueryReqDto pageQueryRecon) {
		log.info("对账支付订单查询请求参数:{}", JSON.toJSON(pageQueryRecon));
		return R.ok(orderLogPayService.pageQueryRecon(pageQueryRecon));
	}

	/**
	 * 通过还款计划查询员订单信息
	 * @param repayPlanId
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "通过还款计划查询员订单信息", notes = "通过还款计划查询员订单信息")
	@PostMapping( value = "/pay/query/repay/plan" )
	public R<OrderLogPay> payOrderQueryByPlanId(@RequestBody String repayPlanId) {
		log.info("对账支付订单查询请求参数:{}", repayPlanId);
		return R.ok(orderLogPayService.payOrderQueryByPlanId(repayPlanId));
	}


	/**
	 * 静态码支付订单查询--校验订单是否有重复
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付订单查询--校验订单是否有重复", notes = "支付订单查询--校验订单是否有重复")
	@PostMapping( value = "/pay/static/query" )
	@ParamVerify
	public R payStaticOrderQuery(@RequestBody PayStaticOrderQueryReqDto req) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(req));
		return payStaticOrderManager.payStaticOrderQuery(req);
	}

	/**
	 * 静态码支付订单创建
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "静态码支付订单创建", notes = "静态码支付订单创建")
	@PostMapping( value = "/pay/static/create" )
	@ParamVerify
	public R payStaticOrderUpdate(@RequestBody PayStaticOrderCreateReqDto req) {
		log.info("支付订单创建请求参数:{}", JSON.toJSON(req));
		return payStaticOrderManager.payStaticOrderCreate(req);
	}


	/**
	 * 支付订单查询
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付订单查询", notes = "支付订单查询")
	@PostMapping( value = "/pay/static/query/info" )
	@ParamVerify
	public R payStaticOrderQueryInfo(@RequestBody PayStaticOrderQueryReqDto req) {
		log.info("支付订单查询请求参数:{}", JSON.toJSON(req));
		return payStaticOrderManager.payStaticOrderQueryInfo(req);
	}

	/**
	 * 根据订单号主动查询支付结果
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据订单号主动查询支付结果", notes = "根据订单号主动查询支付结果")
	@PostMapping( value = "/query/pay/result" )
	@ParamVerify
	public R queryPayResult(@RequestParam("orderId") String orderId) {
		log.info("根据订单号主动查询支付结果:{}", JSON.toJSON(orderId));
		return queryPayResultManager.queryPayResult(orderId);
	}

	/**
	 * 根据订单号查询已调整的营调整流水
	 */
	@Inner(value = false)
	@ApiOperation(value = "根据订单号查询已调整的营调整流水", notes = "根据订单号查询已调整的营调整流水")
	@PostMapping( value = "/query/mkt/result" )
	@ParamVerify
	public R<List<OrderLogAdjust>> queryByOrderId(@RequestParam("orderId") String orderId) {
		log.info("根据订单号主动查询支付结果:{}", JSON.toJSON(orderId));
		return R.ok(orderLogAdjustService.queryByOrderId(orderId));
	}

	/**
	 * 支付结果结果通知
	 * @param orderLogPay
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "支付结果结果通知", notes = "支付结果结果通知")
	@PostMapping( value = "/pay/notice" )
	@ParamVerify
	public R refundResultNotify(@RequestBody OrderLogPay orderLogPay) {
		log.info("退款结果通知请求参数:{}", JSON.toJSON(orderLogPay));
		return payOrderMessage.sendToMessageNotify(orderLogPay);
	}

	/**
	 *	查询还款订单列表
	 * @param orderId
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询还款订单列表", notes = "查询还款订单列表")
	@PostMapping( value = "/repay/query/list" )
	@ParamVerify
	public R queryRepayList(@RequestParam("orderId") String orderId) {
		log.info("查询还款订单列表:{}", JSON.toJSON(orderId));
		return orderLogRePayService.queryRepayList(orderId);
	}

	/**
	 * 关闭订单的营销调整状态
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "关闭订单的营销调整状态", notes = "关闭订单的营销调整状态")
	@PostMapping( value = "/adjust/close" )
	@ParamVerify
	public R orderAdjustClose(@RequestBody OrderLogPay req) {
		log.info("更新支付订单流水表请求参数:{}", JSON.toJSON(req));
		return payNotifyManager.updateAdjustOrder(req);
	}
}
