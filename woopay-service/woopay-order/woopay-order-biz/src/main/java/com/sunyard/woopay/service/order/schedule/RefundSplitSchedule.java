package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustRefundApplyReqDto;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.AdjustReturnManage;
import com.sunyard.woopay.service.order.manager.ExecuteRefundSplit;
import com.sunyard.woopay.service.order.service.*;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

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
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

	@Autowired
	private ExecuteRefundSplit executeRefundSplit;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	@Autowired
	private IntoFeign intoFeign;

	private final AdjustReturnManage adjustReturnManage;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogAdjustService orderLogAdjustService;
	/**
	 * 执行退款分账
	 */
	@XxlJob("refundSplitHandler")
	public void refundSplitSchedule(){
		log.info("退款分账定时任务开始：");
		List<OrderLogRefund> orderLogRefundList = orderLogRefundService.queryByOrderStatus(RefundStatusEnum.WAIT_REFUND.getCode(),SplitStatusEnum.WAIT_SPLIT.getCode(),null,null);
		if(orderLogRefundList.isEmpty()){
			log.info("未查询到待退款的订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			try {
				log.info("退款订单号：【{}】开始退款分账",orderLogRefund.getRefundId());
				if(orderLogRefund.getRefundId().equals(orderLogRefund.getPrntRefundId())){
					log.info("该退款订单为父退款订单，无需处理！");
					continue;
				}
				//1.根据源支付订单号，源外部订单号查询支付订单流水号
				OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
				//2.原支付订单必须先记账完成，才能开始退款分账
				if(!ChargeOffStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogPay.getChargeOffStatus())){
					log.info("原交易订单未记账成功，等待记账成功后再处理！");
					continue;
				}
				if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
					// 根据 父退款订单号+退款类型为退还款 查询所有还款退款订单
					QueryWrapper<OrderLogRefund> refundQueryWrapper = new QueryWrapper<>();
					refundQueryWrapper.eq("PRNT_REFUND_ID", orderLogRefund.getRefundId());
					refundQueryWrapper.notIn("REFUND_ID",orderLogRefund.getRefundId());
					refundQueryWrapper.eq("REFUND_TYPE", RefundTypeEnum.REFUND.getCode());
					List<OrderLogRefund> repayRefundOrderList = orderLogRefundService.list(refundQueryWrapper);
					if(!repayRefundOrderList.isEmpty()){
						BigDecimal applyAmount = orderLogRefund.getOrderSumAmt();
						//遍历 需要退款分账的退款订单 计算总还款金额
						for (OrderLogRefund subRepayRefundOrder: repayRefundOrderList) {
							applyAmount = applyAmount.add(subRepayRefundOrder.getOrderSumAmt());
						}
						CustRefundApplyReqDto custRefundApplyReqDto = new CustRefundApplyReqDto();
						custRefundApplyReqDto.setOrderId(orderLogRefund.getRefundOriOrderId());
						custRefundApplyReqDto.setRefundAmt(applyAmount.toString());
						log.info("调信贷-客户退款申请入参：{}",custRefundApplyReqDto);
						R result = intoFeign.custRefundApply(custRefundApplyReqDto, SecurityConstants.FROM_IN);
						log.info("调信贷-客户退款申请出参：{}",result);
						if (result.isFail()) {
							log.error("调信贷-客户退款申请失败：{} 退款订单号{} ", result.getMsg(),orderLogRefund.getRefundId());
							continue;
						}
					}
				}else if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
					QueryWrapper<OrderLogRefund> refundQueryWrapper = new QueryWrapper<>();
					refundQueryWrapper.eq("PRNT_REFUND_ID", orderLogRefund.getPrntRefundId());
					refundQueryWrapper.eq("REFUND_TYPE", RefundTypeEnum.PAY.getCode());
					OrderLogRefund payRefund = orderLogRefundService.getOne(refundQueryWrapper);
					if(payRefund == null){
						log.error("未查询到原还款订单对应的支付退款订单，分账失败， 退款订单号：{} ",orderLogRefund.getRefundId());
						continue;
					}
					if(!SplitStatusEnum.ACCT_SUCCESS.getCode().equals(payRefund.getSplitStatus())){
						log.error("原支付单分分账成功，等待原支付单分账成功后再分账，退款订单号：{} ",orderLogRefund.getRefundId());
						continue;
					}

				}

				//退款详细流程
				Map resultMap = executeRefundSplit.refundSplitDetail(orderLogPay,orderLogRefund);
				log.info("分账信息：{}",resultMap);
				List<OrderLogSplit> galleryList = (List<OrderLogSplit>) resultMap.get("galleryList");
				List<OrderLogSplit> bookList = (List<OrderLogSplit>) resultMap.get("bookList");
				OrderLogSplit loanSplit = (OrderLogSplit) resultMap.get("loanSplit");
				//调支付通道进行支付分账处理
				if(!paySplitSchedule.gallerySplit(galleryList)){
					log.error("通道分账失败！");
					continue;
				}
				//更新退款订单表的分账状态为：已分账
				orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.SPLIT_SUCCESS.getCode(),"","");
				if (bookList.size()>0) {
					if(!accountManage.tradeAcctSplit(bookList)){
						continue;
					}
					//批量更新分账信息表的记账状态： 已记账
					orderLogSplitService.updateBatchSplitInfo(bookList, SplitStatusEnum.ACCT_SUCCESS.getCode());
				}
				//更新退款订单表的记账状态为：已记账
				orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
				//通知营销
				notifyMkt(orderLogRefund);
				//若资方放款成功则需要通知信贷中心，商户退款成功
				log.info("分账信息resultMap：{}",resultMap);
				if(!BizTypeEnum.REPAY.getCode().equals(orderLogPay.getBizType()) && loanSplit !=null){
					//调信贷中心.商户退款通知接口
					MchRefundNotifyReqDto reqDto = mchRefundNotifyReqDto(orderLogPay.getOrderId(),loanSplit);
					log.info("调信贷中心.商户退款通知接口入参：{}",reqDto);
					R result = intoFeign.mchRefundNotify(reqDto,SecurityConstants.FROM_IN);
					log.info("调信贷中心.商户退款通知接口出参：{}",result);
					if(!result.isSuccess()){
						log.error("调信贷中心.商户退款通知接失败:{}",result.getMsg());
					}
					/*NotifyService notifyService = notifyServiceMap.get("mch");
					if(notifyService == null){
						throw new RuntimeException("不支持该交易类型");
					}
					notifyService.sendMessage(JSONUtil.toJsonStr(reqDto));*/
				}
			}catch (Exception e){
				log.error("当前退款订单号【{}】分账失败",orderLogRefund.getRefundId(),e);
				XxlJobHelper.log(e);
			}
		}
	}

	/**
	 * 商户退款通知
	 * @return
	 */
	public MchRefundNotifyReqDto mchRefundNotifyReqDto(String orderId, OrderLogSplit orderLogSplit){
		MchRefundNotifyReqDto mchRefundNotifyReqDto = new MchRefundNotifyReqDto();
		mchRefundNotifyReqDto.setGalleryOrderId(orderLogSplit.getSplitId());
		mchRefundNotifyReqDto.setOrderId(orderId);
		mchRefundNotifyReqDto.setRefundAmt(orderLogSplit.getSplitAmt().toString());
		return mchRefundNotifyReqDto;
	}

	/**
	 * 退款分账成功后，通知消息中心，优惠券归还
	 * @param orderLogRefund
	 */
	public void notifyMkt(OrderLogRefund orderLogRefund){
		//根据支付订单号查询营销调整流水
		QueryWrapper splitWrapper = new QueryWrapper();
		splitWrapper.eq("order_id",orderLogRefund.getRefundOriOrderId());
		List<OrderLogAdjust> orderLogAdjustList = orderLogAdjustService.list(splitWrapper);
		if(orderLogAdjustList.isEmpty()){
			log.info("无营销调整，无需通知营销中心");
			return;
		}
		//通知营销中心回退优惠券，并修改订单调整表的状态
		R r = adjustReturnManage.adjustReturn(orderLogRefund.getRefundOriOrderId());
		if(!r.isSuccess()){
			log.error("调消息中心，通知营销中心优惠券归还接口失败！！");
			return;
		}
		if(!orderLogAdjustService.returnByOrderId(orderLogRefund.getRefundOriOrderId())){
			log.error("批量更新订单调整表状态为已退回时失败！");
		}

	}

}
