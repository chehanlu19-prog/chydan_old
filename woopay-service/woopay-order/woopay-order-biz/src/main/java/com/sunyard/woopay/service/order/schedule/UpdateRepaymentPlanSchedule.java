package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.RepaymentPlanUpdateFlagEnum;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.UpdatePaymentPlanReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 更新信贷中心借据及还款计划
 * @date 2022-01-19 16:02:32
 * @Version 1.0
 */
@Slf4j
@Service
@AllArgsConstructor
public class UpdateRepaymentPlanSchedule {

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private OrderLogPayService orderLogPayService;
	/**
	 * 更新信贷中心借据及还款计划
	 * @return
	 */
	@XxlJob("updateRepaymentPlanHandler")
	public void updateRepaymentPlan(){
		log.info("=========================》开始执行更新信贷中心借据及还款计划任务！");
		UpdatePaymentPlanReqDto updatePaymentPlanReqDto = new UpdatePaymentPlanReqDto();
		List<UpdatePaymentPlanReqDto.RepayPlanList> repayPlanList = new ArrayList<>();
		/**
		 * 查询支付成功或支付失败的订单中更新信贷中心借据及还款计划失败的订单
		 */
		List<OrderLogPay> orderLogPays = orderLogPayService.selectOrdersByReserve1(RepaymentPlanUpdateFlagEnum.FAIL.getCode());
		if(CollectionUtils.isEmpty(orderLogPays)){
			log.info("===========================>无需要补偿的还款订单！");
			return;
		}
		for( OrderLogPay orderLogPay : orderLogPays){
			UpdatePaymentPlanReqDto.RepayPlanList repayPlan = new UpdatePaymentPlanReqDto.RepayPlanList();
			repayPlan.setRepayPlanId(orderLogPay.getRepayPlanId());
			repayPlan.setRepayAmt(String.valueOf(orderLogPay.getPayAmt()));
			repayPlan.setGalleryOrderId(orderLogPay.getReserve2());
			repayPlan.setRepayOrderId(orderLogPay.getRepayOriOrderId());
			repayPlanList.add(repayPlan);
		}
		updatePaymentPlanReqDto.setRepayPlanList(repayPlanList);
		R res = intoFeign.repaymentPlanUpdate(updatePaymentPlanReqDto, SecurityConstants.FROM_IN);
		if(res.isSuccess()){
			//根据调信贷中心更新借据及还款计划结果更新其调信贷中心更新借据及还款计划结果标志
			orderLogPayService.updateRepaymentPlanUpdateFlag(orderLogPays,RepaymentPlanUpdateFlagEnum.SUCCESS.getCode(),null);
			log.info("===========================>调信贷中心更新借据及还款计划成功！");
		}else{
			log.error("===========================>调信贷中心更新借据及还款计划失败！");
		}
		log.info("=========================》更新信贷中心借据及还款计划任务结束！");
	}


}

