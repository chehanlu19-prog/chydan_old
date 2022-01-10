package com.sunyard.woopay.credit.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.QuotaChangeEnum;
import com.sunyard.woopay.common.core.constant.enums.RepayStatusEnum;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.CreditException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.LoanNotifyRespDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.enums.CreditError;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
	@Autowired
	private final CreditQuotaManager creditQuotaManager;
	@Autowired
	private final StageRuleManager stageRuleManager;
//	@Autowired
//	private final NotifyManager notifyManager;
	@Autowired
	private WoopayOrderFeign woopayOrderFeign;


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
					repayPlanListRespDto.setBorrowDate(String.valueOf(list.getBorrowDate()));
					if("2".equals(repaymentPlanlist.getRepayStatus())|| "3".equals(repaymentPlanlist.getRepayStatus())){
						repayPlanListRespDto.setOverdueDay(String.valueOf(repaymentPlanlist.getOverdueDay()));
						repayPlanListRespDto.setOverdueAmt(repaymentPlanlist.getOverdueAmt());
					}else{
						repayPlanListRespDto.setOverdueDay(String.valueOf(Duration.between(list.getBorrowDate(), LocalDateTime.now()).toDays()));
						//TODO 计算逾期金额 计费公式计算
						repayPlanListRespDto.setOverdueAmt(repaymentPlanlist.getOverdueAmt());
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
	 * 生成借据及还款计划+扣除额度
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public R planCreat(RepaymentPlanCreateReqDto reqDto){
		try {
			reqDto.validateParam();
			log.info("生成借据及还款计划入参{}"+reqDto);
			//判断订单号是否已经生成借据及通知资方
			QueryWrapper wrapper1 = new QueryWrapper();
			wrapper1.eq("pay_order_no",reqDto.getOrderId());
			CrIouInfo crIouInfo = crIouInfoService.getOne(wrapper1);
			if(null != crIouInfo){
				throw new CreditException(CreditError.IOU_EXIST);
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
			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				throw new CreditException(CreditError.DEDUCT_FAILD);
			}
			LoanNotifyRespDto loanNotifyRespDto = new LoanNotifyRespDto();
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
					crRepaymentPlan.setRepayRemingStartTime(dateToLocalDateTime(sdf.parse(list.getPlanRepayDate())).minusDays(1));//还款提醒开始时间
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
	 * 还款时更新还款计划
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public R repaymentPlanUpdate(UpdatePaymentPlanReqDto reqDto){
		try {
			log.info("还款时更新还款计划入参{}"+reqDto);
			for(UpdatePaymentPlanReqDto.RepayPlanList repayPlan:reqDto.getRepayPlanList()){
				//根据还款计划编号查询还款计划
				CrRepaymentPlan crRepaymentPlanQuery = crRepaymentPlanService.getById(repayPlan.getRepayPlanId());
				if(null == crRepaymentPlanQuery){
					return R.failed("未查询到还款计划");
				}
				//根据借据号查询借据信息
				QueryWrapper wrapper = new QueryWrapper();
				wrapper.eq("pay_order_no",crRepaymentPlanQuery.getPayOrderId());
				CrIouInfo iouInfo = crIouInfoService.getOne(wrapper);
				if(null == iouInfo){
					return R.failed("借据信息不存在");
				}
				//更新还款计划
				CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
				BeanUtils.copyProperties(crRepaymentPlanQuery,crRepaymentPlan);
				crRepaymentPlan.setActualRepayDate(LocalDateTime.now());//实际还款日期
				crRepaymentPlan.setActualRepayAmt(new BigDecimal(repayPlan.getRepayAmt()));//实际还款金额
				crRepaymentPlan.setRepayOrderId(repayPlan.getRepayOrderId());//还款订单编号
				crRepaymentPlan.setGalleryId(repayPlan.getGalleryOrderId());//还款交易流水号
				crRepaymentPlan.setRepayStatus("2");//还款状态-已还款
//				//逾期金额=实际还款金额-计划还款金额
//				crRepaymentPlan.setOverdueAmt(new BigDecimal(repayPlan.getRepayAmt()).subtract(crRepaymentPlanQuery.getPlanRepayAmt()));
//				//逾期天数=实际还款日期-计划还款日期
//				crRepaymentPlan.setOverdueDay(Math.toIntExact(Duration.between(crRepaymentPlanQuery.getPlanRepayDate(), LocalDateTime.now()).toDays()));
				crRepaymentPlan.setUpdatedTime(LocalDateTime.now());//更新时间
				crRepaymentPlanService.updateById(crRepaymentPlan);

				//借据实体类
				CrIouInfo crIouInfo = new CrIouInfo();
				BeanUtils.copyProperties(iouInfo,crIouInfo);
				if(0 == iouInfo.getRepayTotalNum()){
					crIouInfo.setActualRepayStartTime(LocalDateTime.now());//借据表实际开始还款日期
				}
				//当还款次数等于还款总期数，借据状态为已还款
				int repayNum = iouInfo.getRepayNum()+1;
				BigDecimal repayAmt = iouInfo.getRepayAmt().add(new BigDecimal(repayPlan.getRepayAmt()));
				crIouInfo.setRepayAmt(repayAmt);//还款金额
				crIouInfo.setRepayNum(repayNum);//还款次数

				PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
				payOrderUpdateReqDto.setOrderId(iouInfo.getPayOrderNo());
				if(repayNum == iouInfo.getRepayTotalNum()){
					crIouInfo.setBillStatus("5");//还款状态 -已还款
					payOrderUpdateReqDto.setRepayStatus(RepayStatusEnum.REPAY_SUCCESS.getCode());
					crIouInfo.setActualRepayEndTime(LocalDateTime.now());
				}else{
					payOrderUpdateReqDto.setRepayStatus(RepayStatusEnum.PART_REPAY.getCode());
					crIouInfo.setBillStatus("4");//借据状态-部分还款
				}
				//更新源订单表还款状态
				R orderResult = woopayOrderFeign.updateById(payOrderUpdateReqDto);
				if(orderResult.isFail()){
					return R.failed("还款成功后，更新订单信息失败！");
				}
				crIouInfo.setUpdatedTime(LocalDateTime.now());//更新时间
				crIouInfoService.updateById(crIouInfo);
				//恢复额度
				QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
				quotaChangeReqDto.setCustomerId(crRepaymentPlan.getCustomerId());
				quotaChangeReqDto.setMerchantId(iouInfo.getMerchantId());
				quotaChangeReqDto.setChangeType(QuotaChangeEnum.RECOVER.getCode());
				quotaChangeReqDto.setChangeAmout(crRepaymentPlan.getPlanRepayAmt());
				R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
				log.info("冻结额度出参：{}",result);
				if(result.isFail()){
					throw new CreditException(CreditError.FREEZE_QUOTA_FAILD);
				}
			}
			//还款通知资方
//			notifyManager.repaymentNotify(reqDto);
			return R.ok();
		} catch (Exception e) {
			log.info("更新还款计划异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 客户退款通知更新还款计划
	 * @param payOrderId 支付订单编号
	 * @param refundOrderId 还款订单编号
	 * @return
	 */
	public boolean updateRepaymentRefund(String payOrderId,String refundOrderId,String status){
		try {
			//更新还款计划
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("pay_order_id",payOrderId);
			List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(wrapper);
			if(crRepaymentPlanList.size() <= 0 ){
				return false;
			}
			for(CrRepaymentPlan list:crRepaymentPlanList){
				if("0".equals(list.getRepayStatus())){
					CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
					crRepaymentPlan.setRepayPlanId(list.getRepayPlanId());
					crRepaymentPlan.setUpdatedTime(LocalDateTime.now());
					crRepaymentPlan.setRepayStatus(status);
					crRepaymentPlan.setRefundOrderId(refundOrderId);
					crRepaymentPlanService.updateById(crRepaymentPlan);
				}
				if("4".equals(list.getRepayStatus())){
					CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
					crRepaymentPlan.setRepayPlanId(list.getRepayPlanId());
					crRepaymentPlan.setUpdatedTime(LocalDateTime.now());
					crRepaymentPlan.setRepayStatus(status);
					crRepaymentPlanService.updateById(crRepaymentPlan);
				}
			}
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	//TODO 未还款但是已经退款状态未更新

	/**
	 * 将Date转为LocalDateTime
	 *
	 * @param date
	 * @return
	 */
	public LocalDateTime dateToLocalDateTime(Date date) {
		Instant instant = date.toInstant();
		ZoneId zoneId = ZoneId.systemDefault();
		LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
		return localDateTime;
	}

	/**
	 * 通知客户还款
	 * @return
	 */
	public R noticeCustomerRepay(){
		try {
			//TODO 还款前一日通知客户还款
			//1.查询需要提醒的还款计划表
			List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.queryDayBeforeRepay();


			return R.ok();
		} catch (Exception e) {
			log.info("通知客户还款，发送请求失败",e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}
}
