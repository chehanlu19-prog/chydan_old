package com.sunyard.woopay.credit.schedule;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.exception.CreditException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.credit.dto.CollectionPo;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.*;
import com.sunyard.woopay.credit.manager.FunderManager;
import com.sunyard.woopay.credit.manager.NotifyManager;
import com.sunyard.woopay.credit.manager.WechatManager;
import com.sunyard.woopay.credit.service.*;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.ExtDto;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.WechatParam;
import com.sunyard.woopay.service.order.dto.req.DataboradUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @description:通知资方失败补偿类
 * @author: ali.lv
 * @create: 2021/12/19 4:21 下午
 **/
@Slf4j
@Service
public class CompensateSchedule {
	private final CrIouInfoService crIouInfoService;
	private final CrRepaymentPlanService crRepaymentPlanService;
	private final CrReissueInfoService crReissueInfoService;
	@Autowired
	private final FunderManager funderManager;
	@Autowired
	private final NotifyManager notifyManager;

	@Autowired
	private final WechatManager wechatManager;

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;
	@Autowired
	private final CrSubscribeRegInfoService crSubscribeRegInfoService;
	@Autowired
	private final CrUserCreditInfoService crUserCreditInfoService;
	@Autowired(required = false)
	private CoreFeign coreFeign;
	@Autowired(required = false)
	private MessageNotifyFeign messageNotifyFeign;

	@Value("${sendMsg.appletUrl}")
	private String appletUrl;
	@Value("${sendMsg.accessTokenUrl}")
	private String accessTokenUrl;
	@Value("${sendMsg.appSecret}")
	private String appSecret;
	@Value("${sendMsg.appId}")
	private String appId;
	@Value("${sendMsg.envVersion}")
	private String envVersion;

	@Value("${query.times}")
	private String times;

	@Value("${notify.appletUrl}")
	private String notifyAppletUrl;

	@Value("${sendMsg.path}")
	private String path;

	@Value("${databoard.whiteList}")
	private String whiteList;

	public CompensateSchedule(CrIouInfoService crIouInfoService, CrRepaymentPlanService crRepaymentPlanService, CrReissueInfoService crReissueInfoService, FunderManager funderManager, NotifyManager notifyManager, WechatManager wechatManager, CrSubscribeRegInfoService crSubscribeRegInfoService, CrUserCreditInfoService crUserCreditInfoService) {
		this.crIouInfoService = crIouInfoService;
		this.crRepaymentPlanService = crRepaymentPlanService;
		this.crReissueInfoService = crReissueInfoService;
		this.funderManager = funderManager;
		this.notifyManager = notifyManager;
		this.wechatManager = wechatManager;
		this.crSubscribeRegInfoService = crSubscribeRegInfoService;
		this.crUserCreditInfoService = crUserCreditInfoService;
	}

	/**
	 * 客户退款通知资方失败 补偿
	 */
	@XxlJob("custRefundNotifyCptHandler")
	public void custRefundNotifyCpt() {
		try {
			log.info("客户退款通知资方失败补偿");
			QueryWrapper ressiueQuery = new QueryWrapper();
			ressiueQuery.eq("reissue_type", CreditReissueTypeEnum.FAILD.getCode());
			ressiueQuery.eq("reissue_mode", CreditReissueModeEnum.CUST_REFUND_NOTIFY_FUNDER.getCode());
			ressiueQuery.le("reissue_times", times);
			List<CrReissueInfo> reissueInfoList = crReissueInfoService.list(ressiueQuery);
			for (CrReissueInfo reissueInfo : reissueInfoList) {
				updateReissue(reissueInfo, false);
				CrIouInfo iouInfo = crIouInfoService.getById(reissueInfo.getOrgnReissueNo());
				log.info("借据信息{}" + iouInfo);
				//根据支付订单编号查询还款订单
				QueryWrapper orderWrapper = new QueryWrapper();
				orderWrapper.eq("pay_order_id", iouInfo.getPayOrderNo());
				List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(orderWrapper);
				if (crRepaymentPlanList.size() <= 0) {
					log.info("根据支付订单编号查询还款计划失败");
					continue;
				}
				CustRefundNotify custRefundNotify = new CustRefundNotify();
				custRefundNotify.setOrderId(iouInfo.getPayOrderNo());
				custRefundNotify.setCustomerId(iouInfo.getCustomerId());
				custRefundNotify.setRefundAmt(iouInfo.getRepayAmt().toString());
				List<CustRefundNotify.RepayPlanListDto> repayPlanList = new ArrayList<>();
				for (CrRepaymentPlan repayList : crRepaymentPlanList) {
					if (null != repayList.getActualRepayAmt()) {
						CustRefundNotify.RepayPlanListDto repayPlanListDto = new CustRefundNotify.RepayPlanListDto();
						repayPlanListDto.setRepayPlanId(repayList.getRepayPlanId());
						repayPlanListDto.setGalleryOrderId(repayList.getGalleryOrderId());
						repayPlanList.add(repayPlanListDto);
					}
				}
				custRefundNotify.setRepayPlanList(repayPlanList);
				log.info("客户退款通知资方入参：{}", custRefundNotify);
				FunderInterDto funderInterDto = new FunderInterDto();
				funderInterDto.setCustRefundNotify(custRefundNotify);
				ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
				log.info("客户退款通知资方出参：{}", resultRespDto);
				if (null != resultRespDto && "S".equals(resultRespDto.getResult())) {
					updateReissue(reissueInfo, true);
				}
			}
		} catch (Exception e) {
			log.info("客户退款通知资方失败补偿异常", e);
			throw new CreditException("", e.getMessage());
		}
	}

	/**
	 * 商户退款通知资方失败 补偿
	 */
	@XxlJob("mchRefundNotifyCptHandler")
	public void mchRefundNotifyCpt() {
		try {
			log.info("商户退款通知资方失败补偿");
			QueryWrapper ressiueQuery = new QueryWrapper();
			ressiueQuery.eq("reissue_type", CreditReissueTypeEnum.FAILD.getCode());
			ressiueQuery.eq("reissue_mode", CreditReissueModeEnum.MCH_REFUND_NOTIFY_FUNDER.getCode());
			ressiueQuery.le("reissue_times", times);
			List<CrReissueInfo> reissueInfoList = crReissueInfoService.list(ressiueQuery);
			for (CrReissueInfo reissueInfo : reissueInfoList) {
				updateReissue(reissueInfo, false);
				CrIouInfo iouInfo = crIouInfoService.getById(reissueInfo.getOrgnReissueNo());
				log.info("借据信息{}" + iouInfo);
				MchRefundNotifyReqDto mchRefundNotifyReqDto = new MchRefundNotifyReqDto();
				mchRefundNotifyReqDto.setOrderId(iouInfo.getPayOrderNo());
				mchRefundNotifyReqDto.setGalleryOrderId(iouInfo.getGalleryId());
				mchRefundNotifyReqDto.setRefundAmt(iouInfo.getBorrowAmt().toString());
				if (notifyManager.mchRefundNotifyFunder(iouInfo, mchRefundNotifyReqDto)) {
					updateReissue(reissueInfo, true);
				}
			}
			log.info("商户退款通知资方失败补偿完成");
		} catch (Exception e) {
			log.info("商户退款通知资方失败补偿异常", e);
			throw new CreditException("", e.getMessage());
		}
	}

	/**
	 * 还款逾期费用自动跑批
	 * TODO 暂时不用计算逾期金额
	 */
	@XxlJob("caclOverDueAmtHandler")
	public void caclOverDueAmt() {
		try {
			log.info("还款逾期费用跑批");
			//根据当前时间与计划还款日期对比 计算出逾期时间
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.in("repay_status", CreditRepayStatusEnum.NO_REPAY.getCode(), CreditRepayStatusEnum.OVERDUE.getCode());
			List<CrRepaymentPlan> repaymentPlanList = crRepaymentPlanService.list(queryWrapper);
			LocalDateTime nowDate = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN);
			for (CrRepaymentPlan repaymentPlan : repaymentPlanList) {
				//计划时间-当前时间<0 逾期通知 当前时间上午十点
				if (repaymentPlan.getPlanRepayDate().isBefore(nowDate)) {
					CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
					crRepaymentPlan.setRepayPlanId(repaymentPlan.getRepayPlanId());
					crRepaymentPlan.setRepayStatus(CreditRepayStatusEnum.OVERDUE.getCode());
					crRepaymentPlan.setOverdueDay(Integer.parseInt(String.valueOf(Duration.between(repaymentPlan.getPlanRepayDate(), LocalDateTime.now()).toDays())));
					//还款提醒开始时间
					crRepaymentPlan.setRepayRemingStartTime(LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN).plusHours(10));
					crRepaymentPlan.setTemplateType(CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode());
					crRepaymentPlan.setUpdatedTime(LocalDateTime.now());
					crRepaymentPlanService.updateById(crRepaymentPlan);

					//更新源支付订单还款状态
					PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
					payOrderUpdateReqDto.setOrderId(repaymentPlan.getPayOrderId());
					payOrderUpdateReqDto.setRepayStatus(RepayStatusEnum.OVERDUE.getCode());
					//更新源订单表还款状态
					R orderResult = woopayOrderFeign.updateByIdAddFromIn(payOrderUpdateReqDto, SecurityConstants.FROM_IN);
					if (orderResult.isFail()) {
						log.error("计算逾期费用跑批成功后，更新订单信息失败！源订单号{}" + repaymentPlan.getPayOrderId());
					}
				}
				//计划时间-当前时间=1 待付款提醒 计划还款日前一天上午十点
				if (Duration.between(nowDate, repaymentPlan.getPlanRepayDate()).toDays() == 1) {
					CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
					crRepaymentPlan.setRepayPlanId(repaymentPlan.getRepayPlanId());
					//还款提醒开始时间
					crRepaymentPlan.setRepayRemingStartTime(LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN).plusHours(10));
					crRepaymentPlan.setTemplateType(CreditTemplateTypeEnum.PENGING_REPAY.getCode());
					crRepaymentPlan.setUpdatedTime(LocalDateTime.now());
					crRepaymentPlanService.updateById(crRepaymentPlan);
				}
				//计划时间-当前时间=0 逾期预警 计划还款日下午九点
				if (Duration.between(nowDate, repaymentPlan.getPlanRepayDate()).toDays() == 0) {
					CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
					crRepaymentPlan.setRepayPlanId(repaymentPlan.getRepayPlanId());
					//还款提醒开始时间
					crRepaymentPlan.setRepayRemingStartTime(LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN).plusHours(21));
					crRepaymentPlan.setTemplateType(CreditTemplateTypeEnum.OVERDUE_WARN.getCode());
					crRepaymentPlan.setUpdatedTime(LocalDateTime.now());
					crRepaymentPlanService.updateById(crRepaymentPlan);
				}
			}
			//TODO 更新数据看板
			updateDataboard();
			log.info("计算还款逾期跑批结束");
		} catch (Exception e) {
			log.error("还款逾期费用自动跑批异常");
		}
	}

	/**
	 * 更新数据看板
	 */
	public void updateDataboard() {
		try {
			log.info("逾期跑批后更新数据看板");
			//更新看板数据请求Dto
			DataboradUpdateReqDto updateReqDto = new DataboradUpdateReqDto();
			//查询资方编号 资方名称
			OrganInfoQueryDto condition = new OrganInfoQueryDto("F", null);
			R<List<CoreOrganInfo>> r = coreFeign.queryOrgInfoListByCondition(SecurityConstants.FROM_IN, condition);
			if (r.isFail() || CollectionUtils.isEmpty(r.getData())) {
				log.info("查询资方信息失败");
			}
			List<DataboardFinanceControl> financeControlList = new ArrayList<>();
			List<CoreOrganInfo> organList = r.getData();
			for(CoreOrganInfo list:organList){
				DataboardFinanceControl financeControl = new DataboardFinanceControl();
				financeControl.setFunderId(list.getOrganId());//资方编号
				financeControl.setFunderName(list.getName());//资方名称
				//查询当日新增逾期订单数
				String todayOvdOrder = crRepaymentPlanService.todayOvdOrder(list.getOrganId(),LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),whiteList);
				if(StringUtils.isNotEmpty()){
					financeControl.setOvdOrderNum(Integer.parseInt(todayOvdOrder));
				}
				//查询当日新增逾期订单人数
				String todayOvdCust = crRepaymentPlanService.todayOvdCust(list.getOrganId(),LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),whiteList);
				if(StringUtils.isNotEmpty(todayOvdCust)){
					financeControl.setOvdCustNum(Integer.parseInt(todayOvdCust));
				}
				//查询当日新增逾期金额
				String todayOvdAmt = crRepaymentPlanService.todayOvdAmt(list.getOrganId(),LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),whiteList);
				if(StringUtils.isNotEmpty(todayOvdAmt)){
					financeControl.setOvdTotalAmt(new BigDecimal(todayOvdAmt));
				}
				//查询当日需回购金额
				String todayBuyBackAmt = crRepaymentPlanService.todayBuyBackAmt(list.getOrganId(),LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),whiteList);
				if(StringUtils.isNotEmpty(todayBuyBackAmt)){
					financeControl.setTodayBuybackAmt(new BigDecimal(todayBuyBackAmt));
				}
				//累计逾期回购金额
				String cusumBuybackAmt = crRepaymentPlanService.cusumBuybackAmt(list.getOrganId(),whiteList);
				if(StringUtils.isNotEmpty(cusumBuybackAmt)){
					financeControl.setCusumBuybackAmt(new BigDecimal(cusumBuybackAmt));
				}
				financeControl.setFinanceControlDate(LocalDateTime.now());
				financeControlList.add(financeControl);
			}
			updateReqDto.setFinanceControlList(financeControlList);//金融监控看板

//			DataboradUpdateReqDto updateReqDto = new DataboradUpdateReqDto();//更新看板数据请求Dto
//			List<DataboardFinanceControl> financeControlList = new ArrayList<>();
//			int todayOvdOrderum = 0;
//			for (com.sunyard.woopay.credit.dto.CollectionPo collectionPo : todayOvdOrderList) {
//				todayOvdOrderum = todayOvdOrderum + collectionPo.getOrderNum();
//
//				String onLoanAmt = crRepaymentPlanService.onLoanAmt(collectionPo.getFunderId(),whiteList);
//				DataboardFinanceControl financeControl = new DataboardFinanceControl();
//				financeControl.setFunderId(collectionPo.getFunderId());//资方编号
//				financeControl.setOvdOrderNum(collectionPo.getOrderNum());//当日逾期订单数
//				financeControl.setOvdCustNum(collectionPo.getCustNum());//当日逾期订单人数
//				financeControl.setOvdTotalAmt(collectionPo.getPlanRepayAmt());//当日逾期金额
//				if(StringUtils.isNotEmpty(onLoanAmt)){
//					financeControl.setOnloanTotalAmt(new BigDecimal(onLoanAmt));//在贷余额
//				}
//				financeControl.setFinanceControlDate(LocalDateTime.now());
//				financeControlList.add(financeControl);
//			}
//			updateReqDto.setFinanceControlList(financeControlList);//金融监控看板
			//查询累计逾期订单数
			CollectionPo cusumOvdOrder = crRepaymentPlanService.cusumOvdOrder(whiteList);
			if (null == cusumOvdOrder) {
				log.info("无累计逾期订单数");
			} else {
				DataboardCusum databoardCusum = new DataboardCusum();
				databoardCusum.setCusumOvdOrderNum(cusumOvdOrder.getOrderNum());//累计逾期订单数
				if(StringUtils.isNotEmpty(cusumOvdOrder.getPlanRepayAmt())){
					databoardCusum.setCusumOverdueAmt(new BigDecimal(cusumOvdOrder.getPlanRepayAmt()));//累计逾期总金额
				}
				databoardCusum.setCusumDefCustNum(cusumOvdOrder.getCustNum());//累计曾违约客户数
				//查询当日在逾期状态订单数
				Integer todayOvdOrderum = crRepaymentPlanService.todayOnOvdOrder(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),whiteList);
				databoardCusum.setTodayOvdOrderNum(todayOvdOrderum);//当日在逾期状态订单数
				databoardCusum.setCusumDate(LocalDateTime.now());
				updateReqDto.setDataboardCusum(databoardCusum);//累计看板
			}
			List<DataboardMchDetail> mchDetailList = new ArrayList<>();
			//查询商户超6天未还款订单金额
			List<CollectionPo> ovd6Days = crRepaymentPlanService.ovd6days(whiteList);
			if (ovd6Days.isEmpty()) {
				log.info("查询商户超6天逾期未还款金额失败");
			} else {
				for (CollectionPo collectionPo : ovd6Days) {
					DataboardMchDetail databoardMchDetail = new DataboardMchDetail();
					databoardMchDetail.setMerchantId(collectionPo.getMerchantId());
					if(StringUtils.isNotEmpty(collectionPo.getPlanRepayAmt()) && !"0".equals(collectionPo.getPlanRepayAmt())){
						databoardMchDetail.setMchOvdOrderAmt(new BigDecimal(collectionPo.getPlanRepayAmt()));
						QueryWrapper creditWq = new QueryWrapper();
						creditWq.eq("type", "M");
						creditWq.eq("merchant_id", collectionPo.getMerchantId());
						CrUserCreditInfo crUserCreditInfo = crUserCreditInfoService.getOne(creditWq);
						if (null == crUserCreditInfo) {
							log.info("查询商户授信额度失败");
						} else {
							databoardMchDetail.setUsableQuota(crUserCreditInfo.getUsableQuota());//可用额度
							databoardMchDetail.setDefaultQuota(crUserCreditInfo.getDefaultQuota());//默认额度
							databoardMchDetail.setInvalidTime(crUserCreditInfo.getInvalidTime());//额度有效期
						}
						mchDetailList.add(databoardMchDetail);
					}
				}
				updateReqDto.setDataboardMchDetail(mchDetailList);
			}
			//更新看板数据
			log.info("更新看板数据入参{}", updateReqDto);
			woopayOrderFeign.saveDataBoard(updateReqDto, SecurityConstants.FROM_IN);
		} catch (Exception e) {
			log.info("逾期跑批后更新看板数据异常{}", e);
		}
	}

	/**
	 * 发送还款通知
	 * 每天9：50/20：50的时候开始轮询
	 */
	@XxlJob("repaymentNotifyHandler")
	public void repaymentNotify() {
		try {
			log.info("开始发送还款通知");
			AccessTokenReqDto accessTokenReqDto = new AccessTokenReqDto();
			accessTokenReqDto.setAccessTokenUrl(accessTokenUrl);
			accessTokenReqDto.setAppid(appId);
			accessTokenReqDto.setGrant_type("client_credential");
			accessTokenReqDto.setSecret(appSecret);
			log.info("获取小程序接口调用凭证入参{}", accessTokenReqDto);
			String access_token = wechatManager.getAccessToken(accessTokenReqDto);
			log.info("获取小程序接口调用凭证出参{}", access_token);
			if (StringUtils.isEmpty(access_token)) {
				log.error("获取微信token失败");
				return;
			}
			LocalDateTime runningTime = null;
			LocalDateTime currentZero = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN);
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.in("repay_status", CreditRepayStatusEnum.NO_REPAY.getCode(), CreditRepayStatusEnum.OVERDUE.getCode());
			if (LocalDateTime.now().isBefore(currentZero.plusHours(12))) {
				runningTime = currentZero.plusHours(10);
				queryWrapper.eq("repay_reming_start_time", currentZero.plusHours(10));
			} else {
				runningTime = currentZero.plusHours(21);
				queryWrapper.eq("repay_reming_start_time", currentZero.plusHours(21));
			}
			List<CrRepaymentPlan> repaymentPlanList = crRepaymentPlanService.list(queryWrapper);
			for (CrRepaymentPlan repaymentPlan : repaymentPlanList) {
				if (repaymentPlan.getRepayRemingStartTime().equals(runningTime)) {
					//根据支付订单编号查询借据信息
					CrIouInfo iouInfo = crIouInfoService.getById(repaymentPlan.getIouId());
					if (null == iouInfo) {
						log.info("根据支付订单编号查询借据信息失败");
						continue;
					}
					//客户是否订阅了小程序通知
					QueryWrapper queryWrapper1 = new QueryWrapper();
					queryWrapper1.eq("customer_id", iouInfo.getCustomerId());
					queryWrapper1.eq("operation_type", "1");
					if (CreditTemplateTypeEnum.PENGING_REPAY.getCode().equals(repaymentPlan.getTemplateType())) {
						queryWrapper1.eq("template_id", CreditTemplateIdEnum.PENGING_REPAY.getCode());
					} else if (CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(repaymentPlan.getTemplateType())) {
						queryWrapper1.eq("template_id", CreditTemplateIdEnum.OVERDUE_WARN.getCode());
					} else if (CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode().equals(repaymentPlan.getTemplateType())) {
						queryWrapper1.eq("template_id", CreditTemplateIdEnum.OVERDUE_NOTIFY.getCode());
					}
					CrSubscribeRegInfo crSubscribeRegInfo = crSubscribeRegInfoService.getOne(queryWrapper1);
					if (null != crSubscribeRegInfo) {
						log.info("该用户订阅了小程序提醒");
						//小程序通知
						if (!AppletSendMsg(iouInfo, repaymentPlan, crSubscribeRegInfo)) {
							//失败进入补发
							notifyManager.saveReissueInfo(repaymentPlan.getRepayPlanId(), CreditReissueModeEnum.APPLET.getCode());
							continue;
						}
					}
					//短信通知
					if (!PhoneSendMsg(iouInfo, repaymentPlan, access_token)) {
						//失败进入补发
						notifyManager.saveReissueInfo(repaymentPlan.getRepayPlanId(), CreditReissueModeEnum.PHONE.getCode());
						continue;
					}
				}
			}
			log.info("发送还款通知完成");
		} catch (Exception e) {
			log.error("还款通知发送异常");
		}
	}

	/**
	 * 小程序信息发消息中心
	 */
	public boolean AppletSendMsg(CrIouInfo iouInfo, CrRepaymentPlan repaymentPlan, CrSubscribeRegInfo crSubscribeRegInfo) {
		try {
			log.info("小程序信息发消息中心开始");

			//根据支付订单编号查询源支付订单
			log.info("查询源支付订单入参{}" + repaymentPlan.getPayOrderId());
			R orderResult = woopayOrderFeign.payOrderQueryInfoAddFromIn(PayOrderQueryReqDto.build(repaymentPlan.getPayOrderId(), ""), SecurityConstants.FROM_IN);
			log.info("查询支付订单返回参数" + orderResult.getData());
			if (orderResult.isFail()) {
				log.info("查询源支付订单失败");
				return false;
			}
			PayOrderQueryInfoRespDto payOrderQueryInfoRespDto = ConvertUtils.convertData(orderResult.getData(), PayOrderQueryInfoRespDto.class);
			log.info("查询源支付订单出参{}" + payOrderQueryInfoRespDto);

			MessageNotifyRequestDto sendNotifyReqDto = new MessageNotifyRequestDto();
			sendNotifyReqDto.setEventId("EventId_00001");
			EventParam eventParam = new EventParam();
			eventParam.setAddress(appletUrl);
			Map<String, Object> templateParam = new HashMap<>();
			if (CreditTemplateTypeEnum.PENGING_REPAY.getCode().equals(repaymentPlan.getTemplateType())) {
				JSONObject thing12 = new JSONObject();
				thing12.put("value", "您有一笔待还款订单可以还款，请尽快支付");
				templateParam.put("thing12", thing12);

				JSONObject amount1 = new JSONObject();
				amount1.put("value", repaymentPlan.getPlanRepayAmt().toString());
				templateParam.put("amount1", amount1);

				JSONObject thing3 = new JSONObject();
				thing3.put("value", payOrderQueryInfoRespDto.getSubject());
				templateParam.put("thing3", thing3);

				JSONObject thing9 = new JSONObject();
				thing9.put("value", iouInfo.getMerchantName());
				templateParam.put("thing9", thing9);
			} else if (CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(repaymentPlan.getTemplateType())) {
				JSONObject thing4 = new JSONObject();
				thing4.put("value", "您有一笔待还款订单可以还款，请尽快支付");
				templateParam.put("thing4", thing4);

				JSONObject thing6 = new JSONObject();
				thing6.put("value", payOrderQueryInfoRespDto.getSubject());
				templateParam.put("thing6", thing6);

				JSONObject amount2 = new JSONObject();
				amount2.put("value", repaymentPlan.getPlanRepayAmt().toString());
				templateParam.put("amount2", amount2);

				JSONObject amount5 = new JSONObject();
				amount5.put("value", payOrderQueryInfoRespDto.getOrderSumAmt().toString());
				templateParam.put("amount5", amount5);
			} else if (CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode().equals(repaymentPlan.getTemplateType())) {
				JSONObject thing1 = new JSONObject();
				thing1.put("value", "你的订单支付已逾期，请尽快付款！");
				templateParam.put("thing1", thing1);

				JSONObject thing2 = new JSONObject();
				thing2.put("value", payOrderQueryInfoRespDto.getSubject());
				templateParam.put("thing2", thing2);

				JSONObject amount3 = new JSONObject();
				amount3.put("value", repaymentPlan.getPlanRepayAmt().toString());
				templateParam.put("amount3", amount3);

				JSONObject time4 = new JSONObject();
				time4.put("value", repaymentPlan.getPlanRepayDate().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")) + " 23:59");
				templateParam.put("time4", time4);
			}
			eventParam.setTemplateParam(templateParam);
			WechatParam wechatParam = new WechatParam();
			wechatParam.setAppId(crSubscribeRegInfo.getAppid());
			wechatParam.setSecret(crSubscribeRegInfo.getSecret());
			wechatParam.setOpenId(crSubscribeRegInfo.getOpenid());
			wechatParam.setTemplateId(crSubscribeRegInfo.getTemplateId());
			eventParam.setWechatParam(wechatParam);
			sendNotifyReqDto.setEventParam(eventParam);
			log.info("小程序调消息中心入参数{}" + JSONObject.toJSONString(sendNotifyReqDto));
			R r = messageNotifyFeign.sendNotify(sendNotifyReqDto, SecurityConstants.FROM_IN);
			log.info("短信调消息中心出参数{}" + r.getData());
			if (r.isFail() || null == r.getData()) {
				return false;
			}
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			log.error("小程序信息发消息中心异常");
			return false;
		}
	}

	/**
	 * 短信发消息中心
	 */
	public boolean PhoneSendMsg(CrIouInfo iouInfo, CrRepaymentPlan repaymentPlan, String access_token) {
		try {
			log.info("用户【{}】短信发消息中心开始", iouInfo.getCustomerId());
			String url_link = "";
			//查询用户手机号
			CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
			coreCustomerInf.setCustomerId(iouInfo.getCustomerId());
			R<CoreCustomerInf> r1 = coreFeign.queryCustomerInfByConditionAddFromIn(coreCustomerInf, SecurityConstants.FROM_IN);
			CoreCustomerInf coreCustomerInfo = r1.getData();
			if (null == coreCustomerInfo) {
				log.info("用户信息不存在");
				return false;
			}
			boolean flag = true;
			if (null != coreCustomerInfo.getExt()) {
				ExtDto extDto = ConvertUtils.convertData(JSONObject.parseObject((String) coreCustomerInfo.getExt()), ExtDto.class);
				Date expireDate = DateUtils.toDate(extDto.getExpireDate(), DateUtils.STYLE_YYYYMMDDHHMMSS_24);
				Date nearExpireTime = DateUtils.subtractDate(expireDate, 7);

				Date nowTime = DateUtils.toDate(DateUtils.getDateTime(), DateUtils.STYLE_YYYYMMDDHHMMSS_24);
				if (nowTime.before(nearExpireTime)) {
					url_link = extDto.getUrl_link();
					flag = false;
				}
			}
			if (flag) {
				UrlLinkReqDto urlLinkReqDto = new UrlLinkReqDto();
				urlLinkReqDto.setAccess_token(access_token);
				urlLinkReqDto.setPath(path);
				urlLinkReqDto.setEnv_version(envVersion);
				urlLinkReqDto.setExpire_type(1);
				urlLinkReqDto.setExpire_time(30);

				log.info("获取用户Url_link入参{}", urlLinkReqDto);
				url_link = wechatManager.getUrlLink(urlLinkReqDto);
				if (StringUtils.isEmpty(url_link)) {
					log.info("获取用户url_link失败");
					return false;
				}
				// 计算失效时间
				String nowDate = DateUtils.format(new Date(), "yyyyMMddHHmmss");
				String expireTime = DateUtils.addDate(nowDate, 30, DateUtils.STYLE_YYYYMMDDHHMMSS_24);

				ExtDto extUpdate = new ExtDto();
				extUpdate.setUrl_link(url_link);
				extUpdate.setExpireDate(expireTime);
				CoreCustomerInf customerUpdate = new CoreCustomerInf();
				customerUpdate.setCustomerId(iouInfo.getCustomerId());
				//customerUpdate.setExt(JSONObject.toJSONString(extUpdate));
				customerUpdate.setExt(extUpdate);
				log.info("更新客户信息表入参{}", customerUpdate);
				coreFeign.updateCustomerInfo(customerUpdate, SecurityConstants.FROM_IN);
			}

			MessageNotifyRequestDto sendMessageNotifyReqDto = new MessageNotifyRequestDto();
			EventParam eventParam = new EventParam();
			eventParam.setAddress(coreCustomerInfo.getPhoneNumber());
			Map map = new HashMap();
			map.put("brandName", iouInfo.getMerchantName());
			map.put("homeAddr", url_link);
			if (CreditTemplateTypeEnum.PENGING_REPAY.getCode().equals(repaymentPlan.getTemplateType())) {
				sendMessageNotifyReqDto.setEventId("EventId_00006");
				map.put("payTimes", String.valueOf(repaymentPlan.getCurrentDay() + 1));
			} else if (CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(repaymentPlan.getTemplateType())) {
				sendMessageNotifyReqDto.setEventId("EventId_00007");
				map.put("payAmount", repaymentPlan.getPlanRepayAmt().toString());
			} else if (CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode().equals(repaymentPlan.getTemplateType())) {
				sendMessageNotifyReqDto.setEventId("EventId_00008");
				map.put("payAmount", repaymentPlan.getPlanRepayAmt().add(repaymentPlan.getOverdueAmt()).toString());
			}
			eventParam.setTemplateParam(map);
			sendMessageNotifyReqDto.setEventParam(eventParam);
			log.info("短信调消息中心入参数{}" + sendMessageNotifyReqDto);
			R r = messageNotifyFeign.sendNotify(sendMessageNotifyReqDto, SecurityConstants.FROM_IN);
			log.info("短信调消息中心出参数{}" + r.getData());
			if (r.isFail() || null == r.getData()) {
				return false;
			}
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			log.error("短信发消息中心异常!",e);
			return false;
		}
	}

	/**
	 * 短信/小程序消息失败补偿
	 */
	@XxlJob("sendMsgFailedCptHandler")
	public void sendMsgFailedCpt() {
		try {
			log.info("短信消息发送失败补偿");
			AccessTokenReqDto accessTokenReqDto = new AccessTokenReqDto();
			accessTokenReqDto.setAccessTokenUrl(accessTokenUrl);
			accessTokenReqDto.setAppid(appId);
			accessTokenReqDto.setGrant_type("client_credential");
			accessTokenReqDto.setSecret(appSecret);
			log.info("获取小程序接口调用凭证入参{}", accessTokenReqDto);
			String access_token = wechatManager.getAccessToken(accessTokenReqDto);
			log.info("获取小程序接口调用凭证出参{}", access_token);
			if (StringUtils.isEmpty(access_token)) {
				log.error("获取微信token失败");
				return;
			}

			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("reissue_type", CreditReissueTypeEnum.FAILD.getCode());
			queryWrapper.in("reissue_mode", CreditReissueModeEnum.APPLET.getCode(), CreditReissueModeEnum.PHONE.getCode());
			List<CrReissueInfo> reissueInfoList = crReissueInfoService.list(queryWrapper);
			Boolean flag = true;
			for (CrReissueInfo reissueInfo : reissueInfoList) {
				if (reissueInfo.getReissueTimes() >= 5) {
					continue;
				}
				updateReissue(reissueInfo, false);
				//根据还款计划编号查询还款计划
				CrRepaymentPlan repaymentPlan = crRepaymentPlanService.getById(reissueInfo.getOrgnReissueNo());
				if (null == repaymentPlan) {
					log.error("根据源补发查询还款计划失败");
					flag = false;
				}
				//根据借据号查询借据
				CrIouInfo iouInfo = crIouInfoService.getById(repaymentPlan.getIouId());
				if (null == iouInfo) {
					log.error("根据源补发查询还款计划失败");
					flag = false;
				}
				if (CreditReissueModeEnum.APPLET.getCode().equals(reissueInfo.getReissueMode())) {
					QueryWrapper queryWrapper1 = new QueryWrapper();
					queryWrapper1.eq("customer_id", iouInfo.getCustomerId());
					queryWrapper1.eq("operation_type", "1");
					if (CreditTemplateTypeEnum.PENGING_REPAY.getCode().equals(repaymentPlan.getTemplateType())) {
						queryWrapper1.eq("template_id", CreditTemplateIdEnum.PENGING_REPAY.getCode());
					} else if (CreditTemplateTypeEnum.OVERDUE_WARN.getCode().equals(repaymentPlan.getTemplateType())) {
						queryWrapper1.eq("template_id", CreditTemplateIdEnum.OVERDUE_WARN.getCode());
					} else if (CreditTemplateTypeEnum.OVERDUE_NOTIFY.getCode().equals(repaymentPlan.getTemplateType())) {
						queryWrapper1.eq("template_id", CreditTemplateIdEnum.OVERDUE_NOTIFY.getCode());
					}
					CrSubscribeRegInfo crSubscribeRegInfo = crSubscribeRegInfoService.getOne(queryWrapper1);
					//小程序通知
					if (!AppletSendMsg(iouInfo, repaymentPlan, crSubscribeRegInfo)) {
						flag = false;
					}
				}
				if (CreditReissueModeEnum.PHONE.getCode().equals(reissueInfo.getReissueMode())) {
					//短信通知
					if (!PhoneSendMsg(iouInfo, repaymentPlan, access_token)) {
						flag = false;
					}
				}
				updateReissue(reissueInfo, flag);
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error("短信消息发送失败补偿异常");
		}
	}

	/**
	 * 更新补发信息
	 *
	 * @param reissueInfo
	 * @param flag
	 * @return
	 */
	public boolean updateReissue(CrReissueInfo reissueInfo, boolean flag) {
		log.info("更新补发信息入惨{}{}",reissueInfo,flag);
		CrReissueInfo updateReissue = new CrReissueInfo();
		BeanUtils.copyProperties(reissueInfo, updateReissue);
		if (flag) {
			updateReissue.setReissueType(CreditReissueTypeEnum.SUCCESS.getCode());
		}
		updateReissue.setReissueTimes(reissueInfo.getReissueTimes() + 1);
		updateReissue.setUpdatedTime(LocalDateTime.now());
		return crReissueInfoService.updateById(updateReissue);
	}
}