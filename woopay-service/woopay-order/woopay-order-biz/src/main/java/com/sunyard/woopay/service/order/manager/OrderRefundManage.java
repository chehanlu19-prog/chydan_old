package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.dto.req.OrderRefundCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundCreateRespDto;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description: 订单退款
 * @author: ali.lv
 * @create: 2021/11/30 9:44 上午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class OrderRefundManage {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	private final OrderLogPayService orderLogPayService;

	private final OrderLogRefundService orderLogRefundService;

	/**
	 * 退款订单创建
	 * TODO 退款不成功就重复发起，直到成功
	 * @param reqDto
	 * @return
	 */
	public R orderRefundCreate(OrderRefundCreateReqDto reqDto) {
		try {
			//如果传过来没有源订单号，只有源外部订单号，那就要根据源外部订单号查询源订单号
			if(StringUtils.isEmpty(reqDto.getOrderId())&&StringUtils.isEmpty(reqDto.getOutOrderId())){
				return  R.failed("订单号和外部订单号不能同时为空！");
			}
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(reqDto.getOrderId(),reqDto.getOutOrderId());
			if(orderLogPay==null){
				return  R.failed("未查询到订单信息！");
			}
			//退款订单流水表
			OrderLogRefund orderLogRefund = new OrderLogRefund();
			BeanUtils.copyProperties(reqDto, orderLogRefund);
			BeanUtils.copyProperties(orderLogPay, orderLogRefund);
			String orderId = sequence.nextNo();
			orderLogRefund.setOrderId(orderId);//订单编号
			if(StringUtils.isEmpty(reqDto.getOrderId())){
				orderLogRefund.setRefundOriOrderId(orderLogPay.getPrntOrderId());//退款源订单编号
			}else{
				orderLogRefund.setRefundOriOrderId(reqDto.getOrderId());//退款源订单编号
			}
			orderLogRefund.setOutOrderId(reqDto.getOutRfndOrdId());//外部订单号
			orderLogRefund.setReqTime(LocalDateTime.now());//请求时间
			orderLogRefund.setOrderShRefundAmt(orderLogPay.getPayAmt());//订单应退金额 -订单实付金额
			orderLogRefund.setOrderStatus("00");//订单状态 -已受理
			orderLogRefund.setCreatedTime(LocalDateTime.now());
			orderLogRefund.setDeletedFlag("N");
			orderLogRefundService.orderLogRefund(orderLogRefund);//创建退款流水表

			//TODO 去账户中心查询退款备付金账户余额，账户余额充足->退款,账户余额不足->等待备付金余额充足后退款
			OrderLogRefund updateOrderLogRefund = new OrderLogRefund();
			//TODO 根据商户id查询备付金账户余额
			BigDecimal refundProvision = BigDecimal.valueOf(90000.00);
			int flag = refundProvision.compareTo(orderLogPay.getOrderSumAmt());
			if(flag < 0 ){
				updateOrderLogRefund.setOrderId(orderId);
				updateOrderLogRefund.setOrderStatus("01");//订单状态 -退款中
				orderLogRefundService.updateOrderLogRefund(updateOrderLogRefund);
				return  R.failed("退款备付金账户余额不足，暂停退款！");
				//TODO 轮询退款备付金金额 等金额充足后再退款
			}
			//TODO 全款支付和分期支付退款逻辑不同
			//若订单总金额=订单实付金额 全额付
			int fullAmountFlag = (orderLogPay.getOrderSumAmt()).compareTo(orderLogPay.getPayAmt());
			if(fullAmountFlag == 0){
				//TODO 从备付金里退全款给客户
				return R.ok();
			}
			//TODO 查询借据表已经还款金额
			BigDecimal payAmt = BigDecimal.valueOf(1234.09);//已经还款金额 退给客户
			BigDecimal funderPayAmt = BigDecimal.valueOf(90.09);//资金方垫资金额 借款金额-还款金额
			BigDecimal platFeeAmt = orderLogPay.getPlatFeeAmt();//平台手续费
			BigDecimal mktAmt = BigDecimal.valueOf(12.00);//营销费


			updateOrderLogRefund.setOrderId(orderId);
			updateOrderLogRefund.setOrderStatus("2");//订单状态 -退款完成
			//订单退款返回参数
			OrderRefundCreateRespDto orderRefundCreateRespDto = new OrderRefundCreateRespDto();



			return R.ok();
		} catch (Exception e) {
			log.error("退款订单创建，发送请求失败！！！", e);
			return  R.failed();
		}
	}


	//TODO 当状态为退款中 轮询备付金账户金额，当备付金金额充足，发起退款


	/**
	 * 退款结果通知
	 * @param reqDto
	 * @return
	 */
	public R refundResultNotify(RefundResultNotifyReqDto reqDto){
		try {
			OrderLogRefund orderLogRefund = new OrderLogRefund();
			BeanUtils.copyProperties(reqDto, orderLogRefund);

			//TODO 退款成功调信贷中心更新还款计划


			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed();
		}
	}



}
