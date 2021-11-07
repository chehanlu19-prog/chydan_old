package com.sunyard.woopay.exchange.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.exchange.dto.OrderRefundReqDto;
import com.sunyard.woopay.exchange.dto.OrderRefundRespDto;
import com.sunyard.woopay.exchange.dto.PayReqDto;
import com.sunyard.woopay.exchange.dto.PayRespDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @author wd
 * @program: woopay
 * @description: 核心feign服务
 * @date 2021-03-23 10:47:51
 * @Version 1.0
 */
@FeignClient(value = "woopay-exchange-biz")
public interface WoopayCoreFeign {
	/**
	 * 收银台发起支付
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/pay/OrderPay.do")
	ApiRespDto<PayRespDto> pay(@RequestBody PayReqDto reqDto);


	/**
	 * 订单退款
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/trade/refundOrd")
	ApiRespDto<OrderRefundRespDto> orderRefundOrd(@RequestBody ApiReqDto<OrderRefundReqDto> reqDto);



	/**
	 * 订单状态更新任务(定时更新超时的订单)
	 *
	 * @return
	 */
	@PostMapping( value = "/payCore/dealOverTimeOrders" )
	void dealOverTimeOrders(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 支付结果通知补偿任务
	 *
	 * @return
	 */
	@PostMapping( value = "/payCore/payResultTxnStautsFlush" )
	void payResultTxnStautsFlush(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 退款结果补偿任务
	 *
	 * @return
	 */
	@PostMapping( value = "/payCore/refundResultDeal" )
	void refundResultDeal(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 交易统计任务
	 *
	 * @return
	 */
	@PostMapping( value = "/payCore/dealTradeStatistics" )
	void dealTradeStatistics(@RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 二级商户提现统计
	 *
	 * @return
	 */
	@PostMapping( value = "/payCore/withdrawalStatistics" )
	void withdrawalStatistics(@RequestHeader(SecurityConstants.FROM) String from);




}
