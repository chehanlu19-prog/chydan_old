package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.*;
import com.sunyard.woopay.data.po.CusumQueryResultPo;
import com.sunyard.woopay.data.po.FinanceControlQueryResultPo;
import com.sunyard.woopay.data.po.MchDetailResultPo;
import com.sunyard.woopay.data.po.TrxQueryResultPo;
import com.sunyard.woopay.service.recon.service.DataboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author ali.lv
 * @date 2022-06-13 11:54:19
 */
@Slf4j
@Service
@Qualifier
public class DataboardServiceImpl implements DataboardService {

	@Value("${databoard.whiteList}")
	private String merchantId;
	@Value("${databoard.serviceFee}")
	private BigDecimal serviceFee;

    @Autowired
    private DataboardCusumMapper databoardCusumMapper;

	@Autowired
	private DataboardTrxMapper databoardTrxMapper;

	@Autowired
	private DataboardMchDetailMapper databoardMchDetailMapper;

	@Autowired
	private DataboardFinanceControlMapper financeControlMapper;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private CoreOrganExpandInfoMapper coreOrganExpandInfoMapper;

	@Autowired
	private CalcCostRuleMapper calcCostRuleMapper;
	@Autowired
	private OrderLogRefundMapper orderLogRefundMapper;

    /**
     * 执行数据看板
	 * @param exeDate
	 */
	@Override
	public void execute(String exeDate) {
		executeCusum(exeDate);
		executeTrx(exeDate);
		executeMchDetail(exeDate);
		executeFinanceControl(exeDate);
	}

	/**
	 * 累计看板
	 */
	public void executeCusum(String exeDate){
		log.info("开始执行累计看板数据{}",exeDate);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		try{
			QueryWrapper cusumWq = new QueryWrapper();
			cusumWq.eq("cusum_date",exeDate);
			DataboardCusum databoardCusumQuery = databoardCusumMapper.selectOne(cusumWq);
			if(null != databoardCusumQuery){
				log.info("删除统计日当天的数据");
				databoardCusumQuery.deleteById(databoardCusumQuery.getId());
			}
			DataboardCusum databoardCusum = new DataboardCusum();
			//累计订单数、累计下单人数、累计交易总金额、累计服务费收入
			CusumQueryResultPo cusumPayStage = databoardCusumMapper.cusumPay(merchantId, exeDate, "01");
			if(null != cusumPayStage){
				BeanUtils.copyProperties(cusumPayStage,databoardCusum);
				if(null != cusumPayStage.getCusumServiceFee()){
					databoardCusum.setCusumServiceFee(cusumPayStage.getCusumServiceFee().add(serviceFee));
				}else{
					databoardCusum.setCusumServiceFee(serviceFee);
				}
			}
			//累计全平台订单数、累计全平台下单人数、累计全平台交易总金额
			CusumQueryResultPo cusumPayAll = databoardCusumMapper.cusumPay(merchantId, exeDate, null);
			if(null != cusumPayAll){
				databoardCusum.setCusumTotalOrderNum(cusumPayAll.getCusumOrderNum());
				databoardCusum.setCusumTotalCustNum(cusumPayAll.getCusumCustNum());
				databoardCusum.setCusumTotalGmv(cusumPayAll.getCusumGmv());
			}
			//累计授信成功用户数
			CusumQueryResultPo creditSucc = databoardCusumMapper.cusumCredit(exeDate);
			if(null != creditSucc){
				databoardCusum.setCusumCreditSuccNum(creditSucc.getCusumCreditSuccNum());
			}
			//累计签约商户数
			CusumQueryResultPo applySucc = databoardCusumMapper.cusumApply(merchantId,exeDate);
			if(null != applySucc){
				databoardCusum.setCusumContractorNum(applySucc.getCusumContractorNum());
			}
			//累计逾期订单数、累计曾违约客户数、累计逾期总金额
			CusumQueryResultPo cusumOvd = databoardCusumMapper.cusumOvd(merchantId,exeDate);
			if(null != cusumOvd){
				databoardCusum.setCusumDefCustNum(cusumOvd.getCusumDefCustNum());
				databoardCusum.setCusumOvdOrderNum(cusumOvd.getCusumOvdOrderNum());
				databoardCusum.setCusumOverdueAmt(cusumOvd.getCusumOverdueAmt());
			}
			databoardCusum.setCusumDate(dateToLocalDateTime(sdf.parse(exeDate)));
			databoardCusumMapper.insert(databoardCusum);
		}catch (Exception e){
			log.info("执行累计看板异常"+e);
		}
	}

	/**
	 * 交易看板
	 */
	public void executeTrx(String exeDate){
		log.info("开始执行交易看板数据{}",exeDate);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		try {
			QueryWrapper trxWq = new QueryWrapper();
			trxWq.eq("trx_date",exeDate);
			DataboardTrx databoardTrxQuery = databoardTrxMapper.selectOne(trxWq);
			if(null != databoardTrxQuery){
				log.info("删除统计日当天的交易数据");
				databoardTrxMapper.deleteById(databoardTrxQuery.getId());
			}
			DataboardTrx databoardTrx = new DataboardTrx();
			//首付订单数、首付订单人数、交易总金额、动销商户数
			TrxQueryResultPo trxPay = databoardTrxMapper.trxPay(merchantId,exeDate);
			if(null != trxPay){
				BeanUtils.copyProperties(trxPay,databoardTrx);
			}
			//尾款订单数、尾款订单人数
			TrxQueryResultPo trxBalpmt = databoardTrxMapper.trxBalpmt(merchantId,exeDate);
			if(null != trxBalpmt){
				databoardTrx.setBalpmtOrderNum(trxBalpmt.getBalpmtOrderNum());
				databoardTrx.setBalpmtCustNum(trxBalpmt.getBalpmtCustNum());
			}
			//交易退款总金额
			TrxQueryResultPo trxRefundTotalAmt = databoardTrxMapper.trxRefundTotalAmt(merchantId,exeDate);
			if(null != trxRefundTotalAmt){
				databoardTrx.setRefundTotalAmt(trxRefundTotalAmt.getRefundTotalAmt());
			}
			//首付退款总金额
			TrxQueryResultPo payRefundAmt = databoardTrxMapper.refundAmt(merchantId,exeDate,"00");
			if(null != payRefundAmt){
				databoardTrx.setPayRefundAmt(payRefundAmt.getPayRefundAmt());
			}
			// 尾款退款总金额
			TrxQueryResultPo balpmtRefundAmt = databoardTrxMapper.refundAmt(merchantId,exeDate,"01");
			if(null != balpmtRefundAmt){
				databoardTrx.setBalpmtRefundAmt(balpmtRefundAmt.getPayRefundAmt());
			}
			//新授信用户交易数
			TrxQueryResultPo newCreditOrder = databoardTrxMapper.newCreditOrder(merchantId,exeDate);
			if(null != newCreditOrder){
				databoardTrx.setNewCustOrderNum(newCreditOrder.getNewCustOrderNum());
			}
			databoardTrx.setTrxDate(dateToLocalDateTime(sdf.parse(exeDate)));
			databoardTrxMapper.insert(databoardTrx);
		}catch (Exception e){
			log.info("执行交易看板异常"+e);
		}
	}

	/**
	 * 商户明细看板、商户交易看板
	 * @param exeDate
	 */
	public void executeMchDetail(String exeDate){
		log.info("开始执行商户明细看板数据{}",exeDate);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		try {
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("mch_detail_date",exeDate);
			List<DataboardMchDetail> databoardMchDetailQuery = databoardMchDetailMapper.selectList(queryWrapper);
			if(!databoardMchDetailQuery.isEmpty()){
				log.info("删除统计日当天的商户明细看板数据");
				for(DataboardMchDetail databoardMchDetail:databoardMchDetailQuery){
					databoardMchDetailMapper.deleteById(databoardMchDetail.getId());
				}
			}
			//查询签约商户
			List<AcctLogApply> acctLogApplyList = databoardMchDetailMapper.queryAcct(merchantId,exeDate,"M");
			if(acctLogApplyList.isEmpty()){
				log.info("无签约商户");
				return;
			}
			for(AcctLogApply acctLogApply:acctLogApplyList){
				DataboardMchDetail databoardMchDetail = new DataboardMchDetail();
				log.info("统计{}{}商户的明细数据",acctLogApply.getBlngSrcName(),acctLogApply.getBlngSrcId());
				databoardMchDetail.setMerchantId(acctLogApply.getBlngSrcId());
				databoardMchDetail.setMerchantName(acctLogApply.getBlngSrcName());
				//查询商户主体名称
				QueryWrapper mainNameWq = new QueryWrapper();
				mainNameWq.eq("organ_id",acctLogApply.getBlngSrcId());
				CoreOrganInfo coreOrganInfo = coreOrganInfoMapper.selectOne(mainNameWq);
				if(null == coreOrganInfo){
					log.info("查询商户主体名称失败");
					continue;
				}
				if("00".equals(coreOrganInfo.getUserType())){//企业
					//企业信息
					QueryWrapper organExpInfoQuery = new QueryWrapper();
					organExpInfoQuery.eq("organ_id",acctLogApply.getBlngSrcId());
					organExpInfoQuery.in("param_name","CorporationInfo");
					List<CoreOrganExpandInfo> organExpInfoList = coreOrganExpandInfoMapper.selectList(organExpInfoQuery);
					if(organExpInfoList.isEmpty()){
						continue;
					}
					for(CoreOrganExpandInfo organExpInfo:organExpInfoList){
						if("CorporationInfo".equals(organExpInfo.getParamName())){
//							CorporationInfo corporationInfo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpInfo.getParamValue()), CorporationInfo.class);
//							databoardMchDetail.setMerchantMainName(corporationInfo.getCorporationName());
						}
					}
				}else if("01".equals(coreOrganInfo.getUserType())){
					//个人信息
					QueryWrapper organExpInfoQuery = new QueryWrapper();
					organExpInfoQuery.eq("organ_id",acctLogApply.getBlngSrcId());
					organExpInfoQuery.in("param_name","RetailerBussInfo");
					List<CoreOrganExpandInfo> organExpInfoList = coreOrganExpandInfoMapper.selectList(organExpInfoQuery);
					if(organExpInfoList.isEmpty()){
						continue;
					}
					for(CoreOrganExpandInfo organExpInfo:organExpInfoList){
						if("RetailerBussInfo".equals(organExpInfo.getParamName())){
//							RetailerBussPo retailerBussPo = JSONUtil.toBean(JSONUtil.toJsonStr(organExpInfo.getParamValue()), RetailerBussPo.class);
//							databoardMchDetail.setMerchantMainName(retailerBussPo.getRetailerName());
						}
					}
				}
				String ydayExeDate = DateUtils.subtractDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyMMdd")),1,DateUtils.STYLE_YYYYMMDD);
				if(ydayExeDate.equals(exeDate)){
					log.info("执行日期等于当前日期，则查询服务费费率、返佣费率、商户授信额度、商户额度有效期、商户可用额度、商户回购未偿率");
					//查询商户服务费费率
					QueryWrapper serviceFeeWq = new QueryWrapper();
					serviceFeeWq.eq("blng_src_type","M");
					serviceFeeWq.eq("blng_src_id",acctLogApply.getBlngSrcId());
					serviceFeeWq.eq("type","01");
					serviceFeeWq.eq("STATUS", "00");
					serviceFeeWq.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
					CalcCostRule calcCostRule = calcCostRuleMapper.selectOne(serviceFeeWq);
					if(null == calcCostRule){
						log.info("商户未配置服务费费率");
					}else{
						databoardMchDetail.setServiceFee(calcCostRule.getFormula().substring(4));//服务费费率
						databoardMchDetail.setRakeBakeFee("0");//返佣费率
					}
					//查询商户授信信息
					MchDetailResultPo creditInfo = databoardMchDetailMapper.creditQuery(acctLogApply.getBlngSrcId());
					if(null == creditInfo){
						log.info("该商户无授信信息");
					}else{
						databoardMchDetail.setUsableQuota(creditInfo.getUsableQuota());
						databoardMchDetail.setDefaultQuota(creditInfo.getDefaultQuota());
						databoardMchDetail.setInvalidTime(creditInfo.getInvalidTime());
					}
				}
				//商户交易订单数、商户交易金额、交易客户数
				MchDetailResultPo mchPay = databoardMchDetailMapper.mchPay(acctLogApply.getBlngSrcId(),exeDate);
				if(null != mchPay){
					databoardMchDetail.setPayOrderNum(mchPay.getPayOrderNum());
					databoardMchDetail.setPayCustNum(mchPay.getPayCustNum());
					databoardMchDetail.setPayTotalAmt(mchPay.getPayTotalAmt());
					databoardMchDetail.setServiceFeeIncome(mchPay.getServiceFeeIncome());
				}
				//商户退款订单数,商户退款金额
				MchDetailResultPo mchRefund = databoardMchDetailMapper.mchRefund(acctLogApply.getBlngSrcId(),exeDate);
				if(null != mchRefund){
					databoardMchDetail.setRefundOrderNum(mchRefund.getRefundOrderNum());
					databoardMchDetail.setRefundTotalAmt(mchRefund.getRefundTotalAmt());
				}
				//商户线上订单数
				MchDetailResultPo mchOnlineOrder = databoardMchDetailMapper.mchOnlineOrder(acctLogApply.getBlngSrcId(),exeDate);
				if(null != mchOnlineOrder){
					databoardMchDetail.setOnlineOrderNum(mchOnlineOrder.getOnlineOrderNum());
				}
				//商户门店订单数 商户门店动销数
				MchDetailResultPo mchStoreOrder = databoardMchDetailMapper.mchStoreOrder(acctLogApply.getBlngSrcId(),exeDate);
				if(null != mchStoreOrder){
					databoardMchDetail.setStoreOrderNum(mchStoreOrder.getStoreOrderNum());
					databoardMchDetail.setStoreMovepinNum(mchStoreOrder.getStoreMovepinNum());
				}
				//TODO 商户逾期AR回购未偿金额
				MchDetailResultPo mchBaybackAmt = databoardMchDetailMapper.mchBaybackAmt(acctLogApply.getBlngSrcId(),exeDate);
				if(null != mchBaybackAmt){
					databoardMchDetail.setMchOvdOrderAmt(mchBaybackAmt.getMchOvdOrderAmt());
				}

				databoardMchDetail.setMchDetailDate(dateToLocalDateTime(sdf.parse(exeDate)));
				databoardMchDetailMapper.insert(databoardMchDetail);
			}
		}catch (Exception e){
			log.error("执行商户明细看板异常"+e);
		}
	}

	/**
	 * 金融监控看板
	 */
	public void executeFinanceControl(String exeDate){
		log.info("开始执行金融监控看板数据{}",exeDate);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		try{
			QueryWrapper fcWq = new QueryWrapper();
			fcWq.eq("finance_control_date",exeDate);
			DataboardFinanceControl financeControlQuery = financeControlMapper.selectOne(fcWq);
			if(null != financeControlQuery){
				log.info("删除统计日当天的金融监控看板数据");
				financeControlMapper.deleteById(financeControlQuery.getId());
			}
			//查询签约资方
			List<AcctLogApply> acctLogApplyList = databoardMchDetailMapper.queryAcct(null,exeDate,"F");
			if(acctLogApplyList.isEmpty()){
				log.info("无签约资方");
				return;
			}
			for(AcctLogApply acctLogApply:acctLogApplyList){
				DataboardFinanceControl databoardFinanceControl = new DataboardFinanceControl();
				String funderId = acctLogApply.getBlngSrcId();
				databoardFinanceControl.setFunderId(funderId);
				databoardFinanceControl.setFunderName(acctLogApply.getBlngSrcName());
				log.info("统计{}{}资方的明细数据",acctLogApply.getBlngSrcName(),funderId);
				//放款总金额
				FinanceControlQueryResultPo loanTotalAmt = financeControlMapper.loanTotalAmt(funderId,merchantId,exeDate);
				if(null != loanTotalAmt){
					databoardFinanceControl.setLoanTotalAmt(loanTotalAmt.getLoanTotalAmt());
				}
				//回款总金额
				String repayAmt = financeControlMapper.repayAmt(funderId,merchantId,exeDate);
				if(StringUtils.isNotEmpty(repayAmt)){
					databoardFinanceControl.setReturnTotalAmt(new BigDecimal(repayAmt));
				}
				String refundAmt = financeControlMapper.refundAmt(funderId,merchantId,exeDate);
				if(StringUtils.isNotEmpty(refundAmt)){
					if(null != databoardFinanceControl.getReturnTotalAmt()){
						databoardFinanceControl.setReturnTotalAmt(databoardFinanceControl.getReturnTotalAmt().add(new BigDecimal(refundAmt)));
					}else{
						databoardFinanceControl.setReturnTotalAmt(new BigDecimal(refundAmt));
					}
				}

				String yExeDate = DateUtils.subtractDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyMMdd")),1,DateUtils.STYLE_YYYYMMDD);
				//查昨日
				if(yExeDate.equals(exeDate)){
					//在贷余额
					FinanceControlQueryResultPo onloanTotalAmt = financeControlMapper.ydayonloanTotalAmt(funderId,merchantId,exeDate);
					if(null != onloanTotalAmt){
						databoardFinanceControl.setOnloanTotalAmt(onloanTotalAmt.getOnloanTotalAmt());
					}
					//当日在逾期状态订单数、在逾期状态总金额
					FinanceControlQueryResultPo todayOvdNum = financeControlMapper.ydaytodayOvdNum(funderId,merchantId,exeDate);
					if(null != todayOvdNum){
						databoardFinanceControl.setTodayOvdOrderNum(todayOvdNum.getTodayOvdOrderNum());
						databoardFinanceControl.setOverdueStatusAmt(todayOvdNum.getOverdueStatusAmt());
					}
				}else{
					//在贷余额
					FinanceControlQueryResultPo onloanTotalAmt = financeControlMapper.onloanTotalAmt(funderId,merchantId,exeDate);
					if(null != onloanTotalAmt){
						databoardFinanceControl.setOnloanTotalAmt(onloanTotalAmt.getOnloanTotalAmt());
					}
					//当日在逾期状态订单数、在逾期状态总金额
					FinanceControlQueryResultPo todayOvdNum = financeControlMapper.todayOvdNum(funderId,merchantId,exeDate);
					if(null != todayOvdNum){
						databoardFinanceControl.setTodayOvdOrderNum(todayOvdNum.getTodayOvdOrderNum());
						databoardFinanceControl.setOverdueStatusAmt(todayOvdNum.getOverdueStatusAmt());
					}
				}
				//提前还款订单数、提前还款订单人数
				FinanceControlQueryResultPo earlyRepay = financeControlMapper.earlyRepay(funderId,merchantId,exeDate);
				if(null != earlyRepay){
					databoardFinanceControl.setPrepayOrderNum(earlyRepay.getPrepayOrderNum());
					databoardFinanceControl.setPrepayCustNum(earlyRepay.getPrepayCustNum());
				}
				//当日提前清账数、当日提前清账人数
				FinanceControlQueryResultPo earlyClear = financeControlMapper.earlyClear(funderId,merchantId,exeDate);
				if(null != earlyClear){
					databoardFinanceControl.setTodayEarlyclearNum(earlyClear.getTodayEarlyclearNum());
					databoardFinanceControl.setTodayEarlyclearCustNum(earlyClear.getTodayEarlyclearCustNum());
				}
				//当日逾期订单数、当日逾期订单人数、当日逾期总金额
				String ydayExeDate = DateUtils.subtractDate(exeDate,1,DateUtils.STYLE_YYYYMMDD);
				//TODO
//				List<CrRepaymentPlan> repaymentPlanList = financeControlMapper.repaymentList(funderId,merchantId,ydayExeDate);
				List<CrRepaymentPlan> repaymentPlanList = null;
				if(repaymentPlanList.isEmpty()){
					log.info("当日无逾期订单");
				}else{
					BigDecimal ovdTotalAmt = BigDecimal.ZERO;
					Integer ovdOrderNum = 0;
					Integer ovdCustNum = 0;
					List<String> cust = new ArrayList<>();
					for(CrRepaymentPlan repaymentPlan:repaymentPlanList){
						ovdTotalAmt = ovdTotalAmt.add(repaymentPlan.getPlanRepayAmt());
						//查询该订单是否逾期过 TODO
//						List<CrRepaymentPlan> ovdOrderRepayList = financeControlMapper.ovdOrder(repaymentPlan.getPayOrderId(), String.valueOf(repaymentPlan.getCurrentDay()),null,null);
						List<CrRepaymentPlan> ovdOrderRepayList = null;
						if(ovdOrderRepayList.isEmpty()){
							ovdOrderNum = ovdOrderNum+1;
						}
						boolean flag = true;
						for(int i=0;i<cust.size();i++){
							if(repaymentPlan.getCustomerId().equals(cust.get(i))){
								flag = false;
							}
						}
						//查询该客户是否逾期过
						if(flag){
							//TODO
//							List<CrRepaymentPlan> ovdCustRepayList = financeControlMapper.ovdOrder(null, null, repaymentPlan.getCustomerId(), String.valueOf(repaymentPlan.getPlanRepayDate()));
							List<CrRepaymentPlan> ovdCustRepayList= null;
							if(ovdCustRepayList.isEmpty()){
								ovdCustNum = ovdCustNum+1;
							}
							cust.add(repaymentPlan.getCustomerId());
						}
					}
					databoardFinanceControl.setOvdTotalAmt(ovdTotalAmt);
					databoardFinanceControl.setOvdOrderNum(ovdOrderNum);
					databoardFinanceControl.setOvdCustNum(ovdCustNum);
				}
				//累计放款金额
				FinanceControlQueryResultPo cusumLoanAmt = financeControlMapper.cusumLoanTotalAmt(funderId,merchantId,exeDate);
				if(null != cusumLoanAmt){
					databoardFinanceControl.setCusumLoanAmt(cusumLoanAmt.getCusumLoanAmt());
				}
				//累计逾期总金额
				FinanceControlQueryResultPo cusumOvdTotalAmt = financeControlMapper.cusumOvdTotalAmt(funderId,merchantId,exeDate);
				if(null != cusumOvdTotalAmt){
					databoardFinanceControl.setCusumOverdueAmt(cusumOvdTotalAmt.getCusumOverdueAmt());
				}
				//当日逾期还款订单数、当日逾期还款订单人数、当日逾期还款金额
				FinanceControlQueryResultPo ovdRepay = financeControlMapper.ovdRepay(funderId,merchantId,exeDate);
				if(null != ovdRepay){
					databoardFinanceControl.setOvdRepayOrderNum(ovdRepay.getOvdRepayOrderNum());
					databoardFinanceControl.setOvdRepayCustNum(ovdRepay.getOvdRepayCustNum());
					databoardFinanceControl.setOvdRepayAmt(ovdRepay.getOvdRepayAmt());
				}
				//累计提前清账数
				FinanceControlQueryResultPo cusumEarlyclear = financeControlMapper.cusumEarlyclear(funderId,merchantId,exeDate);
				if(null != cusumEarlyclear){
					databoardFinanceControl.setCusumEarlyclearNum(cusumEarlyclear.getCusumEarlyclearNum());
				}
				//累计回购金额
				FinanceControlQueryResultPo baybackAmt = financeControlMapper.baybackAmt(funderId,merchantId,exeDate);
				if(null != baybackAmt){
					databoardFinanceControl.setCusumBuybackAmt(baybackAmt.getCusumBuybackAmt());
				}
				//当日需回购金额
				String sixDate = DateUtils.subtractDate(exeDate,6,DateUtils.STYLE_YYYYMMDD);
//				List<CrRepaymentPlan> repayList = financeControlMapper.repaymentBayBack(funderId,merchantId,sixDate,exeDate);
				//TODO
				List<CrRepaymentPlan> repayList = null;
				if(repayList.isEmpty()){
					log.info("无当日需回购订单");
				}else{
					//查询该订单是否首次逾期超6天
					BigDecimal tadayBaybackAmt = BigDecimal.ZERO;
					for(CrRepaymentPlan repaymentPlan:repayList) {
						Boolean flag = true;
						//查询该订单是否之前退款了
						OrderLogRefund orderLogRefund = financeControlMapper.orderLogRefund(exeDate,repaymentPlan.getPayOrderId());
						if(null != orderLogRefund){
							flag=false;
						}else{
							//查询该订单是否逾期过 TODO
//							List<CrRepaymentPlan> ovdOrderRepayList = financeControlMapper.ovdOrder(repaymentPlan.getPayOrderId(), String.valueOf(repaymentPlan.getCurrentDay()), null, null);
							List<CrRepaymentPlan> ovdOrderRepayList = null;
							if (ovdOrderRepayList.isEmpty()) {
								log.info("该订单在当日首次逾期");
							}else{
								for(CrRepaymentPlan repayPlan: ovdOrderRepayList){
									if(repayPlan.getOverdueDay()>5){
										flag=false;
										break;
									}
								}
							}
						}
						if(flag){
							//查询当日需回购金额
							String baybackamt = financeControlMapper.todayBaybackAmt(repaymentPlan.getPayOrderId(), String.valueOf(repaymentPlan.getCurrentDay()));
							if(StringUtils.isNotEmpty(baybackamt)){
								tadayBaybackAmt = tadayBaybackAmt.add(new BigDecimal(baybackamt));
							}
						}
					}
					databoardFinanceControl.setTodayBuybackAmt(tadayBaybackAmt);
				}
				//查询当日在逾期状态金额
//				FinanceControlQueryResultPo ovdAmt =financeControlMapper.onOvdAmt(funderId,merchantId,exeDate);
//				if(null != ovdAmt){
//					databoardFinanceControl.setOverdueStatusAmt(ovdAmt.getOverdueStatusAmt());
//				}

				databoardFinanceControl.setFinanceControlDate(dateToLocalDateTime(sdf.parse(exeDate)));
				financeControlMapper.insert(databoardFinanceControl);
			}
		}catch (Exception e){
			log.error("执行金融监控看板数据异常"+e);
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
