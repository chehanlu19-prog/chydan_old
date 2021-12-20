package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.RefundSplitManage;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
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
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired
	private RefundSplitManage refundSplitManage;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private PaySplitSchedule paySplitSchedule;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogSplitService orderLogSplitService;
	/**
	 * 执行退款分账
	 */
	public void refundSplitSchedule(){
		log.info("退款分账定时任务开始：");
		List<OrderLogRefund> orderLogRefundList = orderLogRefundService.queryByOrderStatus("",SplitStatusEnum.WAIT_SPLIT.getCode(),"","00");
		if(orderLogRefundList.isEmpty()){
			log.info("未查询到待退款的订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			if(orderLogRefund.getRefundId().equals(orderLogRefund.getPrntRefundId())){
				log.info("该退款订单为父退款订单，无需处理！");
				continue;
			}
			//1.根据源支付订单号，源外部订单号查询支付订单流水号
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
			log.info("退款原订单信息：{}",orderLogPay);
			//退款详细流程
			Map resultMap = refundSplitManage.refundSplitDetail(orderLogPay,orderLogRefund);
			List<OrderLogSplit> galleryList = (List<OrderLogSplit>) resultMap.get("galleryList");
			List<OrderLogSplit> bookList = (List<OrderLogSplit>) resultMap.get("bookList");
			OrderLogSplit loanSplit = (OrderLogSplit) resultMap.get("loanSplit");
			//通道分账
			boolean galleryFlag =paySplitSchedule.gallerySplit(galleryList);
			if (!galleryFlag && bookList.size()>0) {
				if(!accountManage.tradeAcctSplit(bookList)){
					continue;
				}
				//批量更新分账信息 已记账
				orderLogSplitService.updateBatchSplitInfo(bookList, SplitStatusEnum.ACCT_SUCCESS.getCode());
				//更新退款订单表的落账处理状态为：已记账
				orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"");
				//若资方放款成功则需要通知信贷中心，商户退款成功
				if(loanSplit !=null){
					//调信贷中心.商户退款通知接口
					R refundNotify = intoFeign.mchRefundNotify(mchRefundNotifyReqDto(orderLogRefund,orderLogPay.getOrderId(),loanSplit.getSplitId()));
					if(refundNotify.isFail()){
						continue;
					}
				}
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

}
