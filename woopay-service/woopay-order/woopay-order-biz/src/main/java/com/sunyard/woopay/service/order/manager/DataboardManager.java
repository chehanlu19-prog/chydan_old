package com.sunyard.woopay.service.order.manager;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import com.sunyard.woopay.data.po.CusumQueryReqDto;
import com.sunyard.woopay.data.po.CusumQueryRespPo;
import com.sunyard.woopay.data.po.TrxQueryReqDto;
import com.sunyard.woopay.data.po.TrxQueryRespPo;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.dto.QueryFeeReqDto;
import com.sunyard.woopay.service.calc.dto.QueryFeeRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CoreOrganQueryDto;
import com.sunyard.woopay.service.core.dto.resp.CoreOrganResultDto;
import com.sunyard.woopay.service.order.dto.CusumExportRespDto;
import com.sunyard.woopay.service.order.dto.TrxExportRespDto;
import com.sunyard.woopay.service.order.dto.req.DataboradUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.MchDetailRespDto;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.dto.resp.CusumQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.TrxQueryRespDto;
import com.sunyard.woopay.service.order.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description:更新看板
 * @author: ali.lv
 * @create: 2022/4/28 1:50 下午
 **/
@Slf4j
@Service
public class DataboardManager {

	@Autowired
	private DataboardCusumService databoardCusumService;
	@Autowired
	private DataboardTrxService databoardTrxService;
	@Autowired
	private DataboardFinanceControlService financeControlService;
	@Autowired
	private DataboardMchDetailService databoardMchDetailService;

	@Autowired
	private OrderLogPayService orderLogPayService;
	@Autowired
	private OrderLogRefundService orderLogRefundService;

	@Autowired
	private IntoFeign intoFeign;
	@Autowired
	private CoreFeign coreFeign;
	@Autowired
	private TxnBaseFeign txnBaseFeign;

	@Value("${contract.whiteList:}")
	private String writeList;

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
			// 增加白名单判断：如果商户命中，则不登记看板
			boolean whiteListFlag = mchWhiteList(orderLogPay.getMerchantId());
			if(!whiteListFlag){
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
			databoardCusum.setCusumTotalOrderNum(1);//累计全平台订单数
			databoardCusum.setCusumTotalGmv(orderLogPay.getOrderSumAmt());//累计全平台交易总金额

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
				R userCreditResult = intoFeign.userCreditQuery(UserCreditQueryReqDto.build("C",orderLogPay.getCustomerId()),SecurityConstants.FROM_IN);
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
				financeControl.setLoanTotalAmt(orderLogPay.getFunderPayAmt());//放款总金额
				financeControl.setFinanceControlDate(LocalDateTime.now());//金融监控日期
				//TODO 更新金融金控看板
				financeControlService.saveOrUpdate(financeControl,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),writeList);

				//更新商户交易看板
				MchDetailRespDto mchDetailExist = mchDetailExist(orderLogPay.getMerchantId());
				log.info("查询商户费率出参：{}",mchDetailExist);
				if(null != mchDetailExist){
					BeanUtils.copyProperties(mchDetailExist,databoardMchDetail);
				}
				databoardMchDetail.setMerchantId(orderLogPay.getMerchantId());//商户编号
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
				databoardMchDetail.setUsableQuota(orderLogPay.getFunderPayAmt());
				databoardMchDetailService.saveOrUpdate(databoardMchDetail,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),"01");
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

			//通过订单号查询还款订单列表
			QueryWrapper Wrapper = new QueryWrapper();
			Wrapper.eq("prnt_order_id",reqDto.getOrderId());
			List<OrderLogPay> orderLogList =orderLogPayService.list(Wrapper);
			if(orderLogList.isEmpty()){
				log.info("查询所有还款订单失败");
				return;
			}
			for (OrderLogPay orderLogPay:orderLogList) {
				// 增加白名单判断：如果商户命中，则不登记看板
				boolean whiteListFlag = mchWhiteList(orderLogPay.getMerchantId());
				if (!whiteListFlag) {
					return;
				}
			}
			EarlyRepayReqDto earlyRepayReqDto = new EarlyRepayReqDto();
			List<EarlyRepayReqDto.RepayPlanList> repayPlanLists = new ArrayList<>();
			BigDecimal repayAmt = BigDecimal.ZERO;
			String repayOriOrderId = "";
			for (OrderLogPay orderLogPay:orderLogList) {
				databoardMchDetail.setMerchantId(orderLogPay.getMerchantId());
				if(orderLogPay.getOrderId().equals(orderLogPay.getPrntOrderId())){
					log.info("该订单为父订单");
					databoardTrx.setBalpmtOrderNum(1);//尾款订单数
					//TODO 查询该客户是当日还款首次
					Integer custFirstRepay = orderLogPayService.custFirstRepay(writeList,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
					databoardTrx.setBalpmtCustNum(custFirstRepay);//尾款订单人数

					//更新交易看板数据
					databoardTrx.setTrxDate(LocalDateTime.now());
					databoardTrxService.saveOrUpdate(databoardTrx,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
					continue;
				}
				EarlyRepayReqDto.RepayPlanList repayPlan = new EarlyRepayReqDto.RepayPlanList();
				repayPlan.setRepayPlanId(orderLogPay.getRepayPlanId());
				repayPlan.setPayOrderId(orderLogPay.getRepayOriOrderId());
				repayPlanLists.add(repayPlan);
				//还款源订单号
				repayOriOrderId = orderLogPay.getRepayOriOrderId();

				financeControlSum.setFunderId(orderLogPay.getFunderId());
				repayAmt = repayAmt.add(orderLogPay.getOrderSumAmt());
			}
			//更新商户交易看板
			MchDetailRespDto mchDetailExist = mchDetailExist(databoardMchDetail.getMerchantId());
			log.info("查询商户费率出参：{}",mchDetailExist);
			if(null != mchDetailExist){
				BeanUtils.copyProperties(mchDetailExist,databoardMchDetail);
			}
			databoardMchDetail.setMchDetailDate(LocalDateTime.now());
			databoardMchDetail.setUsableQuota(repayAmt);//可用余额
			databoardMchDetailService.saveOrUpdate(databoardMchDetail,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),null);

			earlyRepayReqDto.setRepayPlanList(repayPlanLists);
			log.info("查询订单/还款计划是否提前还款入参{}",earlyRepayReqDto);
			R earlyRepayResult = intoFeign.earlyRepay(earlyRepayReqDto,SecurityConstants.FROM_IN);
			if(earlyRepayResult.isFail() || null == earlyRepayResult.getData()){
				log.info("查询订单/还款计划是否提前还款异常");
				return;
			}
			log.info("查询订单/还款计划是否提前还款出参{}",earlyRepayResult.getData());
			EarlyRepayRespDto earlyRepayRespDto = (EarlyRepayRespDto) earlyRepayResult.getData();

			//该订单是提前清账订单
			if(null != earlyRepayRespDto.getIsAdvanceCleanOrder() && earlyRepayRespDto.getIsAdvanceCleanOrder()){
				financeControlSum.setTodayEarlyclearNum(1);//当日提前清账订单数
				financeControlSum.setCusumEarlyclearNum(1);//累计提前清账数
				if(null != earlyRepayRespDto.getIsAdvanceCleanCust() && earlyRepayRespDto.getIsAdvanceCleanCust()){
					financeControlSum.setTodayEarlyclearCustNum(1);//当日提前清账人数
				}
			}
			//该订单是提前还款订单
			if(null != earlyRepayRespDto.getIsPrepayOrder() && earlyRepayRespDto.getIsPrepayOrder()) {
				//查询是否在当日首次提前还款源订单
				List<OrderLogPay> firstRepayOrder = orderLogPayService.firstRepayOrder(repayOriOrderId, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
				if (!firstRepayOrder.isEmpty() && firstRepayOrder.size() < 2) {
					financeControlSum.setPrepayOrderNum(1);//提前还款订单数
				}
			}
			//该订单是逾期还款订单
			if(null != earlyRepayRespDto.getIsOvdRepayOrder() && earlyRepayRespDto.getIsOvdRepayOrder()){
				//查询还款订单数
				List<OrderLogPay> repayOrderNum = orderLogPayService.ovdRepayOrderNum(LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),reqDto.getOrderId());
				if(repayOrderNum.isEmpty()){
					log.info("查询还款订单条数信息失败");
					return;
				}
				financeControlSum.setTodayOvdOrderNum(repayOrderNum.size());//当日在逾期状态订单数
				financeControlSum.setOvdRepayOrderNum(1);//当日逾期还款订单数
				financeControlSum.setOvdRepayCustNum(1);//当日逾期还款订单人数
				financeControlSum.setOvdRepayAmt(repayAmt);//当日逾期还款总金额
//				financeControlSum.setOverdueStatusAmt(repayAmt);//处于逾期状态总金额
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
			financeControlService.saveOrUpdate(financeControlSum,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),writeList);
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
			BigDecimal refundAmt = BigDecimal.ZERO;//交易退款总金额（用户支付金额）
			for(OrderLogRefund logRefund:logRefundList){
				// 增加白名单判断：如果商户命中，则不登记看板
				boolean whiteListFlag = mchWhiteList(logRefund.getMerchantId());
				if(!whiteListFlag){
					return;
				}
				if(logRefund.getRefundId().equals(logRefund.getPrntRefundId())){
					log.info("该订单为父退款订单");
					//查询源支付订单
					QueryWrapper payOrderWq = new QueryWrapper();
					payOrderWq.eq("order_id",logRefund.getRefundOriOrderId());
					OrderLogPay logPay = orderLogPayService.getOne(payOrderWq);
					if(null == logPay){
						log.info("查询查询源支付订单失败");
						return;
					}
					refundAmt = logPay.getOrderSumAmt().subtract(logPay.getOrderSumAjustAmt());//交易金额
					databoardTrx.setRefundTotalAmt(logRefund.getOrderSumAmt());//交易退款总金额
					financeControl.setFunderId(logRefund.getFunderId());//资方编号
					MchDetailRespDto mchDetailExist = mchDetailExist(logRefund.getMerchantId());
					log.info("查询商户费率出参：{}",mchDetailExist);
					if(null != mchDetailExist){
						BeanUtils.copyProperties(mchDetailExist,databoardMchDetail);
					}
					databoardMchDetail.setMerchantId(logRefund.getMerchantId());
					databoardMchDetail.setRefundTotalAmt(logRefund.getOrderSumAmt());//商户退款金额
					databoardMchDetail.setRefundOrderNum(1);//商户退款订单数
					databoardMchDetail.setMerchantId(logRefund.getMerchantId());//商户编号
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

			financeControl.setReturnTotalAmt(refundAmt.subtract(repayAmt).subtract(databoardTrx.getPayRefundAmt()));//资方回款总金额
			financeControl.setFinanceControlDate(LocalDateTime.now());
			log.info("金融监控看板数据更新数据{}",financeControl);
			financeControlService.saveOrUpdate(financeControl,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),writeList);
			databoardMchDetail.setMchDetailDate(LocalDateTime.now());
			databoardMchDetail.setUsableQuota(refundAmt.subtract(repayAmt).subtract(databoardTrx.getPayRefundAmt()));//可用余额
			databoardMchDetailService.saveOrUpdate(databoardMchDetail,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),null);
		}catch (Exception e){
			log.info("退款成功后更新看板数据异常{}",e);
		}
	}

	/**
	 * 逾期跑批后更新看板数据入参
	 */
	public R saveOrUpdateDataBoard(DataboradUpdateReqDto req){
		try {
			log.info("逾期跑批后更新看板数据入参{}",req);
			req.validateParam();
			if(null != req.getDataboardCusum()){
				log.info("更新累计看板数据");
				databoardCusumService.saveOrUpdate(req.getDataboardCusum(),LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			}
			if(null != req.getDataboardMchDetail() && !req.getDataboardMchDetail().isEmpty()){
				log.info("更新商户看板数据");
				for(DataboardMchDetail mchDetail: req.getDataboardMchDetail()){
					MchDetailRespDto mchDetailExist = mchDetailExist(mchDetail.getMerchantId());
					log.info("查询商户费率出参：{}",mchDetailExist);
					if(null != mchDetailExist){
						BeanUtils.copyProperties(mchDetailExist,mchDetail);
					}
					mchDetail.setMchDetailDate(LocalDateTime.now());
					databoardMchDetailService.saveOrUpdate(mchDetail,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),null);
				}
			}
			if(null != req.getFinanceControlList() && !req.getFinanceControlList().isEmpty()){
				log.info("更新金融监控看板数据");
				for(DataboardFinanceControl financeControl: req.getFinanceControlList()){
					financeControlService.saveOrUpdate(financeControl,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),writeList);
				}
			}
			//更新交易看板
			DataboardTrx databoardTrx = new DataboardTrx();
			databoardTrx.setTrxDate(LocalDateTime.now());
			databoardTrxService.saveOrUpdate(databoardTrx,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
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
		R feeResult = txnBaseFeign.feeQuery(queryFeeReqDto,SecurityConstants.FROM_IN);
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
	public MchDetailRespDto mchDetailExist(String merchantId){
		log.info("判断商户当日有无数据{}",merchantId);
		MchDetailRespDto mchDetailRespDto = new MchDetailRespDto();
		//查询当日商户交易看板数据
		QueryWrapper mchWq = new QueryWrapper();
		mchWq.eq("merchant_id",merchantId);
		mchWq.eq("mch_detail_date",LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		DataboardMchDetail todayMchDetail = databoardMchDetailService.getOne(mchWq);
		if(null == todayMchDetail){
			log.info("该商户还未有今日商户交易信息");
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
			mchDetailRespDto.setMerchantMainName(coreOrganResultDto.getUserName());//商户主体名称

			String mchServicefee = serviceFee(merchantId,"01");
			mchDetailRespDto.setServiceFee(mchServicefee);//服务费费率
//			String mchRakebackfee = serviceFee(orderLogPay.getMerchantId(),"01");
//			databoardMchDetail.setRakeBakeFee(mchRakebackfee); //返拥费率
			mchDetailRespDto.setRakeBakeFee("0"); //返佣费率
			mchDetailRespDto.setMerchantName(coreOrganResultDto.getOrganName());
		}else{
			mchDetailRespDto = null;
		}
		return mchDetailRespDto;
	}

	/**
	 * 商户白名单
	 * @param merchantId
	 * @return
	 */
	public Boolean mchWhiteList(String merchantId){
		boolean flag = true;
        // 增加白名单判断：如果商户命中，则不登记看板数据
		if (StringUtils.isNotEmpty(writeList)) {
			List<String> collect = Arrays.stream(writeList.split(","))
					.filter(i -> StringUtils.equals(i, merchantId)).collect(Collectors.toList());
			if (CollectionUtils.isNotEmpty(collect) ) {
				log.info("该商户无需登记看板");
				flag = false;
			}
		}
		return flag;
	}

	/**
	 * 交易看板导出
	 * @param trxQueryReqDto
	 * @param response
	 */
	public void trxExport(TrxQueryReqDto trxQueryReqDto, HttpServletResponse response) {
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "交易看板" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			//查询逾期明细信息
			Page page = new Page();
			page.setCurrent(1L);
			page.setSize(1000L);
			TrxQueryRespDto trxQueryRespDto = databoardTrxService.trxQuery(page, trxQueryReqDto);
			log.info("交易看板导出结果,共{}条记录！", trxQueryRespDto.getTotal());

			List<TrxExportRespDto> respDtos = new ArrayList<>();
			if (trxQueryRespDto.getTotal() > 0) {
				for (TrxQueryRespPo trxQueryRespPo : trxQueryRespDto.getList()) {
					TrxExportRespDto trxExportRespDto = new TrxExportRespDto();
					BeanUtils.copyProperties(trxQueryRespPo, trxExportRespDto);
					trxExportRespDto.setTrxDate(trxQueryRespPo.getTrxDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
					trxExportRespDto.setBalpmtRefundAmt(String.valueOf(trxQueryRespPo.getBalpmtRefundAmt()));
					trxExportRespDto.setPayRefundAmt(String.valueOf(trxQueryRespPo.getPayRefundAmt()));
					trxExportRespDto.setRefundTotalAmt(String.valueOf(trxQueryRespPo.getRefundTotalAmt()));
					trxExportRespDto.setTrxTotalAmt(String.valueOf(trxQueryRespPo.getTrxTotalAmt()));
					if(null != trxQueryRespPo.getNewCustOrderRate()){
						trxExportRespDto.setNewCustOrderRate(new BigDecimal(trxQueryRespPo.getNewCustOrderRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					}else{
						trxExportRespDto.setNewCustOrderRate("0.00%");
					}
					respDtos.add(trxExportRespDto);
				}
			}
			EasyExcel.write(response.getOutputStream(), TrxExportRespDto.class).autoCloseStream(Boolean.TRUE).sheet("交易看板")
					.doWrite(respDtos);
		} catch (Exception e) {
			// 重置response
			log.error("交易看板导出异常报错！", e);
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
	 * 累计看板导出
	 */
	public void cusumExport(CusumQueryReqDto reqDto, HttpServletResponse response){
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "累计看板" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			//查询逾期明细信息
			Page page = new Page();
			page.setCurrent(1L);
			page.setSize(10000L);
			CusumQueryRespDto cusumQueryRespDto = databoardCusumService.cusumQuery(page, reqDto);
			log.info("累计看板导出结果,共{}条记录！", cusumQueryRespDto.getTotal());

			List<CusumExportRespDto> respDtos = new ArrayList<>();
			if(cusumQueryRespDto.getTotal()>0){
				for (CusumQueryRespPo cusumQueryRespPo :cusumQueryRespDto.getList()){
					CusumExportRespDto cusumExportRespDto = new CusumExportRespDto();
					BeanUtils.copyProperties(cusumQueryRespPo,cusumExportRespDto);
					cusumExportRespDto.setCusumDate(cusumQueryRespPo.getCusumDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
					cusumExportRespDto.setCusumGmv(String.valueOf(cusumQueryRespPo.getCusumGmv()));
					cusumExportRespDto.setCusumTotalGmv(String.valueOf(cusumQueryRespPo.getCusumTotalGmv()));
					cusumExportRespDto.setCusumServiceFee(String.valueOf(cusumQueryRespPo.getCusumServiceFee()));
					cusumExportRespDto.setCusumDefaultRate(new BigDecimal(cusumQueryRespPo.getCusumDefaultRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					cusumExportRespDto.setFeeAverageRate(new BigDecimal(cusumQueryRespPo.getFeeAverageRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					cusumExportRespDto.setOverdueOrderRate(new BigDecimal(cusumQueryRespPo.getOverdueOrderRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					respDtos.add(cusumExportRespDto);
				}
			}
			log.info("respDtos"+respDtos);
			EasyExcel.write(response.getOutputStream(), CusumExportRespDto.class).autoCloseStream(Boolean.TRUE).sheet("交易看板")
					.doWrite(respDtos);
		} catch (Exception e) {
			// 重置response
			log.error("累计看板导出异常报错！",e);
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
}