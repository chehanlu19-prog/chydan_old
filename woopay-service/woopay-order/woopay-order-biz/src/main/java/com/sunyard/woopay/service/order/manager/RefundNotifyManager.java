package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RefundStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/11
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundNotifyManager {

	@Autowired
	private IntoFeign intoFeign;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;

	/**
	 * 退款结果通知
	 * 1.入参校验
	 * 2.更新退款订单流水表和退款支付通道流水表的订单状态
	 * 4.如果退款成功，则调信贷中心，额度恢复   TODO 退款失败接着退款直至成功
	 * 5.调信贷中心，更新还款计划
	 * 6.更新分账信息表 资方 营销 商户账户
	 * 7.调营销系统，营销退款回滚
	 * @param reqDto
	 * @return
	 */
	public R refundResultNotify(RefundResultNotifyReqDto reqDto){
		try {
			//TODO 1.根据退款查询接口返回参数
			//查询退款订单表
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("refund_id",reqDto.getRefundId());
			OrderLogRefund orderLogRefund =orderLogRefundService.getOne(queryWrapper);
			//更新退款订单状态
			orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), reqDto.getOrderStatus(), "");
			//
			if(reqDto.getOrderStatus().equals(RefundStatusEnum.REFUND_SUCCESS.getCode())){
				//更新主订单表的状态为-退款成功
				orderLogPayService.updateOrderStatus(orderLogRefund.getRefundOriOrderId(), OrderStatusEnum.REFUND_SUCCESS.getCode());
			}
		/*	//更新借据还款计划
			UpdatePaymentPlanReqDto updatePaymentPlanReqDto = new UpdatePaymentPlanReqDto();
			updatePaymentPlanReqDto.setOrderType(OrderTypeEnum.REPAY.getCode());//订单类型 -还款
			updatePaymentPlanReqDto.setOrderId(reqDto.getRefundId());//还款/退款订单编号
			updatePaymentPlanReqDto.setRepayDate(new Date());//日期
			R updateRepaymentPlan = intoFeign.repaymentPlanUpdate(updatePaymentPlanReqDto);
			if(updateRepaymentPlan.isFail()){
				return R.failed(RespCode.FAIL.value(), "更新借据还款计划失败");
			}*/

		/*	//TODO 恢复额度
			refundNotifyManager.recoverQuota(orderLogRefund,orderLogPay.getFunderPayAmt());*/
			//TODO 调营销系统 营销回退

			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed();
		}
	}

	/**
	 * 退款成功后恢复额度
	 * @return
	 */
	public void recoverQuota(OrderLogRefund orderLogRefund, BigDecimal amt){
		QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
		//根据源支付订单号查询信息
		quotaChangeReqDto.setMerchantId(orderLogRefund.getMerchantId());//商户编号
		quotaChangeReqDto.setCustomerId(orderLogRefund.getCustomerId());//客户编号
		quotaChangeReqDto.setChangeType("03");//变更类型 -恢复额度
		quotaChangeReqDto.setChangeAmout(amt);//变更金额
		R recoverQuota = intoFeign.quotaChange(quotaChangeReqDto);
		if(recoverQuota.isFail()){
			log.info("调信贷中心恢复额度服务失败，失败原因：【{}】",recoverQuota.getMsg());
		}
	}


}
