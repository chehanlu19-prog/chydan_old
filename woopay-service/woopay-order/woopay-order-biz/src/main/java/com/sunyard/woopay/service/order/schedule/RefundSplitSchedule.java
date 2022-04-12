package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustRefundApplyReqDto;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.ExecuteRefundSplit;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
	private ExecuteRefundSplit executeRefundSplit;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	@Autowired
	private IntoFeign intoFeign;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogSplitService orderLogSplitService;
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
				//3.原支付订单必须先分账完成，才能开始退款分账
				if(!SplitStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogPay.getSplitStatus())){
					log.info("原交易订单未分账成功，等待分分账成功后再处理！");
					continue;
				}
				if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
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
							if(!RefundApplyStatusEnum.APPLYED.getCode().equals(orderLogRefund.getRefundApplyStatus())){
								log.info("查询源还款订单是否还款通知资方成功");
								OrderLogPay oriPay = orderLogPayService.getById(subRepayRefundOrder.getRefundOriOrderId());
								if(null == oriPay){
									flag = false;
									log.error("查询还款源支付订单失败");
									continue;
								}
								if(RepayNotifyStatusEnum.NO_NOTIFY.getCode().equals(oriPay.getRepayNotifyStatus())){
									flag = false;
									log.info("该还款订单还未通知资方还款成功，等待通知成功后处理");
									continue;
								}
							}
							applyAmount = applyAmount.add(subRepayRefundOrder.getOrderSumAmt());
						}
						if(!flag){
							continue;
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
						//更新客户向资方退款申请状态 -已申请
						OrderLogRefund upApplySts = new OrderLogRefund();
						upApplySts.setRefundId(orderLogRefund.getRefundId());
						upApplySts.setRefundApplyStatus(RefundApplyStatusEnum.APPLYED.getCode());
						orderLogRefundService.updateById(upApplySts);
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

}
