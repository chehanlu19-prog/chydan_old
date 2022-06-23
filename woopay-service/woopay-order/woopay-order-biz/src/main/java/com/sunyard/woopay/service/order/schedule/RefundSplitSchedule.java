package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustRefundApplyReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.mapper.OrderLogRefundMapper;
import com.sunyard.woopay.service.order.dto.order.RefundSplitDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.manager.ExecuteRefundSplit;
import com.sunyard.woopay.service.order.manager.SendMessage;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * @Description:退款分账
 * @Auther: li.xiang
 * @create: 2021/12/20
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundSplitSchedule {

	@Autowired
	private ExecuteRefundSplit executeRefundSplit;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private SendMessage sendMessage;

	@Autowired
	OrderLogRefundMapper orderLogRefundMapper;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	/**
	 * 执行退款分账
	 */
	@XxlJob("refundSplitHandler")
	public void refundSplitSchedule(){
		log.info("退款分账定时任务开始：");
		List<OrderLogRefund> orderLogRefundList = orderLogRefundMapper.getWaitRefundSplitOrder(LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")),LocalDateTime.now().minus( 5, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		//List<OrderLogRefund> orderLogRefundList = orderLogRefundService.queryByOrderStatus(RefundStatusEnum.WAIT_REFUND.getCode(),SplitStatusEnum.WAIT_SPLIT.getCode(),null,null);
		if(orderLogRefundList.isEmpty()){
			log.info("未查询到待退款的订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			try {
				execteRefundSplit(orderLogRefund);
			}catch (Exception e){
				log.error("当前退款订单号【{}】分账失败",orderLogRefund.getRefundId(),e);
				sendMessage.sendRefundExceToMessage(orderLogRefund.getRefundId(),e.getMessage());
				XxlJobHelper.log(e);
			}
		}
	}

	@Klock(keys = {"#orderLogRefund.refundId"})
	public void execteRefundSplit(OrderLogRefund orderLogRefund){
		log.info("退款订单号：【{}】开始退款分账",orderLogRefund.getRefundId());
		//1.根据源支付订单号，源外部订单号查询支付订单流水号
		OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
		//2.原支付订单必须先记账完成，才能开始退款分账
		if(!ChargeOffStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogPay.getChargeOffStatus())){
			log.info("原交易订单未记账成功，等待记账成功后再处理！");
			return;
		}
		//3.原支付订单必须先分账完成，才能开始退款分账
		if(!SplitStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogPay.getSplitStatus())){
			log.info("原交易订单未分账成功，等待分分账成功后再处理！");
			return;
		}
		if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
			//退支付分账检查
			boolean flag = refundPayCheck(orderLogRefund);
			if(!flag){
				return;
			}
			RefundSplitDto  refundSplitDto = executeRefundSplit.refundPaySplit(orderLogPay,orderLogRefund);
			executeRefundSplit.refundPayGallerySplit(refundSplitDto.getGallerySplitList(),refundSplitDto.getBookSplitList(),refundSplitDto.getFunderRefundSplit(),orderLogPay,orderLogRefund);

		}else if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
			//退还款分账检查
			boolean flag = refundRepayCheck(orderLogRefund);
			if(!flag){
				return;
			}
			RefundSplitDto refundSplitDto = executeRefundSplit.refundRepaySplit(orderLogPay,orderLogRefund);
			executeRefundSplit.refundPayGallerySplit(refundSplitDto.getGallerySplitList(),refundSplitDto.getBookSplitList(),null,orderLogPay,orderLogRefund);
		}
	}

	/**
	 * 退支付单检查
	 * 1.还款通知是否成功
	 * 2.退款申请
	 * @param orderLogRefund
	 * @return
	 */
	public boolean refundPayCheck(OrderLogRefund orderLogRefund){
		// 根据 父退款订单号+退款类型为退还款 查询所有还款退款订单
		QueryWrapper<OrderLogRefund> refundQueryWrapper = new QueryWrapper<>();
		refundQueryWrapper.eq("PRNT_REFUND_ID", orderLogRefund.getPrntRefundId());
		refundQueryWrapper.eq("REFUND_TYPE", RefundTypeEnum.REFUND.getCode());
		List<OrderLogRefund> repayRefundOrderList = orderLogRefundService.list(refundQueryWrapper);
		log.info("repayRefundOrderList:{}",repayRefundOrderList);
		//当退款有还款订单 && 还款订单未做向资方申请退款
		if(!repayRefundOrderList.isEmpty() && RefundApplyStatusEnum.NO_APPLY.getCode().equals(orderLogRefund.getRefundApplyStatus())){
			boolean flag = true;
			//查询源还款订单是否还款通知资方成功
			BigDecimal applyAmount = BigDecimal.ZERO;
			//遍历 需要退款分账的退款订单 计算总还款金额
			for (OrderLogRefund subRepayRefundOrder: repayRefundOrderList) {
				log.info("查询源还款订单是否还款通知资方成功");
				OrderLogPay oriPay = orderLogPayService.getById(subRepayRefundOrder.getRefundOriOrderId());
				if(null != oriPay && RepayNotifyStatusEnum.NO_NOTIFY.getCode().equals(oriPay.getRepayNotifyStatus())){
					flag = false;
					log.info("该还款订单还未通知资方还款成功，等待通知成功后处理");
					continue;
				}
				applyAmount = applyAmount.add(subRepayRefundOrder.getOrderSumAmt());
			}
			if(!flag){
				return false;
			}
			CustRefundApplyReqDto custRefundApplyReqDto = new CustRefundApplyReqDto();
			custRefundApplyReqDto.setOrderId(orderLogRefund.getRefundOriOrderId());
			custRefundApplyReqDto.setRefundAmt(applyAmount.toString());
			log.info("调信贷-客户退款申请入参：{}",custRefundApplyReqDto);
			R result = intoFeign.custRefundApply(custRefundApplyReqDto, SecurityConstants.FROM_IN);
			log.info("调信贷-客户退款申请出参：{}",result);
			if (result.isFail()) {
				log.error("调信贷-客户退款申请失败：{} 退款订单号{} ", result.getMsg(),orderLogRefund.getRefundId());
				throw new OrderException("调信贷-客户退款申请失败："+result.getMsg()+" 退款订单号"+orderLogRefund.getRefundId());
			}
			//更新客户向资方退款申请状态 -已申请
			OrderLogRefund upApplySts = new OrderLogRefund();
			upApplySts.setRefundId(orderLogRefund.getRefundId());
			upApplySts.setRefundApplyStatus(RefundApplyStatusEnum.APPLYED.getCode());
			orderLogRefundService.updateById(upApplySts);
		}
		return true;
	}

	/**
	 * 退还款检查
	 * 1.退支付单分账是否完成
	 * @param orderLogRefund
	 * @return
	 */
	public boolean refundRepayCheck(OrderLogRefund orderLogRefund){
		QueryWrapper<OrderLogRefund> refundQueryWrapper = new QueryWrapper<>();
		refundQueryWrapper.eq("PRNT_REFUND_ID", orderLogRefund.getPrntRefundId());
		refundQueryWrapper.eq("REFUND_TYPE", RefundTypeEnum.PAY.getCode());
		OrderLogRefund payRefund = orderLogRefundService.getOne(refundQueryWrapper);
		if(payRefund == null){
			log.error("未查询到原还款订单对应的支付退款订单，分账失败， 退款订单号：{} ",orderLogRefund.getRefundId());
			throw new OrderException("未查询到原还款订单对应的支付退款订单，分账失败");
		}
		if(!SplitStatusEnum.ACCT_SUCCESS.getCode().equals(payRefund.getSplitStatus())){
			log.error("退支付单未分账成功，等待退支付单分账成功后再分账，退款订单号：{} ",orderLogRefund.getRefundId());
			return false;
		}
		return true;
	}

}
