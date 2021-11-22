//package com.sunyard.woopay.service.order.controller;
//
//import cn.hutool.core.util.ArrayUtil;
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.sunyard.woopay.common.core.dto.ResponseDto;
//import com.sunyard.woopay.common.core.exception.PayOrderBizException;
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.log.annotation.SysLog;
//import com.sunyard.woopay.common.security.annotation.Inner;
//import com.sunyard.woopay.service.order.dto.*;
//import com.sunyard.woopay.service.order.manager.OrderManager;
//import com.sunyard.woopay.service.order.po.OrdLog;
//import com.sunyard.woopay.service.order.service.OrdLogService;
//import io.swagger.annotations.ApiOperation;
//import lombok.AllArgsConstructor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
///**
// * @Description 订单服务
// * @Author : diao.w
// * @Date : 2021/1/25 14:53
// * @Version : 1.0
// */
//@AllArgsConstructor
//@RequestMapping("/ordLog")
//@RestController
//public class OrderLogController {
//
//	@Autowired
//	private OrdLogService ordLogService;
//
//	@Autowired
//	private OrderManager ordLogManager;
//
//
//	/**
//	 * 普通支付订单创建
//	 * @param publicOrderDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/create.do")
//	public ResponseDto<PayOrderRespDto> create(@RequestBody PublicOrderDto publicOrderDto) {
//		try{
//			PayOrderRespDto payOrderRespDto = ordLogManager.create(publicOrderDto);
//			return ResponseDto.successResp(payOrderRespDto);
//		}catch (PayOrderBizException e){
//			return ResponseDto.failureResp(e.getCode(),e.getMsg());
//		}
//	}
//
//
//	/**
//	 * 合单支付订单创建
//	 * @param mergeOrderContentDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@PostMapping (value ="/merge/create.do")
//	public ResponseDto<PayOrderRespDto> createMergeOrder(@RequestBody MergeOrderContentDto mergeOrderContentDto) {
//		try{
//			PayOrderRespDto payOrderRespDto = ordLogManager.createMergeOrder(mergeOrderContentDto);
//			return ResponseDto.successResp(payOrderRespDto);
//		}catch (PayOrderBizException e){
//			return ResponseDto.failureResp(e.getCode(),e.getMsg());
//		}
//	}
//
//
//
//	/**
//	 * 分页查询
//	 * @param page 分页对象
//	 * @param ordLogDto 订单交易主表流水
//	 * @return
//	 */
//	@ApiOperation(value = "分页查询", notes = "分页查询")
//	@GetMapping("/page" )
//	@PreAuthorize("@pms.hasPermission('order_ordlog_view')" )
//	public R getOrdLogPage(Page page, ZOrdLogDto ordLogDto) {
//		QueryWrapper queryWrapper = new QueryWrapper();
//		queryWrapper.eq(ordLogDto.getId()!=null,"id",ordLogDto.getId())
//				.eq(ordLogDto.getReqOrdId()!=null,"req_ord_id",ordLogDto.getReqOrdId())
//				.eq(ordLogDto.getBizSysId()!=null,"biz_sys_id",ordLogDto.getBizSysId())
//				.eq(ordLogDto.getPayOrdId()!=null,"pay_ord_id",ordLogDto.getPayOrdId())
//				.eq(ordLogDto.getTxnStatus()!=null,"txn_status",ordLogDto.getTxnStatus()).orderByDesc("id");
//		if(ArrayUtil.isNotEmpty(ordLogDto.getCrtDate())){
//			queryWrapper.between("crt_time",ordLogDto.getCrtTime()[0],ordLogDto.getCrtTime()[1]);
//		}
//		return R.ok(ordLogService.listAll(page, queryWrapper));
//	}
//
//	/**
//	 * 通过id删除商户订单流水表
//	 * @param id id
//	 * @return R
//	 */
//	@ApiOperation(value = "通过id删除订单交易主表流水表", notes = "通过id删除订单交易主表流水表")
//	@SysLog("通过id删除订单交易主表流水表" )
//	@DeleteMapping("/{id}" )
//	@PreAuthorize("@pms.hasPermission('order_ordlog_del')" )
//	public R removeById(@PathVariable String id) {
//		return R.ok(ordLogService.removeById(id));
//	}
//	/**
//	 * 根据请求订单号查询订单信息
//	 * @param reqOrdId
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/findOneByReq.do")
//	public ResponseDto<OrdLog> findOneByReq(@RequestParam(value = "bizSysId") String bizSysId,@RequestParam(value = "reqOrdId") String reqOrdId) {
//		return ordLogService.findOrderByReqOrderId(bizSysId,reqOrdId);
//	}
//
//
//	/**
//	 * 收银台初始化
//	 * @param cashierReq
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/init.do")
//	public ResponseDto<CashierResp> init(@RequestBody CashierReq cashierReq){
//		return ordLogService.init(cashierReq);
//	}
//
//
//	/**
//	 * 根据请求订单号或支付订单号查询主订单信息
//	 * @param bizSysId
//	 * @param reqOrdId
//	 * @param payOrdId
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/selectOrdLog.do")
//	ResponseDto<OrdLog> selectOrdLog(@RequestParam(name = "bizSysId", required=false)String bizSysId,
//									 @RequestParam(name = "reqOrdId", required=false)String reqOrdId,
//									 @RequestParam(name = "payOrdId", required=false)String payOrdId){
//		return ResponseDto.successResp(ordLogService.selectOrdLog(bizSysId,reqOrdId,payOrdId));
//	}
//
//	/**
//	 * 更新订单信息
//	 * @param ordLog
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/updateOrder.do")
//	ResponseDto updateOrder(@RequestBody OrdLog ordLog){
//		return ResponseDto.successResp(ordLogService.updateById(ordLog));
//	}
//
//	/**
//	 * 处理支付结果订单状态
//	 * @param orderStatusDealDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@PostMapping("/dealPayResultStatus.do")
//	ResponseDto dealPayResultStatus(@RequestBody OrderStatusDealDto orderStatusDealDto){
//		return ordLogManager.dealPayResultStatus(orderStatusDealDto);
//	}
//
//	/**
//	 * 查询支付订单基本信息
//	 * @param orderStatusDealDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/searchPublicOrders.do")
//	ResponseDto<AllOrderSDto> searchPublicOrders(@RequestBody OrderStatusDealDto orderStatusDealDto){
//		return ordLogManager.searchPublicOrders(orderStatusDealDto);
//	}
//
//	/**
//	 * 查询并更新所有已超时而未更新订单状态的订单
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/selectAndUpdateOverTimeOrders.do")
//	ResponseDto selectAndUpdateOverTimeOrders(){
//		return ordLogManager.selectAndUpdateOverTimeOrders();
//	}
//
//	/**
//	 * 计算并统计订单相关手续费
//	 * @param ordLog
//	 * @param costRate
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/dealOrdersFeeAmt.do")
//	ResponseDto dealOrdersFeeAmt(@RequestBody OrdLog ordLog, @RequestParam(value = "costRate")String costRate){
//		try {
//			return ResponseDto.successResp(ordLogManager.dealOrdersFeeAmt(ordLog,costRate));
//		}catch (Exception e){
//			return ResponseDto.failureResp("40001050",e.getMessage());
//		}
//	}
//
//	/**
//	 * 更新主订单信息
//	 * @param ordLog
//	 * @return
//	 */
//	@Inner(value = false)
//	@PostMapping("/updateOrderSendMessageFlag.do")
//	ResponseDto updateOrderSendMessageFlag(@RequestBody OrdLog ordLog){
//		return ResponseDto.successResp(ordLogService.updateOrderSendMessageFlag(ordLog));
//	}
//
//
//	/**
//	 * 查询指定状态的订单列表
//	 * @param status
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/selectOrdLogsByTxnStatus.do")
//	ResponseDto<List<OrdLog>> selectOrdLogsByTxnStatus(@RequestParam("status") String status){
//		return ResponseDto.successResp(ordLogService.selectOrdLogsByTxnStatus(status));
//	}
//
//	/**
//	 * 更新商户订单中的记账状态
//	 * @param orderStatusDealDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/updateOrdersAcctStatus.do")
//	ResponseDto updateOrdersAcctStatus(@RequestBody OrderStatusDealDto orderStatusDealDto){
//		try {
//			return ResponseDto.successResp(ordLogManager.updateOrdersAcctStatus(orderStatusDealDto));
//		}catch (Exception e){
//			return ResponseDto.failureResp("40001051",e.getMessage());
//		}
//	}
//
//
//	/**
//	 * 根据渠道请求支付订单号查询主订单信息
//	 * @param chnReqPayOrdId
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/selectOrdLogByChnReqOrdId.do")
//	ResponseDto<OrdLog> selectOrdLogByChnReqOrdId(@RequestParam(value = "chnReqPayOrdId") String chnReqPayOrdId){
//		return ResponseDto.successResp(ordLogService.selectOrdLogByChnReqOrdId(chnReqPayOrdId));
//	}
//
//	/**
//	 * 更新对账结果
//	 * @param ordLogs
//	 * @return
//	 */
//	@ApiOperation(value = "更新对账结果", notes = "更新对账结果")
//	@Inner(value = false)
//	@PostMapping("/updateChkResult.do")
//	public R updateChkResult(@RequestBody List<OrdLog> ordLogs){
//		return ordLogService.updateChkResult(ordLogs);
//	}
//}
