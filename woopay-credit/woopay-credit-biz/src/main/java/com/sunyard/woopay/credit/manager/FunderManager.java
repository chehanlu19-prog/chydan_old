package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CustInComeRespDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description:资方
 * @Auther: ali.lv
 * @create: 2021/12/09
 */
@Slf4j
@Service
@AllArgsConstructor
public class FunderManager {

	private final CrIouInfoService crIouInfoService;

	private final CrRepaymentPlanService crRepaymentPlanService;

	@Autowired
	private final CreditQuotaManager creditQuotaManager;

	/**
	 * 客户进件
	 * @return
	 */
	public CustInComeRespDto customerIncome(CustomerInCome req){
		try {
			//参数校验
			req.validateParam();
			//todo 资方
			CustInComeRespDto custInComeRespDto = new CustInComeRespDto();
			custInComeRespDto.setDefaultQuota("2000.00");
			custInComeRespDto.setResult("S");
			custInComeRespDto.setResultMsg("成功");
			return custInComeRespDto;
		} catch (Exception e) {
			log.info("用户进件失败",e);
			return null;
		}
	}

	/**
	 * 客户借款申请
	 * @param reqDto
	 * @return
	 */
	public R makeLoan(CustBorrowApplyReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();
			CustBorrowApply custBorrowApply = new CustBorrowApply();
			BeanUtils.copyProperties(reqDto,custBorrowApply);
			String deviceInfo = reqDto.getDevcInfo();
			if(null != deviceInfo){
				AntifraudDataDto antifraudDataDto = JSONUtil.toBean(deviceInfo,AntifraudDataDto.class);
				custBorrowApply.setDevcInfo(antifraudDataDto);
			}
			//todo 对接资方

			ResultRespDto resultRespDto = new ResultRespDto();
			resultRespDto.setResult("S");
			resultRespDto.setResultMsg("成功");
			if("F".equals(resultRespDto.getResult())){
				return R.failed("客户借款申请失败");
			}
			//冻结额度
			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setCustomerId(reqDto.getCustomerId());
			quotaChangeReqDto.setMerchantId(reqDto.getMerchantId());
			quotaChangeReqDto.setChangeType("00");
			quotaChangeReqDto.setChangeAmout(new BigDecimal(reqDto.getBorrowAmt()));
			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				return R.failed("客户借款申请成功后冻结额度失败");
			}
			return R.ok();
		} catch (Exception e) {
			log.info("向资方申请放款异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 放款通知
	 * @param reqDto
	 * @return
	 */
	public R loanNotify(CustLoanNotifyReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();
			//根据支付订单编号查询借据号
			QueryWrapper iouWrapper = new QueryWrapper();
			iouWrapper.eq("pay_order_id",reqDto.getOrderId());
			CrIouInfo crIouInfo = crIouInfoService.getOne(iouWrapper);
			if(null == crIouInfo){
				return R.failed("未查询到借据信息");
			}
			//扣除额度
			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setCustomerId(crIouInfo.getCustomerId());
			quotaChangeReqDto.setMerchantId(crIouInfo.getMerchantId());
			quotaChangeReqDto.setChangeType("02");
			quotaChangeReqDto.setChangeAmout(new BigDecimal(reqDto.getLoanAmt()));
			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				return R.failed("放款通知扣除额度失败");
			}
			//放款成功 更新借据信息 -已放款
			CrIouInfo updateCrIouInfo = new CrIouInfo();
			updateCrIouInfo.setBillStatus("2");
			updateCrIouInfo.setUpdatedTime(LocalDateTime.now());
			crIouInfoService.updateIouInfo(updateCrIouInfo,reqDto.getOrderId());

			CustLoanNotify custLoanNotify = new CustLoanNotify();
			BeanUtils.copyProperties(reqDto,custLoanNotify);
			custLoanNotify.setCustomerId(crIouInfo.getCustomerId());
			custLoanNotify.setMerchantId(crIouInfo.getMerchantId());
			custLoanNotify.setTransTime(DateUtils.format(new Date(),"yyyy-MM-dd HH:mm:ss"));
			//根据借据号查询还款计划列表
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("iou_id",crIouInfo.getIouId());
			List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(wrapper);
			if(crRepaymentPlanList.size() <= 0 ){
				return R.failed("未查询到还款计划");
			}
			List<RepayPlanListDto> repayPlanList = new ArrayList<>();
			for(CrRepaymentPlan list:crRepaymentPlanList){
				RepayPlanListDto repayPlanListDto = new RepayPlanListDto();
				BeanUtils.copyProperties(list,repayPlanListDto);
				repayPlanList.add(repayPlanListDto);
			}
			custLoanNotify.setRepayPlanList(repayPlanList);
			//todo 对接资方

			ResultRespDto resultRespDto = new ResultRespDto();
			resultRespDto.setResult("S");
			resultRespDto.setResultMsg("成功");
			if("F".equals(resultRespDto.getResult())){
				return R.failed("放款通知资方失败");
			}
			return R.ok();
		} catch (Exception e) {
			log.info("放款通知异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 退款通知
	 * @param reqDto
	 * @return
	 */
	public R refundNotify(RefundNotifyReqDto reqDto){
		try {
            //参数校验
			reqDto.validateParam();
			//根据支付订单编号查询借据号
			QueryWrapper iouWrapper = new QueryWrapper();
			iouWrapper.eq("pay_order_id",reqDto.getOrderId());
			CrIouInfo crIouInfo = crIouInfoService.getOne(iouWrapper);
			if(null == crIouInfo){
				return R.failed("未查询到借据信息");
			}
			//恢复额度
			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setCustomerId(crIouInfo.getCustomerId());
			quotaChangeReqDto.setMerchantId(crIouInfo.getMerchantId());
			quotaChangeReqDto.setChangeType("03");
			quotaChangeReqDto.setChangeAmout(new BigDecimal(reqDto.getRefundAmt()));
			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				return R.failed("退款通知恢复额度失败");
			}
			//更新借据还款计划


			//商户退款通知
			MchRefundNotify mchRefundNotify = new MchRefundNotify();
			BeanUtils.copyProperties(crIouInfo,mchRefundNotify);
			BeanUtils.copyProperties(reqDto,mchRefundNotify);
			mchRefundNotify.setLoanAmt(String.valueOf(crIouInfo.getBorrowAmt()));
			mchRefundNotify.setTransTime(String.valueOf(crIouInfo.getLoanDate()));
			mchRefundNotify.setOverdueAmt(String.valueOf(crIouInfo.getOverdueTotalAmt()));
			//todo 资方

			//客户退款通知
			CustRefundNotify custRefundNotify = new CustRefundNotify();
			BeanUtils.copyProperties(reqDto,custRefundNotify);
			custRefundNotify.setCustomerId(crIouInfo.getCustomerId());
			//根据借据号查询还款计划列表
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("iou_id",crIouInfo.getIouId());
			List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(wrapper);
			if(crRepaymentPlanList.size() <= 0 ){
				return R.failed("未查询到还款计划");
			}
			List<CustRefundNotify.RepayPlanListDto> repayPlanList = new ArrayList<>();
			for(CrRepaymentPlan list:crRepaymentPlanList){
				if("2".equals(list.getRepayStatus())){
					CustRefundNotify.RepayPlanListDto repayPlanListDto = new CustRefundNotify.RepayPlanListDto();
					repayPlanListDto.setRepayPlanId(list.getRepayPlanId());
					repayPlanListDto.setGalleryOrderId(list.getGalleryId());
					repayPlanList.add(repayPlanListDto);
				}
			}
			//todo 资方

			return R.ok();
		} catch (Exception e) {
			log.info("商户退款通知异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 客户退款申请
	 * @param reqDto
	 * @return
	 */
	public R custRefundApply(CustRefundApplyReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();
			//根据支付订单编号查询借据号
			QueryWrapper iouWrapper = new QueryWrapper();
			iouWrapper.eq("pay_order_id",reqDto.getOrderId());
			CrIouInfo crIouInfo = crIouInfoService.getOne(iouWrapper);
			if(null == crIouInfo){
				return R.failed("未查询到借据信息");
			}

			CustRefundApply custRefundApply = new CustRefundApply();
			BeanUtils.copyProperties(reqDto,custRefundApply);
			custRefundApply.setCustomerId(crIouInfo.getCustomerId());
			//根据借据号查询还款计划列表
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("iou_id",crIouInfo.getIouId());
			List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(wrapper);
			if(crRepaymentPlanList.size() <= 0 ){
				return R.failed("未查询到还款计划");
			}
			List<CustRefundApply.RepayPlanListDto> repayPlanList = new ArrayList<>();
			for(CrRepaymentPlan list:crRepaymentPlanList){
				if("2".equals(list.getRepayStatus())){
					CustRefundApply.RepayPlanListDto repayPlanListDto = new CustRefundApply.RepayPlanListDto();
					repayPlanListDto.setRepayPlanId(list.getRepayPlanId());
					repayPlanList.add(repayPlanListDto);
				}
			}
			//todo 资方

			return R.ok();
		} catch (Exception e) {
			log.info("客户退款申请异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}


	/**
	 * 商户进件
	 * @return
	 */
	public R merchantIncome(MerchantIncomeReqDto req){
		try {
			//参数校验
			req.validateParam();

			return R.ok();
		} catch (Exception e) {
			log.info("商户进件失败",e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 客户还款
	 * @return
	 */
	public R custRepaymentNotify(CustRepaymentNotifyReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();

			return R.ok();
		} catch (Exception e) {
			log.info("客户还款通知异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}
}
