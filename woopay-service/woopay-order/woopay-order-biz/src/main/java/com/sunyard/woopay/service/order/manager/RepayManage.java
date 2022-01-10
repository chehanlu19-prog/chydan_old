package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.exchange.dto.SubRrecreateRepayOrderInfoDto;
import com.sunyard.woopay.service.order.dto.req.OrderPaymentCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PaymentOrderInfoDto;
import com.sunyard.woopay.service.order.dto.resp.OrderPaymentCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @description:订单还款
 * @author: ali.lv
 * @create: 2021/12/5 10:36 上午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RepayManage {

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
			//还款订单编号
			orderLogPay.setOrderId(id);
			//超时时间
			String overTime = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
			//订单超时时间
			orderLogPay.setPayOrderOvertime(overTime);
			//请求时间
			orderLogPay.setRequestTime(LocalDateTime.now());
			PaymentOrderInfoDto paymentOrderInfoDto = reqDto.getOrderInfo();
			BeanUtils.copyProperties(paymentOrderInfoDto, orderLogPay);
			//支付类型 -还款
			orderLogPay.setBizType("02");
			//1 已下单、2 支付中、3 已支付、 4 已取消
			orderLogPay.setOrderStatus("1");
			orderLogPay.setOrderStatusDesc("待支付");
			//支付场景 04-手动还款
			orderLogPay.setBizScenes("04");
			orderLogPay.setCurrency("CNY");
			orderLogPay.setDevcInfo(reqDto.getDevcInfo());
			//订单总金额
			orderLogPay.setOrderSumAmt(paymentOrderInfoDto.getSumAmt());
			orderLogPay.setOrderPayAmt(paymentOrderInfoDto.getSumAmt());
			orderLogPay.setPayAmt(paymentOrderInfoDto.getSumAmt());
			orderLogPayService.saveRepayInfo(orderLogPay);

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
				//父订单编号
				subOrderLogPay.setPrntOrderId(id);
				subOrderLogPay.setOutOrderId(orderInfoDtoList.get(i).getSubOutOrdId());
				//订单超时时间
				subOrderLogPay.setPayOrderOvertime(orderLogPay.getPayOrderOvertime());
				//请求时间
				subOrderLogPay.setRequestTime(LocalDateTime.now());
				subOrderLogPay.setFunderId(orderInfoDtoList.get(i).getFunderId());
				//支付类型 -还款
				subOrderLogPay.setBizType("02");
				//1 待支付、2 支付中、3 已支付、 4 已取消
				subOrderLogPay.setOrderStatus("1");
				subOrderLogPay.setOrderStatusDesc("待支付");
				//支付场景 04-手动还款
				subOrderLogPay.setBizScenes("04");
				subOrderLogPay.setDevcInfo(reqDto.getDevcInfo());
				PaymentOrderInfoDto subPaymentOrderInfoDto = reqDto.getOrderInfo();
				BeanUtils.copyProperties(subPaymentOrderInfoDto, subOrderLogPay);
				//子订单金额
				subOrderLogPay.setPayAmt(null);
				subOrderLogPay.setOrderSumAmt(null);
				subOrderLogPay.setOrderPayAmt(null);
				//支付源订单号
				subOrderLogPay.setRepayOriOrderId(orderInfoDtoList.get(i).getOriOrderId());
				//借据号
				subOrderLogPay.setIouId(orderInfoDtoList.get(i).getIouId());
				//还款订单编号
				subOrderLogPay.setRepayPlanId(orderInfoDtoList.get(i).getRepayPlanId());
				orderLogPayService.saveRepayInfo(subOrderLogPay);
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
