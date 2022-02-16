package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.QuotaChangeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustBorrowCancelReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.manager.AdjustReturnManage;
import com.sunyard.woopay.service.order.manager.PayNotifyManager;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description:订单关闭服务
 * @Auther: guangw.dang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class OrderCloseSchedule {

	private final OrderLogPayService orderLogPayService;
	private final OrderLogAdjustService orderLogAdjustService;

	@Autowired
	private PayNotifyManager payNotifyManager;

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private AdjustReturnManage adjustReturnManage;

	/**
	 * 订单关闭服务
	 * @return
	 */
	@XxlJob("orderCloseHandler")
	public void orderClose() {
		log.info("订单关闭服务开始！");
		//查询支付订单流水表 条件：支付状态：待支付，订单超时时间大于等于当前时间
		List<OrderLogPay> orderList = orderLogPayService.queryByQuotaStatus(OrderStatusEnum.WAIT_PAY.getCode(), null,100);
		if(orderList.isEmpty()){
			log.info("未查询到订单列表！");
			return;
		}
		//执行订单关闭事务
		for(OrderLogPay orderLogPay :orderList){
			try {
				OrderLogPay ordPay = new OrderLogPay();
				if(QuotaChangeEnum.FREEZE.getCode().equals(orderLogPay.getQuotaUpdateStatus())){
					//执行订单关闭事务
					payNotifyManager.creditQuotaChange(orderLogPay);
					ordPay.setQuotaUpdateStatus("01");//额度恢复
				}
				//更新订单表的额度变更状态为：取消冻结，订单状态：订单关闭
				ordPay.setOrderId(orderLogPay.getOrderId());
				ordPay.setOrderStatus(OrderStatusEnum.PAY_CANCEL.getCode());
				ordPay.setOrderStatusDesc(OrderStatusEnum.PAY_CANCEL.getMsg());
				ordPay.setUpdatedTime(LocalDateTime.now());
				log.info("更新支付订单流水表的支付状态入参:{}",ordPay);
				if(!orderLogPayService.updateById(ordPay)){
					log.info("更新订单【"+ordPay.getOrderId()+"】状态为:订单关闭时失败！");
				}

	/*			//当改订单使用过优惠券时，通知营销中心回退优惠券，并修改订单调整表的状态
				List<OrderLogAdjust> list = orderLogAdjustService.queryByOrderId(orderLogPay.getOrderId());
				if (!list.isEmpty()) {
					log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，开始进行优惠券回退！");
					R r = adjustReturnManage.adjustReturn(orderLogPay.getOrderId());
					if(r.isSuccess()){
						log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，优惠券回退发送成功！");
						orderLogAdjustService.returnByOrderId(orderLogPay.getOrderId());
					}else {
						log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，优惠券回退发送失败！");
					}
				}
*/
				//分期付的支付订单关闭时，发借款申请取消通知
				log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，开始进行借款申请取消通知发送！");
				if(orderLogPay.getBizType().equals(BizTypeEnum.STAGE.getCode())){
					CustBorrowCancelReqDto custBorrowCancelReqDto = new CustBorrowCancelReqDto();
					custBorrowCancelReqDto.setOrderId(orderLogPay.getOrderId());
					R r1 = intoFeign.borrowCancel(custBorrowCancelReqDto, SecurityConstants.FROM_IN);
					if(r1.isFail()){
						log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，借款申请取消通知发送失败！");
					}else {
						log.info("订单【"+orderLogPay.getOrderId()+"】关闭时，借款申请取消通知发送成功！");
					}
				}
				payNotifyManager.updateAdjustOrder(orderLogPay);
			}catch (Exception e){
				log.info("当前订单号【{}】关闭失败",orderLogPay.getOrderId(),e);
			}
		}
		log.info("订单关闭服务结束！");
	}
}
