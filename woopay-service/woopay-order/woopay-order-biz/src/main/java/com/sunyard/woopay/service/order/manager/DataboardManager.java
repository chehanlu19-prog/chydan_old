package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.EarlyRepayReqDto;
import com.sunyard.woopay.credit.dto.req.UserCreditQueryReqDto;
import com.sunyard.woopay.credit.dto.resp.EarlyRepayRespDto;
import com.sunyard.woopay.credit.dto.resp.UserCreditQueryRespDto;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.dto.QueryFeeReqDto;
import com.sunyard.woopay.service.calc.dto.QueryFeeRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CoreOrganQueryDto;
import com.sunyard.woopay.service.core.dto.resp.CoreOrganResultDto;
import com.sunyard.woopay.service.order.dto.req.DataboradUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.service.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @description:更新看板
 * @author: ali.lv
 * @create: 2022/4/28 1:50 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class DataboardManager {

	private final DataboardCusumService databoardCusumService;
	private final DataboardTrxService databoardTrxService;
	private final DataboardFinanceControlService financeControlService;
	private final DataboardMchDetailService databoardMchDetailService;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;

	@Autowired
	private IntoFeign intoFeign;
	@Autowired
	private CoreFeign coreFeign;
	@Autowired
	private TxnBaseFeign txnBaseFeign;

	/**
	 * 支付成功更新看板数据
	 * @param
	 */
	public void payUpdate(PayResultnNotifyReqDto reqDto){
		try {
			log.info("支付成功更新看板数据");
			//累计看板
			DataboardCusum databoardCusum = new DataboardCusum();
			//交易看板
			DataboardTrx databoardTrx = new DataboardTrx();
			//金融监控看板
			DataboardFinanceControl financeControl = new DataboardFinanceControl();
			//商户看板
			DataboardMchDetail databoardMchDetail = new DataboardMchDetail();

			OrderLogPay orderLogPay = orderLogPayService.getById(reqDto.getOrderId());
			if(null == orderLogPay){
				log.info("查询源支付订单失败");
				return;
			}

			//查询客户是否首次支付下单支付成功
			List<OrderLogPay> custPay = orderLogPayService.custFirstPay(orderLogPay.getCustomerId(),null,OrderStatusEnum.PAY_SUCCESS.getCode(),null,null,null);
			if(custPay.isEmpty()){
				log.info("查询客户是否首次支付下单成功失败");
				return;
			}
			if(custPay.size() == 1){
				log.info("该客户首次下单支付成功");
				databoardCusum.setCusumTotalCustNum(1);//累计全平台下单人数
			}

			//全额付订单
			if(BizTypeEnum.ALL.getCode().equals(orderLogPay.getBizType())){
				databoardCusum.setCusumTotalOrderNum(1);//累计全平台订单数
				databoardCusum.setCusumTotalGmv(orderLogPay.getOrderSumAmt());//累计全平台交易总金额
			}
			//分期付订单
			if(BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType())){
				//累计看板
				databoardCusum.setCusumOrderNum(1);//累计下单数
				//查询客户是否首次分期付下单支付成功
				List<OrderLogPay> custStagePay = orderLogPayService.custFirstPay(orderLogPay.getCustomerId(),null,OrderStatusEnum.PAY_SUCCESS.getCode(),BizTypeEnum.STAGE.getCode(),null,null);
				if(custStagePay.isEmpty()){
					log.info("查询客户是否首次分期付下单成功失败");
					return;
				}
				if(custStagePay.size() == 1){
					log.info("该客户首次分期付下单支付成功");
					databoardCusum.setCusumCustNum(1);//累计下单人数
				}
				databoardCusum.setCusumGmv(orderLogPay.getOrderSumAmt());//累计交易总金额
				databoardCusum.setCusumServiceFee(orderLogPay.getPlatFeeAmt());//累计服务费收

				//交易看板
				databoardTrx.setPayOrderNum(1);
				//查询该客户是否在当日首次下单成功
				List<OrderLogPay> custStageTodayPay = orderLogPayService.custFirstPay(orderLogPay.getCustomerId(),null,OrderStatusEnum.PAY_SUCCESS.getCode(),BizTypeEnum.STAGE.getCode(),LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),null);
				if(custStageTodayPay.isEmpty()){
					log.info("查询客户是否首次分期付下单成功失败");
					return;
				}
				if(custStageTodayPay.size() == 1){
					log.info("该客户当日首次分期付下单支付成功");
					databoardTrx.setPayCustNum(1);
				}
				databoardTrx.setTrxTotalAmt(orderLogPay.getOrderSumAmt());
				//查询该商户是否是当日首次发生交易
				List<OrderLogPay> mchStageTodayPay = orderLogPayService.custFirstPay(null,orderLogPay.getMerchantId(),OrderStatusEnum.PAY_SUCCESS.getCode(),BizTypeEnum.STAGE.getCode(),LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),null);
				if(mchStageTodayPay.isEmpty()){
					log.info("查询商户当日是否首次动销失败");
					return;
				}
				if(mchStageTodayPay.size() == 1){
					log.info("该客户当日首次动销");
					databoardTrx.setMovepinContractorNum(1);
				}
				//查询该客户是否是当日授信成功的用户
				R userCreditResult = intoFeign.userCreditQuery(UserCreditQueryReqDto.build("C",orderLogPay.getCustomerId()));
				if(userCreditResult.isFail() || null == userCreditResult.getData()){
					log.info("查询用户授信信息失败");
				}
				UserCreditQueryRespDto userCreditQueryRespDto = (UserCreditQueryRespDto) userCreditResult.getData();
				if(userCreditQueryRespDto.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMdd")).equals(LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")))){
					log.info("该用户在当日授信成功");
					databoardTrx.setNewCustOrderNum(1);
				}
				databoardTrx.setTrxDate(LocalDateTime.now());
				//TODO 更新交易看板
				databoardTrxService.saveOrUpdate(databoardTrx,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));

				//金融监控看板
				financeControl.setFunderId(orderLogPay.getFunderId());//资方编号
				financeControl.setFunderName(orderLogPay.getFunderName());//资方名称
				financeControl.setLoanTotalAmt(orderLogPay.getFunderPayAmt());//放款总金额
				financeControl.setFinanceControlDate(LocalDateTime.now());//金融监控日期
				//TODO 更新金融金控看板
				financeControlService.saveOrUpdate(financeControl,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));

				//更新商户交易看板
				DataboardMchDetail mchDetailExist = mchDetailExist(orderLogPay.getMerchantId());
				if(null != mchDetailExist){
					BeanUtils.copyProperties(mchDetailExist,databoardMchDetail);
				}
				databoardMchDetail.setPayOrderNum(1);//交易订单数
				databoardMchDetail.setPayTotalAmt(orderLogPay.getOrderSumAmt());//交易总金额
				databoardMchDetail.setServiceFeeIncome(orderLogPay.getPlatFeeAmt());//服务费收入
				//查询该客户是否在当日首次在该商户下下单成功
				List<OrderLogPay> custMchTodayPay = orderLogPayService.custFirstPay(orderLogPay.getCustomerId(),orderLogPay.getMerchantId(),OrderStatusEnum.PAY_SUCCESS.getCode(),BizTypeEnum.STAGE.getCode(),LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),null);
				if(custMchTodayPay.isEmpty()){
					log.info("查询该客户是否在当日首次在该商户下下单失败");
					return;
				}
				if(custMchTodayPay.size() == 1){
					databoardMchDetail.setPayCustNum(1);//交易客户数
				}
				if(BizScenesEnum.ONLINE.getCode().equals(orderLogPay.getBizScenes())){//线上支付
					databoardMchDetail.setOnlineOrderNum(1);//线上订单数
				}
				if(BizScenesEnum.PASSIVE_SCAN.getCode().equals(orderLogPay.getBizScenes()) || BizScenesEnum.INITIATIVE_SCAN_DYNAMIC.getCode().equals(orderLogPay.getBizScenes())
						|| BizScenesEnum.INITIATIVE_SCAN_STATIC.getCode().equals(orderLogPay.getBizScenes())){//线下支付
					databoardMchDetail.setStoreOrderNum(1);//门店订单数
				}
				//查询商户门店今日是否有动销
				List<OrderLogPay> storeFirstPay = orderLogPayService.storeFirstPay(orderLogPay.getMerchantId(),orderLogPay.getStoreId(),OrderStatusEnum.PAY_SUCCESS.getCode(),BizTypeEnum.STAGE.getCode(),LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")) );
				if(storeFirstPay.isEmpty()){
					log.info("查询商户门店今日是否有动销失败");
					return;
				}
				if(storeFirstPay.size() == 1){
					databoardMchDetail.setStoreMovepinNum(1);//门店动销数
				}
				//TODO 更新商户明细看板
				databoardMchDetail.setMchDetailDate(LocalDateTime.now());
				databoardMchDetailService.saveOrUpdate(databoardMchDetail,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			}
			//TODO 更新累计看板
			databoardCusum.setCusumDate(LocalDateTime.now());
			databoardCusumService.saveOrUpdate(databoardCusum,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		} catch (Exception e) {
			log.info("支付成功后更新看板数据异常{}",e);
		}
	}

	/**
	 * 还款成功更新看板数据
	 */
	public void repayUpdate(PayResultnNotifyReqDto reqDto){
		try {
			log.info("还款成功更新看板数据");
			//累计看板
			DataboardCusum databoardCusum = new DataboardCusum();
			//交易看板
			DataboardTrx databoardTrx = new DataboardTrx();
			//金融监控看板
			DataboardFinanceControl financeControlSum = new DataboardFinanceControl();
			//商户看板
			DataboardMchDetail databoardMchDetail = new DataboardMchDetail();

			//查询当日在逾期状态订单数
			List<OrderLogPay> ovdOrderNumList = orderLogPayService.todayOvdOrder();
			databoardCusum.setTodayOvdOrderNum(ovdOrderNumList.size());//当日在逾期状态订单数

			//通过订单号查询还款订单列表
			QueryWrapper Wrapper = new QueryWrapper();
			Wrapper.eq("prnt_order_id",reqDto.getOrderId());
			List<OrderLogPay> orderLogList =orderLogPayService.list(Wrapper);
			if(orderLogList.isEmpty()){
				log.info("查询所有还款订单失败");
				return;
			}

			EarlyRepayReqDto earlyRepayReqDto = new EarlyRepayReqDto();
			List<EarlyRepayReqDto.RepayPlanList> repayPlanLists = new ArrayList<>();
			BigDecimal repayAmt = BigDecimal.ZERO;
			for (OrderLogPay orderLogPay:orderLogList) {
				if(orderLogPay.getOrderId().equals(orderLogPay.getPrntOrderId())){
					log.info("该订单为父订单");
					databoardTrx.setBalpmtOrderNum(1);//尾款订单数
					//查询该客户是当日还款首次
					List<OrderLogPay> custFirstRepay = orderLogPayService.custFirstPay(orderLogPay.getCustomerId(),null,OrderStatusEnum.PAY_SUCCESS.getCode(),BizTypeEnum.REPAY.getCode(),null,orderLogPay.getOrderId());
					if(custFirstRepay.isEmpty()){
						log.info("查询该客户今日首次还款失败");
						return;
					}
					if(custFirstRepay.size() == 1){
						databoardTrx.setBalpmtCustNum(1);//尾款订单人数
					}
					//更新交易看板数据
					databoardTrx.setTrxDate(LocalDateTime.now());
					databoardTrxService.saveOrUpdate(databoardTrx,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
					continue;
				}
				EarlyRepayReqDto.RepayPlanList repayPlan = new EarlyRepayReqDto.RepayPlanList();
				repayPlan.setRepayPlanId(orderLogPay.getRepayPlanId());
				repayPlan.setPayOrderId(orderLogPay.getRepayOriOrderId());
				repayPlanLists.add(repayPlan);

				financeControlSum.setFunderName(orderLogPay.getFunderName());
				financeControlSum.setFunderId(orderLogPay.getFunderId());
				repayAmt = repayAmt.add(orderLogPay.getOrderSumAmt());
			}
			earlyRepayReqDto.setRepayPlanList(repayPlanLists);
			log.info("查询订单/还款计划是否提前还款入参{}",earlyRepayReqDto);
			R earlyRepayResult = intoFeign.earlyRepay(earlyRepayReqDto);
			if(earlyRepayResult.isFail() || null == earlyRepayResult.getData()){
				log.info("查询订单/还款计划是否提前还款异常");
				return;
			}
			log.info("查询订单/还款计划是否提前还款出参{}",earlyRepayResult.getData());
			EarlyRepayRespDto earlyRepayRespDto = (EarlyRepayRespDto) earlyRepayResult.getData();

			//该订单是提前清账订单
			if(null != earlyRepayRespDto.getIsAdvanceCleanOrder() && earlyRepayRespDto.getIsAdvanceCleanOrder()){
				financeControlSum.setTodayEarlyclearNum(1);//当日提前清账订单数
				databoardCusum.setCusumEarlyclearNum(1);//累计提前清账数
			}
			//该订单是提前还款订单
			if(null != earlyRepayRespDto.getIsPrepayOrder() && earlyRepayRespDto.getIsPrepayOrder()){
				financeControlSum.setPrepayOrderNum(1);//提前还款订单数
			}
			//该订单是逾期还款订单
			if(null != earlyRepayRespDto.getIsOvdRepayOrder() && earlyRepayRespDto.getIsOvdRepayOrder()){
				financeControlSum.setOvdRepayOrderNum(1);//当日逾期还款订单数
				financeControlSum.setOvdRepayCustNum(1);//当日逾期还款订单人数
				financeControlSum.setOvdRepayAmt(repayAmt);//当日逾期还款总金额
			}
			if(null != earlyRepayRespDto.getIsPrepayCust() && earlyRepayRespDto.getIsPrepayCust()){
				financeControlSum.setPrepayCustNum(1);//提前还款订单人数
			}
			financeControlSum.setReturnTotalAmt(repayAmt);//回款总金额
			financeControlSum.setFinanceControlDate(LocalDateTime.now());//金融监控日期
			//TODO 更新数据看板
			databoardCusum.setCusumDate(LocalDateTime.now());
			databoardCusumService.saveOrUpdate(databoardCusum,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			financeControlSum.setFinanceControlDate(LocalDateTime.now());
			financeControlService.saveOrUpdate(financeControlSum,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		} catch (Exception e) {
			log.info("还款成功后更新看板数据异常{}",e);
		}
	}

	/**
	 * 退款成功更新看板数据
	 */
	public void refundUpdate(String refundId){
		try {
			log.info("退款成功后更新看板数据入参{}",refundId);
			//交易看板
			DataboardTrx databoardTrx = new DataboardTrx();
			//金融监控看板
			DataboardFinanceControl financeControl = new DataboardFinanceControl();
			//商户看板
			DataboardMchDetail databoardMchDetail = new DataboardMchDetail();
			//根据退款订单号查询所有子退款订单
			QueryWrapper refundOrderWq = new QueryWrapper();
			refundOrderWq.eq("prnt_refund_id",refundId);
			List<OrderLogRefund> logRefundList = orderLogRefundService.list(refundOrderWq);
			if(logRefundList.isEmpty()){
				log.info("查询所有还款子单失败");
				return;
			}

			BigDecimal repayAmt = BigDecimal.ZERO;//尾款退款总金额
			for(OrderLogRefund logRefund:logRefundList){
				if(logRefund.getRefundId().equals(logRefund.getPrntRefundId())){
					log.info("该订单为父退款订单");
					databoardTrx.setRefundTotalAmt(logRefund.getOrderSumAmt());//交易退款总金额
					financeControl.setFunderId(logRefund.getFunderId());//资方编号
					databoardMchDetail.setRefundTotalAmt(logRefund.getOrderSumAmt());//商户退款金额
					databoardMchDetail.setRefundOrderNum(1);//商户退款订单数
					databoardMchDetail.setMerchantId(logRefund.getMerchantId());//商户编号
					databoardMchDetail.setMchDetailDate(LocalDateTime.now());
					DataboardMchDetail mchDetailExist = mchDetailExist(logRefund.getMerchantId());
					if(null != mchDetailExist){
						BeanUtils.copyProperties(mchDetailExist,databoardMchDetail);
					}
					databoardMchDetailService.saveOrUpdate(databoardMchDetail,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
					continue;
				}
				if(RefundTypeEnum.PAY.getCode().equals(logRefund.getRefundType())){//退支付
					databoardTrx.setPayRefundAmt(logRefund.getOrderShRefundAmt());//首付退款总金额
				}else{
					repayAmt = repayAmt.add(logRefund.getOrderShRefundAmt());
				}
			}
			databoardTrx.setBalpmtRefundAmt(repayAmt);//尾款退款总金额
			databoardTrx.setTrxDate(LocalDateTime.now());
			databoardTrxService.saveOrUpdate(databoardTrx,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			financeControl.setRefundTotalAmt(databoardTrx.getRefundTotalAmt().subtract(databoardTrx.getPayRefundAmt()));//资方退款总金额
			financeControl.setFinanceControlDate(LocalDateTime.now());
			financeControlService.saveOrUpdate(financeControl,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		}catch (Exception e){
			log.info("退款成功后更新看板数据异常{}",e);
		}
	}

	/**
	 * 逾期跑批后更新看板数据
	 */
	public R saveOrUpdateDataBoard(DataboradUpdateReqDto req){
		try {
			log.info("逾期跑批后更新看板数据");
			req.validateParam();
			if(null != req.getDataboardCusum()){
				log.info("更新累计看板数据");
				databoardCusumService.saveOrUpdate(req.getDataboardCusum(),LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			}
			if(!req.getDataboardMchDetail().isEmpty()){
				log.info("更新商户看板数据");
				for(DataboardMchDetail mchDetail: req.getDataboardMchDetail()){
					DataboardMchDetail mchDetailExist = mchDetailExist(mchDetail.getMerchantId());
					if(null != mchDetailExist){
						mchDetailExist.setMchOvdOrderAmt(mchDetail.getMchOvdOrderAmt());//逾期6天未偿金额
						mchDetailExist.setMchDetailDate(LocalDateTime.now());
						BeanUtils.copyProperties(mchDetailExist,mchDetail);
					}
					databoardMchDetailService.saveOrUpdate(mchDetail,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
				}
			}
			if(!req.getFinanceControlList().isEmpty()){
				log.info("更新金融监控看板数据");
				for(DataboardFinanceControl financeControl: req.getFinanceControlList()){
					financeControlService.saveOrUpdate(financeControl,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
				}
			}
			return R.ok();
		} catch (Exception e) {
			log.info("逾期跑批后更新看板数据异常{}",e);
			return R.failed("逾期跑批后更新看板数据异常");
		}
	}

	/**
	 * 查询商户费率
	 */
	public String serviceFee(String merchantId,String type){
		log.info("查询商户费率");
		QueryFeeReqDto queryFeeReqDto = new QueryFeeReqDto();
		queryFeeReqDto.setBlingSrcType("M");
		queryFeeReqDto.setBlingSrcId(merchantId);
		queryFeeReqDto.setType(type);
		R feeResult = txnBaseFeign.feeQuery(queryFeeReqDto);
		if(feeResult.isFail() || null == feeResult.getData()){
			log.info("查询商户费率失败");
			return null;
		}
		QueryFeeRespDto queryFeeRespDto = (QueryFeeRespDto) feeResult.getData();
		if(StringUtils.isEmpty(queryFeeRespDto.getFormula())){
			return null;
		}
		return queryFeeRespDto.getFormula().substring(4);//从第4个字符开始截取
	}

	/**
	 * 判断商户当日有无数据
	 */
	public DataboardMchDetail mchDetailExist(String merchantId){
		log.info("判断商户当日有无数据");
		DataboardMchDetail databoardMchDetail = new DataboardMchDetail();
		//查询当日商户交易看板数据
		QueryWrapper mchWq = new QueryWrapper();
		mchWq.eq("merchant_id",merchantId);
		mchWq.eq("mch_detail_date",LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		DataboardMchDetail todayMchDetail = databoardMchDetailService.getOne(mchWq);
		if(null == todayMchDetail){
			log.info("该商户还未有今日商户交易信息");
			databoardMchDetail.setMerchantId(merchantId);
			//查询商户主体名称
			CoreOrganQueryDto coreOrganQueryDto = new CoreOrganQueryDto();
			coreOrganQueryDto.setUserType(UserTypeEnum.MCH_TYPE.getCode());
			coreOrganQueryDto.setUserId(merchantId);
			log.info("查询商户主体名称入参{}",coreOrganQueryDto);
			R<CoreOrganResultDto> organInfo = coreFeign.queryOrganInfo(coreOrganQueryDto, SecurityConstants.FROM_IN);
			if(organInfo.isFail() || null == organInfo.getData()){
				log.info("查询商户主体名称失败");
				return null;
			}
			CoreOrganResultDto coreOrganResultDto = organInfo.getData();
			log.info("查询商户主体名称出参{}",coreOrganResultDto);
			databoardMchDetail.setMerchantMainName(coreOrganResultDto.getUserName());//商户主体名称

			String mchServicefee = serviceFee(merchantId,"01");
			databoardMchDetail.setServiceFee(mchServicefee);//服务费费率
//			String mchRakebackfee = serviceFee(orderLogPay.getMerchantId(),"01");
//			databoardMchDetail.setRakeBakeFee(mchRakebackfee); //返拥费率
			databoardMchDetail.setRakeBakeFee("0"); //返佣费率
			databoardMchDetail.setMerchantName(coreOrganResultDto.getOrganName());
		}
		return databoardMchDetail;
	}
}