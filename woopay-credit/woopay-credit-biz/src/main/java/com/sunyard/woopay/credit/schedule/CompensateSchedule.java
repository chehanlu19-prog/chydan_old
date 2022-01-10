package com.sunyard.woopay.credit.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.CreditRepayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RepayStatusEnum;
import com.sunyard.woopay.common.core.exception.CreditException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.enums.CreditError;
import com.sunyard.woopay.credit.manager.FunderManager;
import com.sunyard.woopay.credit.manager.NotifyManager;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @description:通知资方失败补偿类
 * @author: ali.lv
 * @create: 2021/12/19 4:21 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class CompensateSchedule {
	private final CrIouInfoService crIouInfoService;
	private final CrRepaymentPlanService crRepaymentPlanService;
	@Autowired
	private final FunderManager funderManager;
	@Autowired
	private final NotifyManager notifyManager;
	@Autowired
	private WoopayOrderFeign woopayOrderFeign;

	/**
	 * 放款通知资方失败 补偿
	 */
	@XxlJob("loadNotifyCptHandler")
	public void loadNotifyCpt(){
		try {
			log.info("放款通知资方失败补偿");
			//查询所有放款通知资方失败的借据
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("bill_status","3");
			List<CrIouInfo> crIouInfoList = crIouInfoService.list(wrapper);
			if(crIouInfoList.size() <= 0 ){
				log.info("无状态为放款通知资方失败的借据");
			}
			for(CrIouInfo iouInfoList:crIouInfoList){
				log.info("借据信息{}"+iouInfoList);
				//资方
				CustLoanNotify custLoanNotify = new CustLoanNotify();
				BeanUtils.copyProperties(iouInfoList,custLoanNotify);
				custLoanNotify.setOrderId(iouInfoList.getPayOrderNo());
				custLoanNotify.setTransTime(DateUtils.format(new Date(),"yyyyMMddHHmmss"));
				custLoanNotify.setLoanAmt(iouInfoList.getBorrowAmt().toString());
				//根据借据号查询借据还款计划
				QueryWrapper wrapperRepay = new QueryWrapper();
				wrapperRepay.eq("iou_id",iouInfoList.getIouId());
				List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(wrapperRepay);
				if(crRepaymentPlanList.size() <= 0 ){
					throw new CreditException(CreditError.NOT_FUND_REPAYMENT);
				}
				List<RepayPlanListDto> repayPlanList = new ArrayList<>();
				for(CrRepaymentPlan list:crRepaymentPlanList){
					BeanUtils.copyProperties(list,custLoanNotify);
					RepayPlanListDto repayPlanListDto = new RepayPlanListDto();
					BeanUtils.copyProperties(list,repayPlanListDto);
					repayPlanListDto.setBorrowDate(iouInfoList.getBorrowDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
					repayPlanListDto.setPlanRepayDate(list.getPlanRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
					repayPlanListDto.setPlanRepayAmt(String.valueOf(list.getPlanRepayAmt()));
					repayPlanListDto.setCurrentDay(String.valueOf(list.getCurrentDay()));
					repayPlanListDto.setOverdueDay(String.valueOf(list.getOverdueDay()));
					repayPlanListDto.setOverdueAmt(String.valueOf(list.getOverdueAmt()));
					if("2".equals(list.getRepayStatus())){
						repayPlanListDto.setActualRepayDate(list.getActualRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
						repayPlanListDto.setActualRepayAmt(list.getActualRepayAmt().toString());
					}
					repayPlanList.add(repayPlanListDto);
				}
				custLoanNotify.setGalleryOrderId(iouInfoList.getGalleryId());
				custLoanNotify.setRepayPlanList(repayPlanList);
				log.info("放款通知资方入参：{}",custLoanNotify);
				FunderInterDto funderInterDto = new FunderInterDto();
				funderInterDto.setCustLoanNotify(custLoanNotify);
				ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
				if("S".equals(resultRespDto.getResult())){
					notifyManager.updateCrIouInfo(iouInfoList.getPayOrderNo(),"2",iouInfoList.getGalleryId());
					log.info("放款通知通知资方失败补偿成功");
				}
			}
		} catch (Exception e) {
			log.info("放款通知通知资方失败补偿", e);
			throw new CreditException("",e.getMessage());
		}
	}

	/**
	 * 客户退款通知资方失败 补偿
	 */
	@XxlJob("custRefundNotifyCptHandler")
	public void custRefundNotifyCpt(){
		try {
			log.info("客户退款通知资方失败补偿");
			//查询借据状态为客户退款成功，通知资方失败
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("bill_status","10");
			List<CrIouInfo> crIouInfoList = crIouInfoService.list(wrapper);
			if(crIouInfoList.size() <= 0 ){
				log.info("无状态为客户退款成功，通知资方失败的借据");
				return;
			}
			for(CrIouInfo list:crIouInfoList){
				//根据支付订单编号查询还款订单
				QueryWrapper orderWrapper = new QueryWrapper();
				orderWrapper.eq("pay_order_id",list.getPayOrderNo());
				List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(orderWrapper);
				if(crRepaymentPlanList.size()<=0){
					log.info("根据支付订单编号查询还款计划失败");
					continue;
				}
				CustRefundNotify custRefundNotify = new CustRefundNotify();
				custRefundNotify.setOrderId(list.getPayOrderNo());
				custRefundNotify.setCustomerId(list.getCustomerId());
				custRefundNotify.setRefundAmt(list.getRepayAmt().toString());
				List<CustRefundNotify.RepayPlanListDto> repayPlanList = new ArrayList<>();
				for(CrRepaymentPlan repayList:crRepaymentPlanList){
					if(null != repayList.getActualRepayAmt()){
						CustRefundNotify.RepayPlanListDto repayPlanListDto = new CustRefundNotify.RepayPlanListDto();
						repayPlanListDto.setRepayPlanId(repayList.getRepayPlanId());
						repayPlanListDto.setGalleryOrderId(repayList.getGalleryOrderId());
						repayPlanList.add(repayPlanListDto);
					}
				}
				custRefundNotify.setRepayPlanList(repayPlanList);
				log.info("客户退款通知资方入参：{}",custRefundNotify);
				FunderInterDto funderInterDto = new FunderInterDto();
				funderInterDto.setCustRefundNotify(custRefundNotify);
				ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
				log.info("客户退款通知资方出参：{}",resultRespDto);
				if("S".equals(resultRespDto.getResult())){
					//更新该订单下所有借据状态为为-已退款，通知资方成功
					notifyManager.updateCrIouInfo(list.getPayOrderNo(),"9","");
					log.info("客户退款通知资方失败补偿完成");
				}
			}
		} catch (Exception e) {
			log.info("客户退款通知资方失败补偿异常", e);
			throw new CreditException("",e.getMessage());
		}
	}

	/**
	 * 商户退款通知资方失败 补偿
	 */
	@XxlJob("mchRefundNotifyCptHandler")
	public void mchRefundNotifyCpt(){
		try {
			log.info("商户退款通知资方失败补偿");
			//查询借据状态为商户退款成功，通知资方失败
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("bill_status","8");
			List<CrIouInfo> crIouInfoList = crIouInfoService.list(wrapper);
			if(crIouInfoList.size() <= 0 ){
				log.info("无状态为商户退款成功，通知资方失败的借据");
				return;
			}
			for(CrIouInfo list:crIouInfoList){
				MchRefundNotifyReqDto mchRefundNotifyReqDto = new MchRefundNotifyReqDto();
				mchRefundNotifyReqDto.setOrderId(list.getPayOrderNo());
				mchRefundNotifyReqDto.setGalleryOrderId(list.getGalleryId());
				mchRefundNotifyReqDto.setRefundAmt(list.getBorrowAmt().toString());
				notifyManager.mchRefundNotifyFunder(list,mchRefundNotifyReqDto);
			}
			log.info("商户退款通知资方失败补偿完成");
		} catch (Exception e) {
			log.info("商户退款通知资方失败补偿异常", e);
			throw new CreditException("",e.getMessage());
		}
	}

	/**
	 * 还款通知资方补偿
	 */
	@XxlJob("repaymentNotifyCptHandler")
	public void repaymentNotifyCpt(){
		try {
			log.info("客户还款通知资方失败补偿");
			QueryWrapper orderWrapper = new QueryWrapper();
			orderWrapper.eq("repay_status","6");
			List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(orderWrapper);
			if(crRepaymentPlanList.size()<=0){
				log.info("无还款通知资方失败的还款计划");
			}
			for(CrRepaymentPlan repaymentPlan:crRepaymentPlanList){
				UpdatePaymentPlanReqDto  dto = new UpdatePaymentPlanReqDto();
				List<UpdatePaymentPlanReqDto.RepayPlanList> repayPlanLists = new ArrayList<>();
				UpdatePaymentPlanReqDto.RepayPlanList repayPlanList = new UpdatePaymentPlanReqDto.RepayPlanList();
				repayPlanList.setRepayPlanId(repaymentPlan.getRepayPlanId());
				repayPlanList.setRepayOrderId(repaymentPlan.getRepayOrderId());
				repayPlanList.setGalleryOrderId(repaymentPlan.getGalleryId());
				repayPlanList.setRepayAmt(repaymentPlan.getActualRepayAmt().toString());
				repayPlanLists.add(repayPlanList);
				dto.setRepayPlanList(repayPlanLists);
				notifyManager.repaymentNotify(dto);
			}
			log.info("客户还款通知资方失败补偿完成");
		} catch (Exception e) {
			log.info("客户还款通知资方失败补偿异常", e);
			throw new CreditException("",e.getMessage());
		}
	}


	/**
	 * 还款逾期费用自动跑批
	 * TODO 暂时不用计算逾期金额
	 */
	@XxlJob("caclOverDueAmtHandler")
	public void caclOverDueAmt(){
		try {
			log.info("还款逾期费用跑批");
			//根据当前时间与计划还款日期对比 计算出逾期时间
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.in("repay_status", CreditRepayStatusEnum.NO_REPAY.getCode(),CreditRepayStatusEnum.OVERDUE.getCode());
//			queryWrapper.le("DATE_FORMAT(PLAN_REPAY_DATE,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			List<CrRepaymentPlan> repaymentPlanList = crRepaymentPlanService.list(queryWrapper);
			for(CrRepaymentPlan repaymentPlan:repaymentPlanList){
				if(LocalDateTime.now().isAfter(repaymentPlan.getPlanRepayDate())){//当前时间>计划时间
					CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
					crRepaymentPlan.setRepayPlanId(repaymentPlan.getRepayPlanId());
					crRepaymentPlan.setRepayStatus(CreditRepayStatusEnum.OVERDUE.getCode());
					crRepaymentPlan.setOverdueDay(Integer.parseInt(String.valueOf(Duration.between(LocalDateTime.now(), repaymentPlan.getPlanRepayDate()).toDays())));
					crRepaymentPlan.setRepayRemingStartTime(LocalDateTime.now().plusDays(1));//还款提醒开始时间
					crRepaymentPlan.setUpdatedTime(LocalDateTime.now());
					crRepaymentPlanService.updateById(crRepaymentPlan);
					if(Duration.between(LocalDateTime.now(), repaymentPlan.getPlanRepayDate()).toDays()<=1){
						PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
						payOrderUpdateReqDto.setOrderId(repaymentPlan.getPayOrderId());
						payOrderUpdateReqDto.setRepayStatus(RepayStatusEnum.OVERDUE.getCode());
						//更新源订单表还款状态
						R orderResult = woopayOrderFeign.updateById(payOrderUpdateReqDto);
						if(orderResult.isFail()){
							log.error("还款成功后，更新订单信息失败！源订单号{}"+repaymentPlan.getPayOrderId());
						}
					}
				}
				if(Duration.between(LocalDateTime.now(), repaymentPlan.getPlanRepayDate()).toDays()<3){//距离逾期还有三天
					CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
					crRepaymentPlan.setRepayPlanId(repaymentPlan.getRepayPlanId());
					crRepaymentPlan.setRepayRemingStartTime(LocalDateTime.now().plusDays(1));//还款提醒开始时间
					crRepaymentPlan.setUpdatedTime(LocalDateTime.now());
					crRepaymentPlanService.updateById(crRepaymentPlan);
				}
			}
		} catch (Exception e) {
			log.error("还款逾期费用自动跑批异常");
		}
	}
}