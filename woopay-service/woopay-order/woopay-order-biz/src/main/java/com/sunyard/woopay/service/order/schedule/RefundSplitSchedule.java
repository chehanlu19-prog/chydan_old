package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.MchRefundNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.ExecuteRefundSplit;
import com.sunyard.woopay.service.order.service.NotifyService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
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

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired
	private ExecuteRefundSplit executeRefundSplit;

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
	@XxlJob("refundSplitHandler")
	public void refundSplitSchedule(){
		log.info("退款分账定时任务开始：");
		List<OrderLogRefund> orderLogRefundList = orderLogRefundService.queryByOrderStatus("",SplitStatusEnum.WAIT_SPLIT.getCode(),"","00");
		if(orderLogRefundList.isEmpty()){
			log.info("未查询到待退款的订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			try {
				if(orderLogRefund.getRefundId().equals(orderLogRefund.getPrntRefundId())){
					log.info("该退款订单为父退款订单，无需处理！");
					orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
					continue;
				}
				//1.根据源支付订单号，源外部订单号查询支付订单流水号
				OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
				log.info("退款原订单信息：{}",orderLogPay);
				if(!ChargeOffStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogPay.getChargeOffStatus())){
					log.info("原交易订单未记账成功，等待记账成功后再处理！");
					continue;
				}
				if(orderLogPay.getBizType().equals(BizTypeEnum.ALL.getCode())){
					log.info("该笔订单为全额付款订单，不做分账，订单号为{}",orderLogPay.getOrderId());
					//更新退款订单表的分账状态为：已记账
					orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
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
				//更新退款订单表的落账处理状态为：已分账
				orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.SPLIT_SUCCESS.getCode(),"","");
				if (bookList.size()>0) {
					if(!accountManage.tradeAcctSplit(bookList)){
						continue;
					}
					//批量更新分账信息 已记账
					orderLogSplitService.updateBatchSplitInfo(bookList, SplitStatusEnum.ACCT_SUCCESS.getCode());
				}
				//更新退款订单表的分账状态为：已记账
				orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");

				//若资方放款成功则需要通知信贷中心，商户退款成功
				if(loanSplit !=null){
					//调信贷中心.商户退款通知接口
					MchRefundNotifyReqDto reqDto = mchRefundNotifyReqDto(orderLogRefund,orderLogPay.getOrderId(),loanSplit.getSplitId());
					NotifyService notifyService = notifyServiceMap.get("mch");
					if(notifyService == null){
						throw new RuntimeException("不支持该交易类型");
					}
					notifyService.sendMessage(JSONUtil.toJsonStr(reqDto));
				/*	//更新退款订单表的信贷通知状态为：已记账
					boolean updateFlag = orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), "", "","", NotifyCreditStatusEnum.MCH_NOTIFY_SUCCESS.getCode());
					if(!updateFlag){
						log.info("更新退款订单表的信贷通知状态为：已记账失败");
						continue;
					}*/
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

}
