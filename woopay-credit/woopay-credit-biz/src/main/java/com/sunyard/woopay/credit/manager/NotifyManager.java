package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.constant.enums.QuotaChangeEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.exception.CreditException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.LoanNotifyRespDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.enums.CreditError;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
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
	private final StageRuleManager stageRuleManager;

	/**
	 * 放款通知
	 * 1.扣除商户及客户额度
	 * 2.生成借据及还款计划
	 * 3.通知资方
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public R loanNotify(CustLoanNotifyReqDto reqDto) {
		try {
			log.info("放款通知");
			//参数校验
			reqDto.validateParam();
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
			String repaymentPlanIouId = repaymentPlanManage.repaymentPlanCreate(createPaymentPlanReqDto);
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
			ResultRespDto resultRespDto = loanNotifyFunder(reqDto);
			log.info("放款通知资方出参：{}",resultRespDto);
			if(null == resultRespDto || "F".equals(resultRespDto.getResult())){
				updateCrIouInfo(reqDto.getOrderId(),"3",reqDto.getGalleryId());
			}
			updateCrIouInfo(reqDto.getOrderId(),"2",reqDto.getGalleryId());
			LoanNotifyRespDto loanNotifyRespDto = new LoanNotifyRespDto();
			loanNotifyRespDto.setIouId(repaymentPlanIouId);
			return R.ok(loanNotifyRespDto);
		} catch (Exception e) {
			log.info("放款通知异常", e);
			throw new CreditException("",e.getMessage());
		}
	}

	/**
	 * 放款通知资方
	 * @return
	 */
	public ResultRespDto loanNotifyFunder(CustLoanNotifyReqDto reqDto){
		//资方
		CustLoanNotify custLoanNotify = new CustLoanNotify();
		BeanUtils.copyProperties(reqDto,custLoanNotify);
		custLoanNotify.setCustomerId(reqDto.getCustomerId());
		custLoanNotify.setMerchantId(reqDto.getMerchantId());
		custLoanNotify.setTransTime(DateUtils.format(new Date(),"yyyyMMddHHmmss"));
		//根据订单号查询还款计划列表
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("pay_order_id",reqDto.getOrderId());
		List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.list(wrapper);
		if(crRepaymentPlanList.size() <= 0 ){
			throw new CreditException(CreditError.NOT_FUND_REPAYMENT);
		}
		List<RepayPlanListDto> repayPlanList = new ArrayList<>();
		for(CrRepaymentPlan list:crRepaymentPlanList){
			RepayPlanListDto repayPlanListDto = new RepayPlanListDto();
			BeanUtils.copyProperties(list,repayPlanListDto);
			repayPlanListDto.setBorrowDate(reqDto.getBorrowDate());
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
				if("2".equals(list.getRepayStatus())){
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
				if("2".equals(list.getRepayStatus())){
					//更新还款订单状态
					updateCrRepaymentPlan(list.getRepayOrderId(),"3","","");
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
			value = @Queue(value = "woopay_queue_biz_order_cust_refund_notify", durable = "true"),
			exchange = @Exchange(name = "woopay_exchange", type = "x-delayed-message")))
	@RabbitHandler
	public void custResultNotify(Message message, Channel channel) throws IOException {
		try {
			String msg = new String(message.getBody());
			if(StringUtils.isNotEmpty(msg)){
				log.info("接收消息: " + new String(message.getBody(), "UTF-8"));
				MessageDto messageDto = JSONUtil.toBean(msg,MessageDto.class);
				if(message.getMessageProperties().getDeliveryTag()>=5){
					// 确认消息，从队列移除
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
					return;
				}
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
			if("4".equals(crRepaymentPlan.getRepayStatus()) || "5".equals(crRepaymentPlan.getRepayStatus())){
				return R.ok("该笔订单已经退款成功");
			}
			//更新当前还款订单编号下的还款订单为已退款
			updateCrRepaymentPlan(reqDto.getRepayOrderId(),"4",reqDto.getRefundOrderId(),reqDto.getGalleryOrderId());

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
			BigDecimal unRepayAmt = BigDecimal.ZERO;
			for(CrRepaymentPlan list:crRepaymentPlanList){
				if("3".equals(list.getRepayStatus())){
					return R.ok("还有退款中的还款订单");
				}
				if("0".equals(list.getRepayStatus())){
					unRepayAmt = unRepayAmt.add(list.getPlanRepayAmt());
				}
				if("4".equals(list.getRepayStatus())){
					refundAmt = refundAmt.add(list.getActualRepayAmt());
				}
			}
			//恢复未还款订单额度
			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setCustomerId(crRepaymentPlan.getCustomerId());
			quotaChangeReqDto.setChangeType("03");
			quotaChangeReqDto.setChangeAmout(unRepayAmt);
			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				throw new CreditException(CreditError.RECOVERY_QUOTA_FAILD);
			}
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
				if("4".equals(list.getRepayStatus())){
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
				//更新该订单下所有借据状态为为-已退款，通知资方失败
				updateCrIouInfo(crRepaymentPlan.getPayOrderId(),"10","");
			}
			//更新该订单下所有借据状态为为-已退款，通知资方成功
			updateCrIouInfo(crRepaymentPlan.getPayOrderId(),"9","");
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
			value = @Queue(value = "woopay_queue_biz_order_mch_refund_notify", durable = "true"),
			exchange = @Exchange(name = "woopay_exchange", type = "x-delayed-message")))
	@RabbitHandler
	public void mchResultNotify(Message message, Channel channel) throws IOException {
		try {
			String msg = new String(message.getBody());
			if(StringUtils.isNotEmpty(msg)){
				log.info("接收消息: " + new String(message.getBody(), "UTF-8"));
				MessageDto messageDto  = JSONUtil.toBean(msg,MessageDto.class);
				if(message.getMessageProperties().getDeliveryTag()>=4){
					// 确认消息，从队列移除
					channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
					return;
				}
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
			QuotaChangeReqDto quotaChangeReqDto = new QuotaChangeReqDto();
			quotaChangeReqDto.setMerchantId(crIouInfo.getMerchantId());
			quotaChangeReqDto.setChangeType("03");
			quotaChangeReqDto.setChangeAmout(new BigDecimal(reqDto.getRefundAmt()));
			R result = creditQuotaManager.quotaChange(quotaChangeReqDto);
			if(result.isFail()){
				throw new CreditException(CreditError.RECOVERY_QUOTA_FAILD);
			}
			//更新借据状态 -4商户退款成功
			updateCrIouInfo(reqDto.getOrderId(),"6",reqDto.getGalleryOrderId());
			mchRefundNotifyFunder(crIouInfo,reqDto);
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
		if(!"4".equals(crIouInfo.getBillStatus()) || !"5".equals(crIouInfo.getBillStatus()) ){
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
			updateCrIouInfo(reqDto.getOrderId(),"8",reqDto.getGalleryOrderId());
		}
		return updateCrIouInfo(reqDto.getOrderId(),"7",reqDto.getGalleryOrderId());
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
		crIouInfoService.updateById(crIouInfo);
		return true;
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
		crRepaymentPlanService.updateById(crRepaymentPlan);
		return true;
	}

}



