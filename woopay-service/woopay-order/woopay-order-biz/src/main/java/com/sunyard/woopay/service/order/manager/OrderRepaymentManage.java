package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.OrderPaymentCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PaymentOrderInfoDto;
import com.sunyard.woopay.service.order.dto.resp.OrderPaymentCreateRespDto;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @description:订单还款
 * @author: ali.lv
 * @create: 2021/12/5 10:36 上午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class OrderRepaymentManage {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	private final OrderLogPayService orderLogPayService;

	/**
	 * 还款订单预创建
	 * @param reqDto
	 * @return
	 */
	public R orderRepaymentCreate(OrderPaymentCreateReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();
			reqDto.getOrderInfo().validateParam();

			OrderLogPay orderLogPay = new OrderLogPay();
			BeanUtils.copyProperties(reqDto, orderLogPay);
			// 生成主键
			String id = sequence.nextNo();
			orderLogPay.setOrderId(id);
			//超时时间
			String overTime = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
			orderLogPay.setPayOrderOvertime(overTime);//订单超时时间
			orderLogPay.setRequestTime(LocalDateTime.now());//请求时间
			PaymentOrderInfoDto paymentOrderInfoDto = reqDto.getOrderInfo();
			BeanUtils.copyProperties(paymentOrderInfoDto, orderLogPay);
			orderLogPay.setBizType("02");//支付类型 -还款
			orderLogPay.setOrderStatus("1");//1 已下单、2 支付中、3 已支付、 4 已取消
			orderLogPay.setOrderStatusDesc("已下单");
			orderLogPay.setCurrency("CNY");
			orderLogPay.setDevcInfo(reqDto.getDevcInfo());
			orderLogPay.setOrderSumAmt(paymentOrderInfoDto.getSumAmt());//订单总金额
			orderLogPayService.saveInfo(orderLogPay);

			List<PaymentOrderInfoDto.SubOrderList> orderInfoDtoList = reqDto.getOrderInfo().getSubOrderList();
			for(int i=0; i<orderInfoDtoList.size(); i++){
				OrderLogPay subOrderLogPay = new OrderLogPay();
				//根据源支付订单号，查询支付订单流水号
				OrderLogPay getOrderLogPay =orderLogPayService.queryByOrderId(orderInfoDtoList.get(i).getOriOrderId(),"");
				if(orderLogPay==null){
					return  R.failed("未查询到订单信息！");
				}
				BeanUtils.copyProperties(getOrderLogPay, subOrderLogPay);
				BeanUtils.copyProperties(reqDto, subOrderLogPay);
				// 生成主键
				String subId = sequence.nextNo();
				subOrderLogPay.setOrderId(subId);
				subOrderLogPay.setPrntOrderId(id);//父订单编号
				subOrderLogPay.setOutOrderId(orderInfoDtoList.get(i).getSubOutOrdId());
				subOrderLogPay.setPayOrderOvertime(orderLogPay.getPayOrderOvertime());//订单超时时间
				subOrderLogPay.setRequestTime(LocalDateTime.now());//请求时间
				subOrderLogPay.setFunderId(orderInfoDtoList.get(i).getFunderId());
				subOrderLogPay.setBizType("02");//支付类型 -还款
				subOrderLogPay.setOrderStatus("1");//1 已下单、2 支付中、3 已支付、 4 已取消
				subOrderLogPay.setOrderStatusDesc("已下单");
				subOrderLogPay.setDevcInfo(reqDto.getDevcInfo());
				PaymentOrderInfoDto subPaymentOrderInfoDto = reqDto.getOrderInfo();
				BeanUtils.copyProperties(subPaymentOrderInfoDto, subOrderLogPay);
				subOrderLogPay.setRepayOriOrderId(orderInfoDtoList.get(i).getOriOrderId());//付款源订单号
				subOrderLogPay.setIouId(orderInfoDtoList.get(i).getIouId());//借据号
				subOrderLogPay.setRepayPlanId(orderInfoDtoList.get(i).getRepayPlanId());//还款订单编号
				orderLogPayService.saveInfo(subOrderLogPay);
			}
			//返回参数
			OrderPaymentCreateRespDto orderPaymentCreateRespDto = new OrderPaymentCreateRespDto();
			orderPaymentCreateRespDto.setOrderId(id);
			return R.ok(orderPaymentCreateRespDto);
		} catch (Exception e) {
			log.error("支付订单创建，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}
}
