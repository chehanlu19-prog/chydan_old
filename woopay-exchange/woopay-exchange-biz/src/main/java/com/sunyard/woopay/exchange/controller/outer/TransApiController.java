package com.sunyard.woopay.exchange.controller.outer;

import com.sunyard.woopay.common.core.constant.enums.RiskManageTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.TransTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.log.annotation.RiskLog;
import com.sunyard.woopay.common.security.annotation.ApiSign;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 14:14
 * @Version : 1.0
 */
@RequestMapping(value = "/trade/")
@RestController
public class TransApiController {

	@Autowired
	@Qualifier( value = "firstCreatePublicOrderService" )
	private AbstractCommonReqService firstCreatePublicOrderService;

	@Autowired
	@Qualifier( value = "wakeGeneralOrderService" )
	private AbstractCommonReqService wakeGeneralOrderService;

	@Autowired
	@Qualifier( value = "mergeCreateOrderService" )
	private AbstractCommonReqService mergeCreateOrderService;

	@Autowired
	@Qualifier( value = "wakeMergeOrderService" )
	private AbstractCommonReqService wakeMergeOrderService;

	@Autowired
	@Qualifier( value = "orderRefundService" )
	private AbstractCommonReqService orderRefundService;

	@Autowired
	@Qualifier( value = "orderCancelService" )
	private AbstractCommonReqService orderCancelService;

	@Autowired
	@Qualifier( value = "orderQueryService" )
	private AbstractCommonReqService orderQueryService;

	@Autowired
	@Qualifier( value = "refundOrderQueryService" )
	private AbstractCommonReqService refundOrderQueryService;

	@Autowired
	@Qualifier( value = "guaranteeService" )
	private AbstractCommonReqService guaranteeService;

	@Autowired
	@Qualifier( value = "withdrawalService" )
	private AbstractCommonReqService withdrawalService;

	@Autowired
	@Qualifier( value = "withdrawalQueryService" )
	private AbstractCommonReqService withdrawalQueryService;

	@Autowired
	@Qualifier( value = "billDownloadService" )
	private AbstractCommonReqService billDownloadService;

	@Autowired
	@Qualifier( value = "balanceQueryService" )
	private AbstractCommonReqService balanceQueryService;

	/**
	 * 普通支付订单首次创建接口
	 *
	 * @return
	 */
	@RiskLog(riskType = RiskManageTypeEnum.BLACKLIST,transType = TransTypeEnum.GeneralPay,bizSysId = "bizSysId",userId = "payerId")
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "general/firstCreate" )
	public ApiRespDto < PayOrderRespDto > firstCreatePublicOrder( @RequestBody ApiReqDto <GeneralOrderReqDto>  reqDto ) {
		return firstCreatePublicOrderService.service( reqDto );
	}

	/**
	 * 普通支付订单唤醒接口
	 *
	 * @param reqDto
	 * @return
	 */
	@RiskLog(riskType = RiskManageTypeEnum.BLACKLIST,transType = TransTypeEnum.GeneralWake,bizSysId = "bizSysId",userId = "payerId")
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "general/wakeOrder" )
	public ApiRespDto < PayOrderRespDto > generalWakeOrder( @RequestBody ApiReqDto < GeneralOrderReqDto > reqDto ) {
		return wakeGeneralOrderService.service( reqDto );
	}


	/**
	 * 合单支付首次下单
	 * @param reqDto
	 * @return
	 */
	@RiskLog(riskType = RiskManageTypeEnum.BLACKLIST,transType = TransTypeEnum.MergePay,bizSysId = "bizSysId",userId = "payerId")
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "merge/firstCreate" )
	public ApiRespDto < PayOrderRespDto > firstCreateMergeOrder( @RequestBody ApiReqDto < MergeOrderReqDto > reqDto ) {
		return mergeCreateOrderService.service( reqDto );
	}

	/**
	 * 合单支付唤醒订单
	 * @param reqDto
	 * @return
	 */
	@RiskLog(riskType = RiskManageTypeEnum.BLACKLIST,transType = TransTypeEnum.MergeWake,userId = "payerId")
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "merge/wakeOrder" )
	public ApiRespDto < PayOrderRespDto > mergeWakeOrder( @RequestBody ApiReqDto < MergeOrderReqDto > reqDto ) {
		return wakeMergeOrderService.service( reqDto );
	}

	/**
	 * 订单退款接口
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "refund" )
	public ApiRespDto <OrderRefundRespDto > orderRefund(@RequestBody ApiReqDto <OrderRefundReqDto> reqDto ) {
		return orderRefundService.service( reqDto );
	}

	/**
	 * 订单撤销接口
	 * @param reqDto
	 * @return
	 */
//	@Inner(value = false)
//	@PostMapping( value = "cancel" )
//	public ApiRespDto <CancelOrderRespDto > orderCancel(@RequestBody ApiReqDto <CancelOrderReqDto> reqDto ) {
//		return orderCancelService.service( reqDto );
//	}

	/**
	 * 订单查询接口
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "query" )
	public ApiRespDto <OrderQueryRespDto> orderQuery(@RequestBody ApiReqDto <OrderQueryReqDto> reqDto ) {
		return orderQueryService.service( reqDto );
	}

	/**
	 * 退款订单查询接口
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "refund/query" )
	public ApiRespDto <RefundOrderQueryRespDto> refundOrderQuery(@RequestBody ApiReqDto <RefundOrderQueryReqDto> reqDto ) {
		return refundOrderQueryService.service( reqDto );
	}


	/**
	 * 担保交易确认接口
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "settle/confirm" )
	public ApiRespDto <GuaranteeRespDto > guaranteeConfirm(@RequestBody ApiReqDto <GuaranteeReqDto> reqDto ) {
		return guaranteeService.service( reqDto );
	}

	/**
	 * 订单退款接口--内控端
	 * @param reqDto
	 * @return
	 */
	@Inner(value = false)
	@PostMapping( value = "refundOrd" )
	public ApiRespDto <OrderRefundRespDto > orderRefundOrd(@RequestBody ApiReqDto <OrderRefundReqDto> reqDto ) {
		return orderRefundService.service( reqDto );
	}

	/**
	 * 二级商户提现接口
	 * @param reqDto
	 * @return
	 */
	@RiskLog(riskType = RiskManageTypeEnum.BLACKLIST,transType = TransTypeEnum.Withdrawal,userId = "bizUsrId")
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "withdrawal" )
	public ApiRespDto <WithdrawalRespDto > withdrawal(@RequestBody ApiReqDto <WithdrawalReqDto> reqDto ) {
		return withdrawalService.service( reqDto );
	}

	/**
	 * 二级商户提现查询接口
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "withdrawalQuery" )
	public ApiRespDto <WithdrawalQueryRespDto > withdrawalQuery(@RequestBody ApiReqDto <WithdrawalQueryReqDto> reqDto ) {
		return withdrawalQueryService.service( reqDto );
	}


	/**
	 * 对账单下载接口
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "bill/download" )
	public ApiRespDto<BillDownloadRespDto> downloadBill(@RequestBody ApiReqDto <BillDownloadReqDto> reqDto){
		return billDownloadService.service(reqDto);
	}


	/**
	 * 用户电子账簿查询
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping( value = "queryBalance" )
	public ApiRespDto <BalanceQueryRespDto> queryBalance(@RequestBody ApiReqDto <BalancelQueryReqDto>  reqDto ) {
		return balanceQueryService.service( reqDto );
	}













}
