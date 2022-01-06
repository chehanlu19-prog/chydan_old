package com.sunyard.woopay.credit.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.exception.CreditException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.enums.CreditError;
import com.sunyard.woopay.credit.manager.FunderManager;
import com.sunyard.woopay.credit.manager.NotifyManager;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}