package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.exception.CreditException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrReissueInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.enums.CreditError;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrReissueInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description:通知类
 * @Auther: ali.lv
 * @create: 2021/12/13
 */
@Slf4j
@Service
@AllArgsConstructor
public class NotifyManager {

	private final CrIouInfoService crIouInfoService;
	private final CrRepaymentPlanService crRepaymentPlanService;
	@Autowired
	private final CreditQuotaManager creditQuotaManager;
	@Autowired
	private final FunderManager funderManager;
	@Autowired
	private final RepaymentPlanManage repaymentPlanManage;
	@Autowired
	private WoopayOrderFeign woopayOrderFeign;
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;
	private final CrReissueInfoService crReissueInfoService;

	/**
	 * 放款通知
	 * 1.扣除商户及客户额度
	 * 2.生成借据及还款计划
	 * 3.通知资方
	 * @param reqDto
	 * @return
	 */
	public R loanNotify(CustLoanNotifyReqDto reqDto) {
		try {
			log.info("放款通知");
			//参数校验
			reqDto.validateParam();
			//查询借据及还款计划
			QueryWrapper wrapper1 = new QueryWrapper();
			wrapper1.eq("pay_order_no",reqDto.getOrderId());
			CrIouInfo crIouInfo = crIouInfoService.getOne(wrapper1);
			if(null == crIouInfo){
				return R.failed("没有查询到借据还款计划");
			}
			ResultRespDto resultRespDto = loanNotifyFunder(crIouInfo,reqDto);
			log.info("放款通知资方出参：{}",resultRespDto);
			if(null == resultRespDto || "F".equals(resultRespDto.getResult())){
				saveReissueInfo(crIouInfo.getIouId(),CreditReissueModeEnum.LOAN_NOTIFY_FUNDER.getCode());
			}
			return R.ok();
		} catch (Exception e) {
			log.info("放款通知异常", e);
			return R.failed("放款通知异常");
		}
	}

	/**
	 * 放款通知资方
	 * @return
	 */
	public ResultRespDto loanNotifyFunder(CrIouInfo crIouInfo,CustLoanNotifyReqDto reqDto){
		//资方
		CustLoanNotify custLoanNotify = new CustLoanNotify();
		BeanUtils.copyProperties(crIouInfo,custLoanNotify);
		BeanUtils.copyProperties(reqDto,custLoanNotify);
		custLoanNotify.setLoanAmt(crIouInfo.getBorrowAmt().toString());
		custLoanNotify.setTransTime(DateUtils.format(new Date(),"yyyyMMddHHmmss"));
		//根据订单号查询还款计划列表
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("pay_order_id",reqDto.getOrderId());
		List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(wrapper);
		if(crRepaymentPlanList.size() <= 0 ){
			log.info("没有查询到借据还款计划");
			return null;
		}
		List<RepayPlanListDto> repayPlanList = new ArrayList<>();
		for(CrRepaymentPlan list:crRepaymentPlanList){
			RepayPlanListDto repayPlanListDto = new RepayPlanListDto();
			BeanUtils.copyProperties(list,repayPlanListDto);
			repayPlanListDto.setBorrowDate(crIouInfo.getBorrowDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			repayPlanListDto.setPlanRepayDate(list.getPlanRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			repayPlanListDto.setPlanRepayAmt(String.valueOf(list.getPlanRepayAmt()));
			repayPlanListDto.setCurrentDay(String.valueOf(list.getCurrentDay()));
			repayPlanListDto.setOverdueDay(String.valueOf(list.getOverdueDay()));
			repayPlanListDto.setOverdueAmt(String.valueOf(list.getOverdueAmt()));
			if(CreditRepayStatusEnum.REPAY_SUCCESS.getCode().equals(list.getRepayStatus())){
				repayPlanListDto.setActualRepayDate(list.getActualRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
				repayPlanListDto.setActualRepayAmt(list.getActualRepayAmt().toString());
			}
			repayPlanList.add(repayPlanListDto);
		}
		custLoanNotify.setRepayPlanList(repayPlanList);
		log.info("放款通知资方入参：{}",custLoanNotify);
		FunderInterDto funderInterDto = new FunderInterDto();
		funderInterDto.setCustLoanNotify(custLoanNotify);
		ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
		return resultRespDto;
	}

	/**
	 * 客户退款申请
	 * 1.更新已还款的还款计划状态为退款中
	 * 2.退款申请请求资方
	 * @param reqDto
	 * @return
	 */
	public R custRefundApply(CustRefundApplyReqDto reqDto) {
		try {
			//参数校验
			reqDto.validateParam();
			CustRefundApply custRefundApply = new CustRefundApply();
			BeanUtils.copyProperties(reqDto,custRefundApply);
			//根据借据号查询还款计划列表
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("pay_order_id",reqDto.getOrderId());
			List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(wrapper);
			if(crRepaymentPlanList.size() <= 0 ){
				return R.failed("未查询到还款计划");
			}
			List<CustRefundApply.RepayPlanListDto> repayPlanList = new ArrayList<>();
			for(CrRepaymentPlan list:crRepaymentPlanList){
				custRefundApply.setCustomerId(list.getCustomerId());
				if(CreditRepayStatusEnum.REPAY_SUCCESS.getCode().equals(list.getRepayStatus())){
					CustRefundApply.RepayPlanListDto repayPlanListDto = new CustRefundApply.RepayPlanListDto();
					repayPlanListDto.setRepayPlanId(list.getRepayPlanId());
					repayPlanList.add(repayPlanListDto);
				}
			}
			custRefundApply.setRepayPlanList(repayPlanList);
			log.info("客户退款申请资方入参：{}",custRefundApply);
			FunderInterDto funderInterDto = new FunderInterDto();
			funderInterDto.setCustRefundApply(custRefundApply);
			ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
			log.info("客户退款申请资方出参：{}",resultRespDto);
			if(null == resultRespDto || "F".equals(resultRespDto.getResult())){
				return R.failed("客户退款申请失败");
			}
			for(CrRepaymentPlan list:crRepaymentPlanList){
				if(CreditRepayStatusEnum.REPAY_SUCCESS.getCode().equals(list.getRepayStatus())){
					//更新还款订单状态
					updateCrRepaymentPlan(list.getRepayOrderId(),CreditRepayStatusEnum.WAIT_REFUND.getCode(),"","");
				}
			}
			return R.ok();
		} catch (Exception e) {
			log.info("客户退款申请异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 接收客户退款通知mq队列消息
	 * @param message
	 * @return
	 */
	@RabbitListener(bindings = @QueueBinding(
			key = "${mq.config.biz_order_cust_refund_notify.queue.routeKey}",
			value = @Queue(value = "${mq.config.biz_order_cust_refund_notify.queue.name}", durable = "true"),
			exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message", arguments = @Argument(name = "x-delayed-type", value = "direct"))))
	@RabbitHandler
	public void custResultNotify(Message message, Channel channel) throws IOException {
		try {
			if(message.getMessageProperties().getDeliveryTag()>=5){
				// 确认消息，从队列移除
				channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
				return;
			}
			String msg = new String(message.getBody());
			if(StringUtils.isNotEmpty(msg)){
				log.info("接收消息: " + new String(message.getBody(), "UTF-8"));
				MessageDto messageDto = JSONUtil.toBean(msg,MessageDto.class);
				CustRefundNotifyReqDto reqDto =JSONUtil.toBean(messageDto.getMessageData(),CustRefundNotifyReqDto.class);
				R result = custRefundNotify(reqDto);
				if(result.isSuccess()){
					// 确认消息，从队列移除
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
				}else{
					//重回队列
					channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
				}
			}
		} catch (UnsupportedEncodingException e) {
			//重新回到队列
			//requeue =true 重回队列，false 丢弃
			channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
		}
	}

	/**
	 *客户退款通知
	 * 1.每次请求来之后更新当前还款订单为已退款
	 * 2.当没有已还款状态的还款计划时，通知资方客户退款
	 * 3.恢复未还款状态的还款额度
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public R custRefundNotify(CustRefundNotifyReqDto reqDto) {
		try {
			//参数校验
			reqDto.validateParam();
			//根据还款订单编号查询还款订单
			QueryWrapper Wrapper = new QueryWrapper();
			Wrapper.eq("repay_order_id",reqDto.getRepayOrderId());
			CrRepaymentPlan crRepaymentPlan = crRepaymentPlanService.getOne(Wrapper);
			if(null == crRepaymentPlan){
				throw new CreditException(CreditError.NOT_FUND_REPAYMENT);
			}
			if(CreditRepayStatusEnum.REFUND_SUCCESS.getCode().equals(crRepaymentPlan.getRepayStatus())){
				return R.ok("该笔订单已经退款成功");
			}
			//更新当前还款订单编号下的还款订单为已退款
			updateCrRepaymentPlan(reqDto.getRepayOrderId(),CreditRepayStatusEnum.REFUND_SUCCESS.getCode(),reqDto.getRefundOrderId(),reqDto.getGalleryOrderId());

            //根据支付订单编号查询还款订单
			QueryWrapper orderWrapper = new QueryWrapper();
			orderWrapper.eq("pay_order_id",crRepaymentPlan.getPayOrderId());
			List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(orderWrapper);
			if(crRepaymentPlanList.size()<=0){
				throw new CreditException(CreditError.NOT_FUND_REPAYMENT);
			}
			//退款金额
			BigDecimal refundAmt = BigDecimal.ZERO;
			//未还款金额
//			BigDecimal unRepayAmt = BigDecimal.ZERO;
			for(CrRepaymentPlan list:crRepaymentPlanList){
				if(CreditRepayStatusEnum.WAIT_REFUND.getCode().equals(list.getRepayStatus())){
					return R.ok("还有退款中的还款订单");
				}
//				if(CreditRepayStatusEnum.NO_REPAY.getCode().equals(list.getRepayStatus())){
//					unRepayAmt = unRepayAmt.add(list.getPlanRepayAmt());
//				}
				if(CreditRepayStatusEnum.REFUND_SUCCESS.getCode().equals(list.getRepayStatus())){
					refundAmt = refundAmt.add(list.getActualRepayAmt());
				}
			}
			//恢复未还款订单额度
//			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
//			quotaChangeReqDto.setCustomerId(crRepaymentPlan.getCustomerId());
//			quotaChangeReqDto.setChangeType(QuotaChangeEnum.RECOVER.getCode());
//			quotaChangeReqDto.setChangeAmout(unRepayAmt);
//			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
//			if(result.isFail()){
//				throw new CreditException(CreditError.RECOVERY_QUOTA_FAILD);
//			}
			//更新未还款借据还款计划
			Boolean repaymentRefund = repaymentPlanManage.updateRepaymentRefund(crRepaymentPlan.getPayOrderId(),reqDto.getRefundOrderId(),"4");
			if(!repaymentRefund){
				throw new CreditException(CreditError.UPDATE_IOU_FAILD);
			}
			//客户退款通知
			CustRefundNotify custRefundNotify = new CustRefundNotify();
			BeanUtils.copyProperties(reqDto,custRefundNotify);
			custRefundNotify.setCustomerId(crRepaymentPlan.getCustomerId());
			custRefundNotify.setRefundAmt(String.valueOf(refundAmt));
			custRefundNotify.setOrderId(crRepaymentPlan.getPayOrderId());
			List<CustRefundNotify.RepayPlanListDto> repayPlanList = new ArrayList<>();
			for(CrRepaymentPlan list:crRepaymentPlanList){
				if(CreditRepayStatusEnum.REFUND_SUCCESS.getCode().equals(list.getRepayStatus())){
					CustRefundNotify.RepayPlanListDto repayPlanListDto = new CustRefundNotify.RepayPlanListDto();
					repayPlanListDto.setRepayPlanId(list.getRepayPlanId());
					repayPlanListDto.setGalleryOrderId(list.getGalleryOrderId());
					repayPlanList.add(repayPlanListDto);
				}
			}
			custRefundNotify.setRepayPlanList(repayPlanList);
			log.info("客户退款通知资方入参：{}",custRefundNotify);
			FunderInterDto funderInterDto = new FunderInterDto();
			funderInterDto.setCustRefundNotify(custRefundNotify);
			ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
			log.info("客户退款通知资方出参：{}",resultRespDto);
			if(null == resultRespDto || "F".equals(resultRespDto.getResult())){
				log.info("客户退款通知资方失败");
				saveReissueInfo(crRepaymentPlan.getIouId(),CreditReissueModeEnum.CUST_REFUND_NOTIFY_FUNDER.getCode());
			}
			return R.ok();
		} catch (Exception e) {
			log.info("客户退款通知资方异常", e);
			throw new CreditException("",e.getMessage());
		}
	}

	/**
	 * 接收商户退款通知mq队列消息
	 * @param message
	 * @return
	 */
	@RabbitListener(bindings = @QueueBinding(
			key = "${mq.config.biz_order_mch_refund_notify.queue.routeKey}",
			value = @Queue(value = "${mq.config.biz_order_mch_refund_notify.queue.name}", durable = "true"),
			exchange = @Exchange(name = "${mq.config.exchange.name}", type = "x-delayed-message", arguments = @Argument(name = "x-delayed-type", value = "direct"))))
	@RabbitHandler
	public void mchResultNotify(Message message, Channel channel) throws IOException {
		try {
			if(message.getMessageProperties().getDeliveryTag()>=5){
				// 确认消息，从队列移除
				channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
				return;
			}
			String msg = new String(message.getBody());
			if(StringUtils.isNotEmpty(msg)){
				log.info("接收消息: " + new String(message.getBody(), "UTF-8"));
				MessageDto messageDto  = JSONUtil.toBean(msg,MessageDto.class);
				MchRefundNotifyReqDto reqDto =JSONUtil.toBean(messageDto.getMessageData(),MchRefundNotifyReqDto.class);
				R result = mchRefundNotify(reqDto);
				if(result.isSuccess()){
					// 确认消息，从队列移除
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
				}else{
					//重回队列
					channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
				}
			}
		} catch (Exception e) {
			//重新回到队列
			//requeue =true 重回队列，false 丢弃
			channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
		}
	}

	/**
	 *商户退款通知
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public R mchRefundNotify(MchRefundNotifyReqDto reqDto) {
		try {
			//参数校验
			reqDto.validateParam();
			//根据支付订单编号查询借据号
			QueryWrapper iouWrapper = new QueryWrapper();
			iouWrapper.eq("pay_order_no",reqDto.getOrderId());
			CrIouInfo crIouInfo = crIouInfoService.getOne(iouWrapper);
			if(null == crIouInfo){
				throw new CreditException(CreditError.NOT_FUND_IOU_INFO);
			}
			//恢复额度
//			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
//			quotaChangeReqDto.setMerchantId(crIouInfo.getMerchantId());
//			quotaChangeReqDto.setChangeType("03");
//			quotaChangeReqDto.setChangeAmout(new BigDecimal(reqDto.getRefundAmt()));
//			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
//			if(result.isFail()){
//				throw new CreditException(CreditError.RECOVERY_QUOTA_FAILD);
//			}
			//更新借据状态 -6退款成功
			updateCrIouInfo(reqDto.getOrderId(),CreditBillStatusEnum.REFUND_SUCCESS.getCode(),reqDto.getGalleryOrderId());
			if(!mchRefundNotifyFunder(crIouInfo,reqDto)){
				log.info("商户退款通知失败");
				saveReissueInfo(crIouInfo.getIouId(),CreditReissueModeEnum.MCH_REFUND_NOTIFY_FUNDER.getCode());
			}
			return R.ok();
		} catch (Exception e) {
			log.info("商户退款通知异常");
			throw new CreditException("",e.getMessage());
		}
	}

	/**
	 * 商户退款通知资方
	 * @param crIouInfo
	 * @param reqDto
	 * @return
	 */
	public boolean mchRefundNotifyFunder(CrIouInfo crIouInfo,MchRefundNotifyReqDto reqDto){
		MchRefundNotify mchRefundNotify = new MchRefundNotify();
		BeanUtils.copyProperties(crIouInfo,mchRefundNotify);
		BeanUtils.copyProperties(reqDto,mchRefundNotify);
		mchRefundNotify.setLoanAmt(String.valueOf(crIouInfo.getBorrowAmt()));
		mchRefundNotify.setTransTime(DateUtils.format(new Date(),"yyyyMMddHHmmss"));
		if(!CreditBillStatusEnum.PART_REPAY.getCode().equals(crIouInfo.getBillStatus()) || !CreditBillStatusEnum.REPAID.getCode().equals(crIouInfo.getBillStatus()) ){
			mchRefundNotify.setRepayNum("0");
			mchRefundNotify.setRepayAmt("0.00");
		}
		if(null == crIouInfo.getOverdueTotalAmt()){
			mchRefundNotify.setOverdueAmt("0.00");
		}
		mchRefundNotify.setRefundTime(DateUtils.format(new Date(),"yyyyMMddHHmmss"));
		log.info("商户退款通知入参：{}",mchRefundNotify);
		FunderInterDto funderInterDto = new FunderInterDto();
		funderInterDto.setMchRefundNotify(mchRefundNotify);
		ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
		log.info("商户退款通知出参：{}",resultRespDto);
		if(null == resultRespDto || "F".equals(resultRespDto.getResult())){
			return false;
		}
		return true;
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
					throw new CreditException(CreditError.NOT_FUND_REPAYMENT);
				}
				if(CreditRepayStatusEnum.REPAY_SUCCESS.getCode().equals(crRepaymentPlanQuery.getRepayStatus())){
					throw new CreditException(CreditError.HAS_BEEN_REPAID);
				}
				//根据借据号查询借据信息
				QueryWrapper wrapper = new QueryWrapper();
				wrapper.eq("pay_order_no",crRepaymentPlanQuery.getPayOrderId());
				CrIouInfo iouInfo = crIouInfoService.getOne(wrapper);
				if(null == iouInfo){
					throw new CreditException(CreditError.NOT_FUND_IOU_INFO);
				}
				//更新还款计划
				CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
				BeanUtils.copyProperties(crRepaymentPlanQuery,crRepaymentPlan);
				crRepaymentPlan.setActualRepayDate(LocalDateTime.now());//实际还款日期
				crRepaymentPlan.setActualRepayAmt(new BigDecimal(repayPlan.getRepayAmt()));//实际还款金额
				crRepaymentPlan.setRepayOrderId(repayPlan.getRepayOrderId());//还款订单编号
				crRepaymentPlan.setGalleryId(repayPlan.getGalleryOrderId());//还款交易流水号
				crRepaymentPlan.setRepayStatus(CreditRepayStatusEnum.REPAY_SUCCESS.getCode());//还款状态-已还款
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
					crIouInfo.setBillStatus(CreditBillStatusEnum.REPAID.getCode());//还款状态 -已还款
					payOrderUpdateReqDto.setRepayStatus(RepayStatusEnum.REPAY_SUCCESS.getCode());
					crIouInfo.setActualRepayEndTime(LocalDateTime.now());
				}else{
					payOrderUpdateReqDto.setRepayStatus(RepayStatusEnum.PART_REPAY.getCode());
					crIouInfo.setBillStatus(CreditBillStatusEnum.PART_REPAY.getCode());//借据状态-部分还款
				}
				//更新源订单表还款状态
				R orderResult = woopayOrderFeign.updateById(payOrderUpdateReqDto);
				if(orderResult.isFail()){
					throw new CreditException(CreditError.UPDATE_ORDER_INFO_FAILD);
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
				log.info("恢复额度出参：{}",result);
				if(result.isFail()){
					throw new CreditException(CreditError.RECOVERY_QUOTA_FAILD);
				}
			}
			//还款通知资方
			repaymentNotify(reqDto,true);
			return R.ok();
		} catch (Exception e) {
			log.info("更新还款计划异常", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 客户还款通知资方
	 * @return
	 */
	public boolean repaymentNotify(UpdatePaymentPlanReqDto reqDto,boolean type){
		try {
			RepaymentNotify repaymentNotify = new RepaymentNotify();
			repaymentNotify.setTransTime(DateUtils.format(new Date(),"yyyyMMddHHmmss"));
			List<RepaymentPlanListDto> repayPlanList = new ArrayList<>();
			String repayTotalAmt = "";
			for(UpdatePaymentPlanReqDto.RepayPlanList repayPlan:reqDto.getRepayPlanList()){
				//根据还款计划编号查询还款计划
				CrRepaymentPlan crRepaymentPlanQuery = crRepaymentPlanService.getById(repayPlan.getRepayPlanId());

				//根据借据号查询借据信息
				QueryWrapper wrapper = new QueryWrapper();
				wrapper.eq("pay_order_no",crRepaymentPlanQuery.getPayOrderId());
				CrIouInfo iouInfo = crIouInfoService.getOne(wrapper);

				repayTotalAmt = repayTotalAmt + repayPlan.getRepayAmt();
				repaymentNotify.setCustomerId(iouInfo.getCustomerId());

				RepaymentPlanListDto repayPlanListDto = new RepaymentPlanListDto();
				BeanUtils.copyProperties(crRepaymentPlanQuery,repayPlanListDto);
				repayPlanListDto.setGalleryOrderId(crRepaymentPlanQuery.getGalleryId());
				repayPlanListDto.setBorrowDate(iouInfo.getBorrowDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
				repayPlanListDto.setPlanRepayDate(crRepaymentPlanQuery.getPlanRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
				repayPlanListDto.setPlanRepayAmt(crRepaymentPlanQuery.getPlanRepayAmt().toString());
				repayPlanListDto.setCurrency(crRepaymentPlanQuery.getCurrency());
				repayPlanListDto.setCurrentDay(crRepaymentPlanQuery.getCurrentDay().toString());
				repayPlanListDto.setOverdueDay(crRepaymentPlanQuery.getOverdueDay().toString());
				repayPlanListDto.setActualRepayDate(crRepaymentPlanQuery.getActualRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
				repayPlanListDto.setActualRepayAmt(crRepaymentPlanQuery.getActualRepayAmt().toString());
				repayPlanList.add(repayPlanListDto);
			}
			repaymentNotify.setRepayTotalAmt(repayTotalAmt);
			repaymentNotify.setRepayPlanList(repayPlanList);
			log.info("客户还款通知入参：{}",repaymentNotify);
			FunderInterDto funderInterDto = new FunderInterDto();
			funderInterDto.setRepaymentNotify(repaymentNotify);
			ResultRespDto resultRespDto = funderManager.funderInter(funderInterDto);
			log.info("客户还款通知出参：{}",resultRespDto);
			if(null == resultRespDto || "F".equals(resultRespDto.getResult())){
				for(UpdatePaymentPlanReqDto.RepayPlanList repayPlan:reqDto.getRepayPlanList()) {
					if(type){
						saveReissueInfo(repayPlan.getRepayPlanId(),CreditReissueModeEnum.REPAY_NOTIFY_FUNDER.getCode());
					}else{
						return false;
					}
				}
			}
			return true;
		} catch (Exception e) {
			log.info("客户还款通知异常");
			return false;
		}
	}

	//更新借据信息状态
	public boolean updateCrIouInfo(String orderId, String status,String galleryId) {
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("pay_order_no",orderId);
		CrIouInfo crIouInfo = crIouInfoService.getOne(wrapper);
		if(StringUtils.isNotEmpty(galleryId)){
			crIouInfo.setGalleryId(galleryId);
		}
		crIouInfo.setBillStatus(status);
		return crIouInfoService.updateById(crIouInfo);
	}

	//更新还款计划状态
	public boolean updateCrRepaymentPlan(String repayOrderId, String status,String refundOrderId,String galleryOrderId) {
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("repay_order_id",repayOrderId);
		CrRepaymentPlan crRepaymentPlan = crRepaymentPlanService.getOne(wrapper);
		crRepaymentPlan.setRepayStatus(status);
		if(StringUtils.isNotEmpty(galleryOrderId)){
			crRepaymentPlan.setGalleryOrderId(galleryOrderId);
		}
		if(StringUtils.isNotEmpty(refundOrderId)){
			crRepaymentPlan.setRefundOrderId(refundOrderId);
		}
		return crRepaymentPlanService.updateById(crRepaymentPlan);
	}

	/**
	 * 生成补发信息表
	 */
	public boolean saveReissueInfo(String orgnReissueType,String reissueMode){
		CrReissueInfo crReissueInfo = new CrReissueInfo();
		crReissueInfo.setReissueId(sequence.nextNo());
		crReissueInfo.setOrgnReissueNo(orgnReissueType);
		crReissueInfo.setReissueMode(reissueMode);
		crReissueInfo.setReissueTimes(0);
		crReissueInfo.setReissueType(CreditReissueTypeEnum.FAILD.getCode());
		crReissueInfo.setCreatedTime(LocalDateTime.now());
		return crReissueInfoService.save(crReissueInfo);
	}

}