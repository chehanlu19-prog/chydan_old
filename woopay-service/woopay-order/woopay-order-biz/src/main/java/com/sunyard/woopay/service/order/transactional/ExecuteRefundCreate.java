package com.sunyard.woopay.service.order.transactional;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RepayStatusEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.dto.req.InvokeRefundReqDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2022/1/20
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecuteRefundCreate {
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;

	/**
	 * 创建子退款订单流水
	 * 首付退款子单 还款子单
	 */
	@Transactional(rollbackFor = {Exception.class})
	public OrderLogRefund executeRefundCreate(InvokeRefundReqDto reqDto, OrderLogPay ordPay) {
		try {
			//更新原支付订单及还款订单的状态为退款中
			orderLogPayService.updateOrderStatus(ordPay.getOrderId(), OrderStatusEnum.REFUNDING.getCode(),OrderStatusEnum.REFUNDING.getMsg());
			//生成退款主订单 订单应退总金额 = 订单实付金额
			OrderLogRefund mainRefund = createRefundDto(reqDto, ordPay, "", "");
			log.info("退款流水:{}", JSONUtil.toJsonStr(mainRefund));
			orderLogRefundService.saveInfo(mainRefund);
			// 生成退款子订单-支付单退款
			orderLogRefundService.saveInfo(createRefundDto(reqDto, ordPay, mainRefund.getRefundId(), "00"));
			//如果是 00 全款付 则不查还款订单信息
			if (BizTypeEnum.ALL.getCode().equals(ordPay.getBizType())) {
				return mainRefund;
			}
			//查询客户是否有还款订单
			RepaymentPlanReqDto reqDto1 = new RepaymentPlanReqDto();
			reqDto1.setCustomerId(ordPay.getCustomerId());
			reqDto1.setOrderId(ordPay.getOrderId());
			reqDto1.setRepayStatus(RepayStatusEnum.REPAY_SUCCESS.getCode());//查询已还款的状态
			log.info("查询还款计划入参{}:",reqDto1);
			ResponseDto result = intoFeign.repaymentPlanQueryInner(reqDto1);
			log.info("查询还款计划出参{}:",result);
			if (result.isFail()) {
				throw new OrderException("查询还款计划失败:"+ result.getMsg());
				//return R.failed("查询还款计划失败，失败原因：{}", result.getMsg());
			}
			PaymentPlanRespDto respDtos = ConvertUtils.convertData(result.getBizContent(), PaymentPlanRespDto.class);
			List<RepayPlanListRespDto> repayList = respDtos.getRepayPlanList();
			if (repayList == null || repayList.size() <= 0) {
				return mainRefund;
			}

			//计算还款总金额
			BigDecimal repayAmt = new BigDecimal(0.00);
			for (RepayPlanListRespDto repayDto : repayList) {
				//根据还款订单号查询支付订单表
				OrderLogPay repayLogPay = orderLogPayService.queryByOrderId(repayDto.getRepayOrderId(), "");
				if (repayLogPay == null) {
					throw new OrderException("未查询到还款订单信息!");
					//return R.failed("未查询到还款订单信息！");
				}
				if (!repayLogPay.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())) {
					throw new OrderException("原还款订单非支付完成的状态，不能退款！!");
					//return R.failed("原还款订单非支付完成的状态，不能退款！");
				}
				//更新原还款订单的状态为退款中
				orderLogPayService.updateOrderStatus(repayDto.getRepayOrderId(),OrderStatusEnum.REFUNDING.getCode(),OrderStatusEnum.REFUNDING.getMsg());
				// 生成退款子订单-还款单退款
				orderLogRefundService.saveInfo(createRefundDto(reqDto, repayLogPay, mainRefund.getRefundId(), "01"));
				repayAmt = repayAmt.add(repayDto.getActualRepayAmt());
			}
			if (repayAmt.compareTo(new BigDecimal(0.00)) > 0) {
				//更新退款订单主表的应退总金额
				OrderLogRefund repayRefund = new OrderLogRefund();
				repayRefund.setRefundId(mainRefund.getRefundId());
				repayRefund.setOrderShRefundAmt(mainRefund.getOrderShRefundAmt().add(repayAmt));
				orderLogRefundService.updateById(repayRefund);
				mainRefund.setOrderShRefundAmt(mainRefund.getOrderShRefundAmt().add(repayAmt));
			}
			return mainRefund;
		} catch (Exception e) {
			log.error("订单退款失败", e);
			throw new OrderException("订单退款失败:"+ e);
		}
	}

	/**
	 * 创建退款订单dto
	 *
	 * @param reqDto
	 * @param ordPay
	 * @param prntRefundId
	 * @param refundType
	 * @return
	 */
	public OrderLogRefund createRefundDto(InvokeRefundReqDto reqDto, OrderLogPay ordPay, String prntRefundId, String refundType) {
		log.info("生成退款流水的依据:{}", JSONUtil.toJsonStr(reqDto));
		//生成退款主订单
		OrderLogRefund refund = new OrderLogRefund();
		String id = sequence.nextNo();
		refund.setRefundId(id);
		if (StringUtils.equals("02", reqDto.getSource())) {
			refund.setOutRefundId(id);
		}
		BeanUtils.copyProperties(ordPay, refund);
		BeanUtils.copyProperties(reqDto, refund);
		refund.setRefundOriOrderId(ordPay.getOrderId());
		refund.setRefundType(refundType);
		refund.setStoreId(reqDto.getStoreId());
		refund.setStoreName(reqDto.getStoreName());
		if (StringUtils.isNotEmpty(prntRefundId)) {
			refund.setPrntRefundId(prntRefundId);
		} else {
			refund.setPrntRefundId(id);
		}
		refund.setRespCode("");
		refund.setRespMsg("");
		//订单应退总金额 = 订单实付金额
		refund.setOrderShRefundAmt(ordPay.getPayAmt());
		refund.setGalleryFeeAmt(ordPay.getGalleryFeeAmt());
		return refund;
	}


}
