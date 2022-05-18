package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustLoanNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.UpdatePaymentPlanReqDto;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @description:还款通知资方
 * @author: ali.lv
 * @create: 2022/4/11 10:58 上午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RepayNotifyFunderSchedule {

	private final OrderLogPayService orderLogPayService;

	private final OrderLogSplitService orderLogSplitService;

	private final OrderLogGalleryService orderLogGalleryService;

	@Autowired
	private PayLoanSchedule payLoanSchedule;

	@Autowired
	private IntoFeign intoFeign;

	/**
	 * 还款通知资方
	 * 1.还款订单&&支付成功&&放款通知资方成功&&未还款通知
	 */
	@XxlJob("repayNotifyFunder")
	public void repayNotifyFunder(){
		try{
			log.info("还款通知资方开始");
			QueryWrapper repayWq = new QueryWrapper();
			repayWq.in("order_status",OrderStatusEnum.PAY_SUCCESS.getCode(),OrderStatusEnum.REFUNDING.getCode());
			repayWq.eq("biz_type", BizTypeEnum.REPAY.getCode());
			repayWq.eq("repay_notify_status", RepayNotifyStatusEnum.NO_NOTIFY.getCode());
			repayWq.eq("reserve1",RepaymentPlanUpdateFlagEnum.SUCCESS.getCode());
			List<OrderLogPay> orderList = orderLogPayService.list(repayWq);
			if(orderList.isEmpty()){
				log.info("未查询可以进行还款通知的订单");
				return;
			}
			//还款通知资方实体类
			UpdatePaymentPlanReqDto updatePaymentPlanReqDto = new UpdatePaymentPlanReqDto();
			List<UpdatePaymentPlanReqDto.RepayPlanList> repayPlanList = new ArrayList<>();

			//还款通知成功List
			List<OrderLogPay> repaySuccList = new ArrayList<>();

			//执行还款通知资方
			for(OrderLogPay ordPay:orderList){
				//查询源支付订单
				OrderLogPay orilogPay = orderLogPayService.getById(ordPay.getRepayOriOrderId());
				if(null == orilogPay){
					log.error("查询源支付订单失败");
					continue;
				}

				//通过支付流水表查询分账流水表
				QueryWrapper splitQuery = new QueryWrapper();
				splitQuery.eq("order_id",ordPay.getOrderId());
				splitQuery.eq("split_type", SplitTypeEnum.FUN_LEND.getCode());
				OrderLogSplit splitLog = orderLogSplitService.getOne(splitQuery);
				if(null != splitLog){
					log.info("查询源还款订单的资方分账流水失败");
					continue;
				}

				if(!FunderPayStatusEnum.NOTIFY_SUCCESS.getCode().equals(orilogPay.getFunderPayStatus())){
					if(FunderPayStatusEnum.NOTIFY_FAILD.getCode().equals(orilogPay.getFunderPayStatus())){
						log.info("放款通知资方");
						CustLoanNotifyReqDto reqDto = payLoanSchedule.loanNotifyReqDto(orilogPay, splitLog);
						log.info("调信贷中心发起放款服务入参：【{}】",reqDto);
						R loanResult =intoFeign.loanNotify(reqDto, SecurityConstants.FROM_IN);
						log.info("调信贷中心发起放款服务出参：【{}】",loanResult);
						if(!loanResult.isSuccess()){
							continue;
						}
						//更新支付订单表的订单状态为：已通知
						orderLogPayService.updateFunderPayStatus(orilogPay,FunderPayStatusEnum.NOTIFY_SUCCESS.getCode());
					}else{
						log.info("资方还未放款,等待资方放款后通知资方还款");
						continue;
					}
				}
				//查询还款订单的通道流水号
				QueryWrapper galleryWq = new QueryWrapper();
				galleryWq.eq("order_id",ordPay.getPrntOrderId());
				galleryWq.eq("order_type",OrderTypeEnum.REPAY.getCode());
				OrderLogGallery logGallery = orderLogGalleryService.getOne(galleryWq);
				if(null == logGallery){
					log.error("查询{}还款订单的通道流水失败",ordPay.getOrderId());
					continue;
				}

				UpdatePaymentPlanReqDto.RepayPlanList repayPlan = new UpdatePaymentPlanReqDto.RepayPlanList();
				repayPlan.setRepayPlanId(ordPay.getRepayPlanId());
				repayPlan.setRepayAmt(String.valueOf(ordPay.getPayAmt()));
				repayPlan.setGalleryOrderId(logGallery.getGalleryOrderId());
				repayPlan.setRepayOrderId(ordPay.getOrderId());
				repayPlan.setTransTime(ordPay.getTradingDate()+ordPay.getTradingTime());
				repayPlanList.add(repayPlan);

				OrderLogPay repayNotify = new OrderLogPay();
				repayNotify.setOrderId(ordPay.getOrderId());
				repayNotify.setRepayNotifyStatus(RepayNotifyStatusEnum.NOTIFIED.getCode());
				repaySuccList.add(repayNotify);
			}
			updatePaymentPlanReqDto.setRepayPlanList(repayPlanList);
			log.info("客户还款通知信贷入参{}",updatePaymentPlanReqDto);
			R res = intoFeign.repayNotifyFunder(updatePaymentPlanReqDto,SecurityConstants.FROM_IN);
			if(res.isFail()){
				log.error("客户还款通知资方失败");
				return;
			}
			//更新订单客户还款通知状态
			orderLogPayService.updateBatchById(repaySuccList);
			log.info("客户还款通知完成");
		}catch (Exception e){
			log.info("客户还款通知资方异常"+e);
		}
	}
}
