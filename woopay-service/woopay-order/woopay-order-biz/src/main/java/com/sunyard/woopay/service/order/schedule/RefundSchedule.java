package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.enums.RefundStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.channel.dto.response.RefundResDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.manager.ExecuteRefundGallery;
import com.sunyard.woopay.service.order.manager.RefundNotifyManager;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description:退款进程调度
 * @Auther: li.xiang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundSchedule {

	@Autowired(required = false)
	private ExecuteRefundGallery executeRefundGallery;

	@Autowired
	private RefundNotifyManager refundNotifyManager;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	/**
	 * 执行退款
	 */
	public void refundSchedule(){
		log.info("退款定时任务开始：");
		List<OrderLogRefund> orderLogRefundList = orderLogRefundService.queryByOrderStatus(RefundStatusEnum.WAIT_REFUND.getCode(),SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
		if(orderLogRefundList.isEmpty()){
			log.info("未查询到待退款的订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			if(orderLogRefund.getRefundId().equals(orderLogRefund.getPrntRefundId())){
				log.info("该退款订单为父退款订单，无需处理！");
				continue;
			}
			try {
				//通道退款
				RefundResDto resDto = executeRefundGallery.galleryRefund(orderLogRefund);
				//退款状态，10=受理成功，20=退款成功，30=退款失败，40=退票
				RefundResultNotifyReqDto notifyRespDto = new RefundResultNotifyReqDto();
				if(resDto.getStatus().equals("20")){
					notifyRespDto.setOrderStatus("3");
				}else if(resDto.getStatus().equals("30")||resDto.getStatus().equals("40")){
					notifyRespDto.setOrderStatus("4");
				}
				notifyRespDto.setRefundId(resDto.getTxSN());
				notifyRespDto.setResponseTime(resDto.getResponseTime());
				notifyRespDto.setResponseCode(resDto.getResponseCode());
				notifyRespDto.setResponseMessage(resDto.getResponseMessage());
				log.info("调退款结果通知服务入参：{}",notifyRespDto);
				refundNotifyManager.refundResultNotify(notifyRespDto);
			}catch (Exception e){
				log.info("当前退款订单号【{}】退款失败",orderLogRefund.getRefundId(),e);
			}
		}
		log.info("退款定时任务结束：");
	}



}
