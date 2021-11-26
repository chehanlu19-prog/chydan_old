package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.security.util.JsonUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.entity.CrStageDetailRule;
import com.sunyard.woopay.credit.entity.CrStageRule;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.credit.service.CrStageDetailRuleService;
import com.sunyard.woopay.credit.service.CrStageRuleService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * @description: 还款计划
 * @author: ali.lv
 * @create: 2021/11/22 4:06 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RepaymentPlanManage {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	private final CrRepaymentPlanService crRepaymentPlanService;

	private final CrIouInfoService crIouInfoService;

	private final CrStageRuleService crStageRuleService;

	private final CrStageDetailRuleService crStageDetailRuleService;

	/**
	 * 借据还款计划查询
	 * @param reqDto
	 * @return
	 */
	public ResponseDto repaymentPlanQuery(RepaymentPlanReqDto reqDto){
		try {
			CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
			crRepaymentPlan = crRepaymentPlanService.repaymentPlanQuery(reqDto);

			PaymentPlanRespDto paymentPlanRespDto = new PaymentPlanRespDto();
			Map<String, Object> map = new HashMap<>();
			map.put("iouId",crRepaymentPlan.getIouId());
			map.put("payOrderId",crRepaymentPlan.getPayOrderId());
			map.put("customerId",crRepaymentPlan.getCustomerId());
			map.put("customerName","");
			map.put("funderId",crRepaymentPlan.getFunderId());
			map.put("funderName","");
			map.put("borrowDate","");
			map.put("currency",crRepaymentPlan.getCurrency());
			map.put("planRepayDate",crRepaymentPlan.getPlanRepayDate());
			map.put("planRepayAmt",crRepaymentPlan.getPlanRepayAmt());
			map.put("currentDay",crRepaymentPlan.getCurrentDay());

			//TODO 计算逾期金额
			//逾期金额*逾期费率*逾期时长
			//丢到计费公式里面

			map.put("overdueDay",crRepaymentPlan.getOverdueDay());
			map.put("overdueAmt",crRepaymentPlan.getOverdueAmt());
			map.put("actualRepayDate",crRepaymentPlan.getActualRepayAmt());
			map.put("actualRepayAmt",crRepaymentPlan.getActualRepayAmt());
			map.put("repayStatus",crRepaymentPlan.getRepayStatus());


			List repayPlanLists = new ArrayList<>();
			repayPlanLists.add(map);
			paymentPlanRespDto.setRepayPlanList(repayPlanLists);
			paymentPlanRespDto.setResult("S");
			paymentPlanRespDto.setResultMsg("查询成功");
			return ResponseDto.successResp(paymentPlanRespDto);
		} catch (Exception e) {
			log.info("借据还款计划查询异常", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 生成借据还款计划
	 */
	public R repaymentPlanCreate(CreatePaymentPlanReqDto reqDto){
		try {
			log.info("生成借据还款计划开始,根据规则id查询分期规则编号");
			//根据规则id查询分期规则
			CrStageRule crStageRule = new CrStageRule();
			//复制bean属性至目标bean
			BeanUtils.copyProperties(reqDto,crStageRule);
			crStageRule.setRuleId(reqDto.getRuleId());
			CrStageRule getStageRule = crStageRuleService.getRuleDetailId(crStageRule);
			if(getStageRule!=null){
				return R.failed("分期规则为空，无法生成借据还款计划");
			}

			//根据规则明细ID查询规则内容
			CrStageDetailRule crStageDetailRule = new CrStageDetailRule();
			crStageDetailRule.setRuleDetailId(getStageRule.getRuleDetailId());
			CrStageDetailRule getStageDetailRule = crStageDetailRuleService.getRuleContent(crStageDetailRule);
			if(getStageDetailRule!=null){
				return R.failed("分期规则明细为空，无法生成借据还款计划");
			}
			Object ruleContent = getStageDetailRule.getRuleContent();
			String getRuleContent = ruleContent.toString();
			JSONObject jsonObject = (JSONObject) JsonUtils.toJson(getRuleContent);
			//首付比例
			Double downPaymentRatio = Double.valueOf(jsonObject.getString("downPaymentRatio"));
			//还款期数
			int numOfPayment = Integer.parseInt(jsonObject.getString("numOfPayment"));
			//账期
			int acctPeriod = Integer.parseInt(jsonObject.getString("acctPeriod"));
			log.info("生成借据还款计划其中首付比例为："+downPaymentRatio+",还款期数为："+numOfPayment+",账期为："+acctPeriod);

			log.info("生成借据");
			//借据信息表
			CrIouInfo crIouInfo= new CrIouInfo();
			//复制bean属性至目标bean
			BeanUtils.copyProperties(reqDto,crIouInfo);
			crIouInfo.setIouId(sequence.nextNo());
			crIouInfo.setBillStatus("1");//借据状态-已生成
			//每期还款金额 总付款金额*（1-首付比例）/还款期数
			BigDecimal eachPeriodRepayAmt = reqDto.getPayAmount().multiply(BigDecimal.valueOf(1-downPaymentRatio)).divide(BigDecimal.valueOf(numOfPayment)).setScale(2,BigDecimal.ROUND_HALF_DOWN);
			//首付金额 总付款金额/（每期还款金额*期数）
//			BigDecimal sumOfAmt = reqDto.getPayAmount().subtract(eachPeriodRepayAmt.multiply(BigDecimal.valueOf(numOfPayment)));
//			crIouInfo.setRepayAmt(reqDto.getPayAmount().subtract(sumOfAmt));//借款金额
			crIouInfo.setRepayAmt(eachPeriodRepayAmt.multiply(BigDecimal.valueOf(numOfPayment)));//借款金额
			crIouInfo.setRepayNum(BigDecimal.valueOf(numOfPayment));//还款次数
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Date date = sdf.parse(reqDto.getBorrowDate());
			//date转LocalDateTime
			Instant instant = date.toInstant();
			ZoneId zoneId = ZoneId.systemDefault();
			LocalDateTime borrowDate = instant.atZone(zoneId).toLocalDateTime();
			//计划开始还款日期
			LocalDateTime planRepayStartTime = borrowDate.plusDays(acctPeriod % numOfPayment);
			//计划结束还款日期
			LocalDateTime planRepayEndTime = borrowDate.plusDays(acctPeriod);
			crIouInfo.setBorrowDate(borrowDate);
			//计划还款日期 = 借款日期+14
			crIouInfo.setPlanRepayStartTime(planRepayStartTime);
			crIouInfo.setPlanRepayEndTime(planRepayEndTime);
			crIouInfo.setCreatedTime(LocalDateTime.now());
			crIouInfo.setDeleteFlag("N");//删除标志
			//插入借据类表后返回借据号iouId
			String iouId = crIouInfoService.iouInfoCreate(crIouInfo);

			log.info("生成借据还款计划");
			for(int i=0; i<numOfPayment; i++){
				CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
				//复制bean属性至目标bean;
				BeanUtils.copyProperties(reqDto,crRepaymentPlan);
				crRepaymentPlan.setRepayPlanId(sequence.nextNo());
				crRepaymentPlan.setIouId(iouId);//借据号
				crRepaymentPlan.setPayOrderId(reqDto.getPayOrderNo());//支付订单编号
				crRepaymentPlan.setPlanRepayDate(planRepayStartTime);//计划还款日期
				crRepaymentPlan.setPlanRepayAmt(eachPeriodRepayAmt);//计划还款金额
				crRepaymentPlan.setRepayRemingStartTime(borrowDate.plusDays((acctPeriod/numOfPayment)*(i+1)-1));//还款提醒开始时间
				crRepaymentPlan.setCurrentDay(i+1);//当前期数
				crRepaymentPlan.setOverdueDay(0);//逾期天数
				crRepaymentPlan.setOverdueAmt(BigDecimal.valueOf(0.00));//逾期金额
				crRepaymentPlan.setRepayStatus("0");//还款状态-未还款
				crRepaymentPlan.setCreatedTime(LocalDateTime.now());
				crRepaymentPlanService.repaymentPlanCreate(crRepaymentPlan);
			}
			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			log.info("生成借据还款计划异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 更新还款计划
	 * @param reqDto
	 * @return
	 */
	public R repaymentPlanUpdate(UpdatePaymentPlanReqDto reqDto){
		try {
			CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
			//复制bean属性至目标bean;
			BeanUtils.copyProperties(reqDto,crRepaymentPlan);
			crRepaymentPlan.setUpdatedTime(LocalDateTime.now());//更新时间

			//如果退款订单编号不为空 则所有还款订单的还款状态为-已退款
			if(null != reqDto.getRefundOrderId()){
				//根据借据号修改所有还款订单
				crRepaymentPlan.setIouId(reqDto.getIouId());
				crRepaymentPlan.setRefundOrderId(reqDto.getRefundOrderId());
				crRepaymentPlan.setRepayStatus("3");//已退款
				crRepaymentPlanService.refundOrderUpdate(crRepaymentPlan);
				return R.ok();
			}

			//date转LocalDateTime
			Instant instant = reqDto.getActualRepayDate().toInstant();
			ZoneId zoneId = ZoneId.systemDefault();
			LocalDateTime actualRepayDate = instant.atZone(zoneId).toLocalDateTime();
			crRepaymentPlan.setRepayStatus("2");//还款状态-已还款
			crRepaymentPlanService.updateRepaymenetPlan(crRepaymentPlan);

//			CrIouInfo crIouInfo = new CrIouInfo();
			//复制bean属性至目标bean;
//			BeanUtils.copyProperties(reqDto,crIouInfo);
//			crIouInfo.setActualRepayStartTime(actualRepayDate);//借据表实际开始还款日期
//			crIouInfo.setBillStatus("6");//借据状态-已撤销
//			crIouInfo.setUpdatedTime(LocalDateTime.now());//更新时间

			return R.ok();
		} catch (Exception e) {
			e.printStackTrace();
			log.info("更新还款计划异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 发起放款
	 * @param reqDto
	 * @return
	 */
	public R makeLoan(MakeLoanReqDto reqDto){
		try {
			CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
			//复制bean属性至目标bean;
			BeanUtils.copyProperties(reqDto,crRepaymentPlan);

			CrIouInfo crIouInfo = new CrIouInfo();
			crIouInfo.setBillStatus("1");//借据状态 -放款中
			crIouInfoService.makeLoanUpdate(crIouInfo);

			//TODO 向资金方申请放款

			//TODO 向资方推送放款结果

			return R.ok();
		} catch (Exception e) {
			log.info("发起放款异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}

	}


	/**
	 * 轮询借据状态
	 * @return
	 */
	public R pollingIouStatus(){
		try {

			return R.ok();
		} catch (Exception e) {
			log.info("轮询借据状态异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}



	/**
	 * 向资方推送放款结果
	 * @return
	 */
	public R noticeLoanResultToFunder(NoticeLoanResultToFunderReqDto req){
		try {
			//TODO 向资方推送结果

			return R.ok();
		} catch (Exception e) {
			log.info("向资方推送放款结果，发送请求失败",e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}

	}

}
