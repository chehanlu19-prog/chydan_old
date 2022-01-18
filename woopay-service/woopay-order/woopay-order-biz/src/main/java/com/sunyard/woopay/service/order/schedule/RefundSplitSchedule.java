package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RefundStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.R;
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
				//退款详细流程
				Map resultMap = executeRefundSplit.refundSplitDetail(orderLogPay,orderLogRefund);
				log.info("分账信息：{}",resultMap);
				List<OrderLogSplit> galleryList = (List<OrderLogSplit>) resultMap.get("galleryList");
				List<OrderLogSplit> bookList = (List<OrderLogSplit>) resultMap.get("bookList");
				OrderLogSplit loanSplit = (OrderLogSplit) resultMap.get("loanSplit");
				//调支付通道进行支付分账处理
				if(!paySplitSchedule.gallerySplit(galleryList)){
					log.info("通道分账失败！");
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
				if(loanSplit !=null){
					//调信贷中心.商户退款通知接口
					MchRefundNotifyReqDto reqDto = mchRefundNotifyReqDto(orderLogRefund,orderLogPay.getOrderId(),loanSplit.getSplitId());
					NotifyService notifyService = notifyServiceMap.get("mch");
					if(notifyService == null){
						throw new RuntimeException("不支持该交易类型");
					}
					notifyService.sendMessage(JSONUtil.toJsonStr(reqDto));
				}
			}catch (Exception e){
				log.info("当前退款订单号【{}】分账失败",orderLogRefund.getRefundId(),e);
				XxlJobHelper.log(e);
			}
		}
	}

	/**
	 * 商户退款通知
	 * @return
	 */
	public MchRefundNotifyReqDto mchRefundNotifyReqDto(OrderLogRefund orderLogRefund, String orderId, String galleryOrderId){
		MchRefundNotifyReqDto mchRefundNotifyReqDto = new MchRefundNotifyReqDto();
		mchRefundNotifyReqDto.setGalleryOrderId(galleryOrderId);
		mchRefundNotifyReqDto.setOrderId(orderId);
		mchRefundNotifyReqDto.setRefundAmt(orderLogRefund.getOrderShRefundAmt().toString());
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
			log.info("调消息中心，通知营销中心优惠券归还接口失败！！");
			return;
		}
		if(!orderLogAdjustService.returnByOrderId(orderLogRefund.getRefundOriOrderId())){
			log.info("批量更新订单调整表状态为已退回时失败！");
		}

	}

}
