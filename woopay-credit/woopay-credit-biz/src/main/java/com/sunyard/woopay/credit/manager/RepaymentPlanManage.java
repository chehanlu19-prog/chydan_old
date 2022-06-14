package com.sunyard.woopay.credit.manager;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.constant.enums.CreditRepayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.QuotaChangeEnum;
import com.sunyard.woopay.common.core.constant.enums.credit.PlatDepositEnum;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.CreditException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.*;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.enums.CreditError;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.event.DepositPlatEventPublisher;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * @description: 还款计划
 * @author: ali.lv
 * @create: 2021/11/22 4:06 下午
 **/
@Slf4j
@Service
public class RepaymentPlanManage {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;
	private final CrRepaymentPlanService crRepaymentPlanService;
	private final CrIouInfoService crIouInfoService;
	@Autowired
	private final CreditQuotaManager creditQuotaManager;
	@Autowired
	private final StageRuleManager stageRuleManager;

	@Autowired
	private DepositPlatEventPublisher depositPlatEventPublisher;

	public RepaymentPlanManage(CrRepaymentPlanService crRepaymentPlanService, CrIouInfoService crIouInfoService, CreditQuotaManager creditQuotaManager, StageRuleManager stageRuleManager) {
		this.crRepaymentPlanService = crRepaymentPlanService;
		this.crIouInfoService = crIouInfoService;
		this.creditQuotaManager = creditQuotaManager;
		this.stageRuleManager = stageRuleManager;
	}
	@Value("${query.days}")
	private String days;
	@Value("${databoard.whiteList}")
	private String whiteList;


	/**
	 * 借据还款计划查询
	 * @param reqDto
	 * @return
	 */
	public ResponseDto repaymentPlanQuery(RepaymentPlanReqDto reqDto){
		try {
			List<CrIouInfo> crIouInfoList = new ArrayList<>();
			if(StringUtils.isNotEmpty(reqDto.getOrderId()) || StringUtils.isNotEmpty(reqDto.getBorrowDate()) || StringUtils.isNotEmpty(reqDto.getCustomerId())){
				//根据订单编号/借款日期/客户编号 查询借据信息
				crIouInfoList = crIouInfoService.IouInfo(reqDto.getOrderId(),reqDto.getBorrowDate(),reqDto.getCustomerId());
			}
			if(crIouInfoList.size() <= 0){
				return ResponseDto.successResp(new ApiRespContentDto("F","未查询到借据信息"));
			}
			List repayPlanList = new ArrayList();
			for(CrIouInfo list:crIouInfoList){
				CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
				crRepaymentPlan.setPayOrderId(list.getPayOrderNo());
				crRepaymentPlan.setRepayStatus(reqDto.getRepayStatus());
				//查询还款计划
				List<CrRepaymentPlan> crRepaymentPlanList =  crRepaymentPlanService.repaymentPlanQuery(crRepaymentPlan);
				if(crRepaymentPlanList.size() <= 0){
					return ResponseDto.successResp(new ApiRespContentDto("F","未查询到还款计划"));
				}
				for(CrRepaymentPlan repaymentPlanlist:crRepaymentPlanList){
					RepayPlanListRespDto repayPlanListRespDto = new RepayPlanListRespDto();
					//复制bean属性至目标bean
					BeanUtils.copyProperties(repaymentPlanlist,repayPlanListRespDto);
					repayPlanListRespDto.setCustomerName(list.getCustomerName());
					repayPlanListRespDto.setFunderName(list.getFunderName());
					repayPlanListRespDto.setBorrowDate(list.getBorrowDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
					repayPlanListRespDto.setPlanRepayDate(repaymentPlanlist.getPlanRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
					repayPlanListRespDto.setCurrentDay(repaymentPlanlist.getCurrentDay().toString());
					LocalDateTime startTime = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN).plusMinutes(30);
					LocalDateTime endTime = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN).plusMinutes(1410);
					/** 如果当前时间在
					*（1）00：00～00：30或23：30～24：00
					*（2）还款状态为未还款或已逾期
					*（3）查的时候已经逾期 */
					if((LocalDateTime.now().isBefore(startTime) || LocalDateTime.now().isAfter(endTime))
							&& ("0".equals(repaymentPlanlist.getRepayStatus()) || "4".equals(repaymentPlanlist.getRepayStatus()))
							&& repaymentPlanlist.getPlanRepayDate().isBefore(LocalDateTime.now())){
						repayPlanListRespDto.setOverdueDay(String.valueOf(Duration.between(repaymentPlanlist.getPlanRepayDate(), LocalDateTime.now()).toDays()));
						repayPlanListRespDto.setOverdueAmt(repaymentPlanlist.getOverdueAmt());
						//更新还款计划表
						CrRepaymentPlan overDueUpdate = new CrRepaymentPlan();
						BeanUtils.copyProperties(repaymentPlanlist,overDueUpdate);
						overDueUpdate.setOverdueDay(Math.toIntExact(Duration.between(repaymentPlanlist.getPlanRepayDate(), LocalDateTime.now()).toDays()));
						overDueUpdate.setRepayStatus(CreditRepayStatusEnum.OVERDUE.getCode());
						crRepaymentPlanService.updateById(overDueUpdate);
						//还款状态 -已逾期
						repayPlanListRespDto.setRepayStatus(CreditRepayStatusEnum.OVERDUE.getCode());
					}else{
						repayPlanListRespDto.setOverdueDay(String.valueOf(repaymentPlanlist.getOverdueDay()));
						repayPlanListRespDto.setOverdueAmt(repaymentPlanlist.getOverdueAmt());
						if(null!=repaymentPlanlist.getActualRepayDate()){
							repayPlanListRespDto.setActualRepayDate(repaymentPlanlist.getActualRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
						}
					}
					repayPlanList.add(repayPlanListRespDto);
				}
			}
			PaymentPlanRespDto paymentPlanRespDto = new PaymentPlanRespDto();
			paymentPlanRespDto.setRepayPlanList(repayPlanList);
			paymentPlanRespDto.setResult("S");
			paymentPlanRespDto.setResultMsg("查询成功");
			return ResponseDto.successResp(paymentPlanRespDto);
		} catch (Exception e) {
			log.info("借据还款计划查询异常", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 查询14天内借据还款计划查询
	 * @return
	 */
	public R repayPlanQueryWithin14Days(){
		try {
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.ge("DATE_FORMAT(PLAN_REPAY_DATE,'%Y%m%d')",LocalDateTime.now().minus(Long.parseLong(days), ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			queryWrapper.eq("REPAY_STATUS", CreditRepayStatusEnum.NO_REPAY.getCode());
			List<CrRepaymentPlan> repaymentPlanList = crRepaymentPlanService.list(queryWrapper);
			if(repaymentPlanList.size() <= 0){
				return R.failed("没有"+days+"天内的还款计划");
			}
			List repayPlanList = new ArrayList();
			for(CrRepaymentPlan list:repaymentPlanList){
				//查询借据表
				CrIouInfo iouInfos =  crIouInfoService.getById(list.getIouId());
				if(null == iouInfos){
					return R.failed("查询借据失败");
				}
				RepayPlanListRespDto repayPlanListRespDto = new RepayPlanListRespDto();
				//复制bean属性至目标bean
				BeanUtils.copyProperties(list,repayPlanListRespDto);
				repayPlanListRespDto.setCustomerName(iouInfos.getCustomerName());
				repayPlanListRespDto.setFunderName(iouInfos.getFunderName());
				repayPlanListRespDto.setBorrowDate(String.valueOf(iouInfos.getBorrowDate()));
				repayPlanListRespDto.setOverdueDay(String.valueOf(list.getOverdueDay()));
				repayPlanListRespDto.setOverdueAmt(list.getOverdueAmt());
				repayPlanList.add(repayPlanListRespDto);
			}
			PaymentPlanRespDto paymentPlanRespDto = new PaymentPlanRespDto();
			paymentPlanRespDto.setRepayPlanList(repayPlanList);
			paymentPlanRespDto.setResult("S");
			paymentPlanRespDto.setResultMsg("查询成功");
			return R.ok(paymentPlanRespDto);
		} catch (Exception e) {
			log.info("借据还款计划查询异常", e);
			return null;
		}
	}

	/**
	 * 根据还款计划编号查询还款计划
	 * @param repayPlanId
	 * @return
	 */
	public R queryRepaymentById(String repayPlanId){
		try{
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("repay_plan_id",repayPlanId);
			CrRepaymentPlan crRepaymentPlan = crRepaymentPlanService.getOne(wrapper);
			if(null == crRepaymentPlan){
				return R.failed("未查询到还款计划");
			}
			RepayPlanListRespDto repayPlanListRespDto = new RepayPlanListRespDto();
			//复制bean属性至目标bean
			BeanUtils.copyProperties(crRepaymentPlan,repayPlanListRespDto);
			//根据借据号查询借据信息
			QueryWrapper iouWrapper = new QueryWrapper();
			iouWrapper.eq("iou_id",crRepaymentPlan.getIouId());
			CrIouInfo crIouInfo = crIouInfoService.getOne(iouWrapper);
			repayPlanListRespDto.setCustomerName(crIouInfo.getCustomerName());
			repayPlanListRespDto.setFunderName(crIouInfo.getFunderName());
			repayPlanListRespDto.setBorrowDate(String.valueOf(crIouInfo.getBorrowDate()));
			if("2".equals(crRepaymentPlan.getRepayStatus())|| "3".equals(crRepaymentPlan.getRepayStatus())){
				repayPlanListRespDto.setOverdueDay(String.valueOf(crRepaymentPlan.getOverdueDay()));
				repayPlanListRespDto.setOverdueAmt(crRepaymentPlan.getOverdueAmt());
			}else{
				repayPlanListRespDto.setOverdueDay(String.valueOf(Duration.between(crIouInfo.getBorrowDate(), LocalDateTime.now()).toDays()));
				//计费公式计算
				repayPlanListRespDto.setOverdueAmt(crRepaymentPlan.getOverdueAmt());
			}
			return R.ok(repayPlanListRespDto);
		} catch (Exception e) {
			log.error("根据还款计划编号查询还款计划，处理异常失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 退款成功
	 * 1.更新借据及还款计划
	 * 2.恢复商户及客户额度（客户未还款额度）
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public R refund(RefundReqDto reqDto){
		try {
			log.info("客户退款成功，更新未还款还款计划及恢复额度");
			reqDto.validateParam();
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("pay_order_id",reqDto.getPayOrderId());
			queryWrapper.in("repay_status",CreditRepayStatusEnum.NO_REPAY.getCode(),CreditRepayStatusEnum.OVERDUE.getCode());
			List<CrRepaymentPlan> repaymentPlanList = crRepaymentPlanService.list(queryWrapper);
			BigDecimal unRepayAmt = BigDecimal.ZERO;
			for(CrRepaymentPlan repaymentPlan:repaymentPlanList){
				unRepayAmt = unRepayAmt.add(repaymentPlan.getPlanRepayAmt());
				CrRepaymentPlan updateRepayPlan = new CrRepaymentPlan();
				BeanUtils.copyProperties(repaymentPlan,updateRepayPlan);
				updateRepayPlan.setRepayStatus(CreditRepayStatusEnum.REFUND_SUCCESS.getCode());
				updateRepayPlan.setUpdatedTime(LocalDateTime.now());
				crRepaymentPlanService.updateById(updateRepayPlan);
			}
			if(BigDecimal.ZERO.compareTo(unRepayAmt) == 0){
				log.info("没有未恢复的额度");
				return R.ok();
			}
			QueryWrapper iouWrapper = new QueryWrapper();
			iouWrapper.eq("pay_order_no",reqDto.getPayOrderId());
			CrIouInfo iouInfo = crIouInfoService.getOne(iouWrapper);
			//恢复未还款的商户及客户额度
			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setMerchantId(iouInfo.getMerchantId());
			quotaChangeReqDto.setCustomerId(iouInfo.getCustomerId());
			quotaChangeReqDto.setChangeType(QuotaChangeEnum.RECOVER.getCode());
			quotaChangeReqDto.setChangeAmout(unRepayAmt);
			quotaChangeReqDto.setOrderId(iouInfo.getPayOrderNo());
			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				throw new CreditException(CreditError.RECOVERY_QUOTA_FAILD);
			}

			// 退款触发平台保证金事件
			depositPlatEventPublisher.publish(DepositDTO.builder()
					.orderId(iouInfo.getPayOrderNo())
					.changeType(PlatDepositEnum.REFUND.getCode())
					.amt(unRepayAmt).build());

			return R.ok();
		} catch (Exception e) {
			log.info("退款成功通知", e);
			throw new CreditException("",e.getMessage());
		}
	}

	/**
	 * 生成借据及还款计划+扣除额度
	 * @return
	 */
	@Klock(keys = {"#reqDto.orderId"})
	@Transactional(rollbackFor = {Exception.class} )
	public R planCreat(RepaymentPlanCreateReqDto reqDto){
		try {
			reqDto.validateParam();
			LoanNotifyRespDto loanNotifyRespDto = new LoanNotifyRespDto();
			log.info("生成借据及还款计划入参{}"+reqDto);
			//判断订单号是否已经生成借据及通知资方
			QueryWrapper wrapper1 = new QueryWrapper();
			wrapper1.eq("pay_order_no",reqDto.getOrderId());
			CrIouInfo crIouInfo = crIouInfoService.getOne(wrapper1);
			if(null != crIouInfo){
				loanNotifyRespDto.setIouId(crIouInfo.getIouId());
				loanNotifyRespDto.setResultCode("20001");
				loanNotifyRespDto.setResultMsg("该借据已经生成");
				return R.ok(loanNotifyRespDto);
//				throw new CreditException(CreditError.IOU_EXIST);
			}
			log.info("生成借据及还款计划");
			CreatePaymentPlanReqDto createPaymentPlanReqDto = new CreatePaymentPlanReqDto();
			BeanUtils.copyProperties(reqDto,createPaymentPlanReqDto);
			if(null ==reqDto.getRepayList() || reqDto.getRepayList().size() <= 0){//如果无分期信息
				log.info("无分期信息，根据所属源类型，所属源编号，借款金额计算分期信息");
				CaclStageRuleRespDto caclStageRuleRespDtoR = stageRuleManager.caclStageRule(CaclStageRuleReqDto.build("M", reqDto.getMerchantId(),reqDto.getLoanAmt()));
				if(null == caclStageRuleRespDtoR){
					throw new CreditException(CreditError.QUERY_RULEDETAIL_FAILD);
				}
				List<CaclStageRuleRespDto.RepayListDto> repayListDtos = caclStageRuleRespDtoR.getRepayList();
				if (repayListDtos.size()<=0) {
					throw new CreditException(CreditError.RULE_CACL_FAILD);
				}
				createPaymentPlanReqDto.setRepayList(repayListDtos);
			}
			if(StringUtils.isEmpty(reqDto.getCurrency())){
				createPaymentPlanReqDto.setCurrency("CNY");
			}
			createPaymentPlanReqDto.setPayOrderNo(reqDto.getOrderId());
			createPaymentPlanReqDto.setBorrowAmt(reqDto.getLoanAmt());
			log.info("生成借据及还款计划入参：{}",createPaymentPlanReqDto);
			String repaymentPlanIouId = repaymentPlanCreate(createPaymentPlanReqDto);
			if(StringUtils.isEmpty(repaymentPlanIouId)){
				throw new CreditException(CreditError.CREATE_REPAYMENT_FAILD);
			}
			//扣除额度
			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setCustomerId(reqDto.getCustomerId());
			quotaChangeReqDto.setMerchantId(reqDto.getMerchantId());
			quotaChangeReqDto.setChangeType(QuotaChangeEnum.DEDUCT.getCode());
			quotaChangeReqDto.setChangeAmout(new BigDecimal(reqDto.getLoanAmt()));
			quotaChangeReqDto.setOrderId(reqDto.getOrderId());
			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				throw new CreditException(CreditError.DEDUCT_FAILD);
			}
			loanNotifyRespDto.setIouId(repaymentPlanIouId);
			return R.ok(loanNotifyRespDto);
		}catch (Exception e) {
			log.info("生成借据及还款计划异常", e);
			throw new CreditException("",e.getMessage());
		}
	}

	/**
	 * 生成借据还款计划
	 */
	public String repaymentPlanCreate(CreatePaymentPlanReqDto reqDto){
		try {
			log.info("生成借据还款计划开始");
			//根据支付订单编号查询借据是否生成
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("pay_order_no",reqDto.getPayOrderNo());
			CrIouInfo getIouInfo = crIouInfoService.getOne(wrapper);
			if(null != getIouInfo){
				return "";
			}
			log.info("生成借据");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			String iouId = sequence.nextNo();
			BigDecimal borrowAmt = BigDecimal.ZERO;
			for(CaclStageRuleRespDto.RepayListDto list:reqDto.getRepayList()){
				if(!"0".equals(list.getStagePhase())){
					borrowAmt = borrowAmt.add(new BigDecimal(list.getPlanRepayAmt()));
					CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
					//复制bean属性至目标bean;
					BeanUtils.copyProperties(reqDto,crRepaymentPlan);
					crRepaymentPlan.setRepayPlanId(sequence.nextNo());
					crRepaymentPlan.setIouId(iouId);//借据号
					crRepaymentPlan.setPayOrderId(reqDto.getPayOrderNo());//支付订单编号
					crRepaymentPlan.setPlanRepayDate(dateToLocalDateTime(sdf.parse(list.getPlanRepayDate())));//计划还款日期
					crRepaymentPlan.setPlanRepayAmt(new BigDecimal(list.getPlanRepayAmt()));//计划还款金额
					crRepaymentPlan.setRepayRemingStartTime(dateToLocalDateTime(sdf.parse(list.getPlanRepayDate())).minusDays(1).plusHours(10));//还款提醒开始时间
					crRepaymentPlan.setCurrentDay(Integer.parseInt(list.getStagePhase()));//当前期数
					crRepaymentPlan.setOverdueDay(0);//逾期天数
					crRepaymentPlan.setOverdueAmt(BigDecimal.valueOf(0.00));//逾期金额
					crRepaymentPlan.setRepayStatus("0");//还款状态-未还款
					crRepaymentPlan.setCreatedTime(LocalDateTime.now());
					crRepaymentPlanService.save(crRepaymentPlan);
				}
			}
			//还款期数
			int size = reqDto.getRepayList().size()-1;
			//借据信息表
			CrIouInfo crIouInfo= new CrIouInfo();
			//复制bean属性至目标bean
			BeanUtils.copyProperties(reqDto,crIouInfo);
			crIouInfo.setIouId(iouId);
			crIouInfo.setBillStatus("1");//借据状态-已放款
			crIouInfo.setBorrowAmt(new BigDecimal(reqDto.getBorrowAmt()));//借款金额
			crIouInfo.setRepayAmt(BigDecimal.valueOf(0.00));//还款金额
			crIouInfo.setRepayTotalNum(reqDto.getRepayList().size()-1);//还款总期数
			crIouInfo.setRepayNum(0);//还款次数
			crIouInfo.setBorrowDate(dateToLocalDateTime(sdf.parse(reqDto.getBorrowDate())));
			crIouInfo.setLoanDate(LocalDateTime.now());
			//计划还款日期
			crIouInfo.setPlanRepayStartTime(dateToLocalDateTime(sdf.parse(reqDto.getRepayList().get(1).getPlanRepayDate())));
			crIouInfo.setPlanRepayEndTime(dateToLocalDateTime(sdf.parse(reqDto.getRepayList().get(size-1).getPlanRepayDate())));
			crIouInfo.setCreatedTime(LocalDateTime.now());
			crIouInfo.setDeleteFlag("0");//删除标志
			crIouInfoService.save(crIouInfo);
			return iouId;
		} catch (Exception e) {
			log.info("生成借据还款计划异常", e);
			return "";
		}
	}

	/**
	 * 查询订单/还款计划是否提前还款
	 */
	public R earlyRepay(EarlyRepayReqDto reqDto){
		try{
			log.info("查询订单/还款计划是否提前还款入参{}",reqDto);
			if(reqDto.getRepayPlanList().isEmpty()){
				return R.failed("请求参数异常，无还款计划编号");
			}
			String customerId = "";
			EarlyRepayRespDto earlyRepayRespDto = new EarlyRepayRespDto();
			earlyRepayRespDto.setIsPrepayOrder(true);//提前还款订单
			earlyRepayRespDto.setIsAdvanceCleanOrder(true);//提前清账订单
			earlyRepayRespDto.setIsAdvanceCleanCust(false);//提前清账人数
			for(EarlyRepayReqDto.RepayPlanList repayPlan:reqDto.getRepayPlanList()){
				repayPlan.validateParam();
				CrRepaymentPlan crRepaymentPlan = crRepaymentPlanService.getById(repayPlan.getRepayPlanId());
				if(null == crRepaymentPlan){
					return R.failed("查询还款计划异常");
				}
				customerId = crRepaymentPlan.getCustomerId();
				//如果在还款日t-1日之前还款，就属于提前还款订单
				String earlyRepayDate = crRepaymentPlan.getPlanRepayDate().minusDays(1).format(DateTimeFormatter.ofPattern ("yyyyMMdd"));
				if(LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")).compareTo(earlyRepayDate) != -1){
					earlyRepayRespDto.setIsPrepayOrder(false);//提前还款订单
				}
				if(crRepaymentPlan.getOverdueDay() > 0){//逾期订单
					earlyRepayRespDto.setIsPrepayOrder(false);//提前还款订单
					earlyRepayRespDto.setIsOvdRepayOrder(true);//逾期还款订单
				}

				QueryWrapper repayWq = new QueryWrapper();
				repayWq.eq("pay_order_id",repayPlan.getPayOrderId());
				List<CrRepaymentPlan> repaymentPlanList = crRepaymentPlanService.list(repayWq);
				if(repaymentPlanList.isEmpty()){
					return R.failed("查询还款计划异常");
				}
				for(CrRepaymentPlan repaymentPlan:repaymentPlanList){
					if(repaymentPlan.getOverdueDay() > 0){//逾期
						log.info("该订单有逾期还款计划");
						earlyRepayRespDto.setIsAdvanceCleanOrder(false);//提前清账订单
					}
					if(!CreditRepayStatusEnum.REPAY_SUCCESS.getCode().equals(repaymentPlan.getRepayStatus())){//未还款
						log.info("该订单有未还款的还款计划");
						earlyRepayRespDto.setIsAdvanceCleanOrder(false);//提前清账订单
					}
				}
			}
			int repaySize = 0;
			if(earlyRepayRespDto.getIsAdvanceCleanOrder()){
				//查询客户是否在当日首次清账
				List<CrRepaymentPlan> list = crRepaymentPlanService.clear(customerId,LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),whiteList);
				if(list.size() == 1){
					earlyRepayRespDto.setIsAdvanceCleanCust(true);//提前清账人数
				}else{
					for(CrRepaymentPlan repaymentPlan:list){
						QueryWrapper wq = new QueryWrapper();
						wq.eq("pay_order_id",repaymentPlan.getPayOrderId());
						wq.gt("overdue_day",0);
						List<CrRepaymentPlan> repayList = crRepaymentPlanService.list(wq);
						if(repayList.isEmpty()){
							repaySize = repaySize+1;
						}
					}
				}
				if(1 == repaySize){
					earlyRepayRespDto.setIsAdvanceCleanCust(true);
				}
			}
			if(null != earlyRepayRespDto.getIsPrepayOrder() && earlyRepayRespDto.getIsPrepayOrder()){
				log.info("该订单为提前还款订单，查询该客户是否为当日首次提前还款");
//				QueryWrapper firstPerpayWq = new QueryWrapper();
//				firstPerpayWq.eq("customer_id",customerId);
//				firstPerpayWq.eq("actual_repay_date",LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
//				firstPerpayWq.select("DISTINCT pay_order_id").orderByAsc("updated_time");
				List<CrRepaymentPlan> crRepaymentPlans = crRepaymentPlanService.prePayCust(customerId,LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),whiteList);
				if(crRepaymentPlans.size() == 1){
					earlyRepayRespDto.setIsPrepayCust(true);
				}
			}
			return R.ok(earlyRepayRespDto);
		}catch (Exception e){
			log.info("查询订单/还款计划是否提前还款异常", e);
			return R.failed("查询订单/还款计划是否提前还款异常");
		}
	}

	/**
	 * 逾期明细导出功能
	 * @param reqDto
	 */
	public void overdueDetailExport(OverdueDetailExportReqDto reqDto, HttpServletResponse response){
		// 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "逾期明细" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			//查询逾期明细信息
			OverdueDetailQueryReqDto queryReqDto = new OverdueDetailQueryReqDto();
			BeanUtils.copyProperties(reqDto,queryReqDto);
			Page page = new Page();
			page.setCurrent(1L);
			page.setSize(10000L);
			OverdueDetailRespDto overdueDetailRespDto = crRepaymentPlanService.overdueDetail(page,queryReqDto);
			log.info("逾期明细导出结果,共{}条记录！", overdueDetailRespDto.getSize());
			EasyExcel.write(response.getOutputStream(), OverdueDetailQueryRespDto.class).autoCloseStream(Boolean.TRUE).sheet("逾期明细")
					.doWrite(overdueDetailRespDto.getList());
		} catch (Exception e) {
			// 重置response
			log.error("逾期订单导出异常报错！",e);
			response.reset();
			response.setContentType("application/json");
			response.setCharacterEncoding("utf-8");
			Map<String, String> map = new HashMap<>();
			map.put("code", "FAIL");
			map.put("msg", "导出文件失败" + e.getMessage());
			map.put("data", "");
			try {
				response.getWriter().println(JSON.toJSONString(map));
			} catch (IOException ioException) {
				log.error("发生异常,{}", ioException.getMessage());
			}
		}
	}

	/**
	 * 将Date转为LocalDateTime
	 * @param date
	 * @return
	 */
	public LocalDateTime dateToLocalDateTime(Date date) {
		Instant instant = date.toInstant();
		ZoneId zoneId = ZoneId.systemDefault();
		LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
		return localDateTime;
	}

}
