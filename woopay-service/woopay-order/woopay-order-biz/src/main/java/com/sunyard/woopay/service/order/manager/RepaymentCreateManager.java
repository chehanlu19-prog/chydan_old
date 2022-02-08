package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RepayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RepaymentPlanUpdateFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * @description:订单还款
 * @author: ali.lv
 * @create: 2021/12/5 10:36 上午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RepaymentCreateManager {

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
			orderLogPay.setPrntOrderId(id);
			//超时时间
			//String overTime = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
			String overTimeNum = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
			String overTime = LocalDateTime.now().plus(Long.parseLong(overTimeNum), ChronoUnit.MINUTES).format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss"));
			orderLogPay.setReserve3(overTimeNum);//订单超时时间-具体日期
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
			//增加贷中心更新借据及还款计划结果标志位初始状态
			orderLogPay.setReserve1(RepaymentPlanUpdateFlagEnum.INIT.getCode());
			orderLogPayService.saveRepayInfo(orderLogPay);

			List<PaymentOrderInfoDto.SubOrderList> orderInfoDtoList = reqDto.getOrderInfo().getSubOrderList();
			for(int i=0; i<orderInfoDtoList.size(); i++){
				OrderLogPay subOrderLogPay = new OrderLogPay();
				//根据源支付订单号，查询支付订单流水号
				OrderLogPay getOrderLogPay =orderLogPayService.queryByOrderId(orderInfoDtoList.get(i).getOriOrderId(),"");
				if(orderLogPay==null){
					return  R.failed("未查询到订单信息！");
				}
//				BeanUtils.copyProperties(getOrderLogPay, subOrderLogPay);
				BeanUtils.copyProperties(reqDto, subOrderLogPay);
				// 生成主键
				String subId = sequence.nextNo();
				subOrderLogPay.setOrderId(subId);
				subOrderLogPay.setOutOrderId("");
				//父订单编号
				subOrderLogPay.setPrntOrderId(id);
				//订单超时时间
				subOrderLogPay.setPayOrderOvertime(orderLogPay.getPayOrderOvertime());
				//请求时间
				subOrderLogPay.setRequestTime(LocalDateTime.now());
				subOrderLogPay.setFunderId(orderInfoDtoList.get(i).getFunderId());
				subOrderLogPay.setMerchantId(getOrderLogPay.getMerchantId());
				subOrderLogPay.setMerchantName(getOrderLogPay.getMerchantName());
				subOrderLogPay.setStoreId(getOrderLogPay.getStoreId());
				subOrderLogPay.setStoreName(getOrderLogPay.getStoreName());
				subOrderLogPay.setFunderId(getOrderLogPay.getFunderId());
				subOrderLogPay.setFunderName(getOrderLogPay.getFunderName());
				subOrderLogPay.setPlatFeeAmt(BigDecimal.valueOf(0.00));
				subOrderLogPay.setGalleryFeeAmt(BigDecimal.valueOf(0.00));
				subOrderLogPay.setReconStatus("0");
				subOrderLogPay.setPayOrderOvertime(overTime);
				subOrderLogPay.setGoodInfoList(getOrderLogPay.getGoodInfoList());
				subOrderLogPay.setMerchantRemark(getOrderLogPay.getMerchantRemark());
				subOrderLogPay.setSplitStatus(SplitStatusEnum.WAIT_SPLIT.getCode());
				subOrderLogPay.setChargeOffStatus(ChargeOffStatusEnum.WAIT_ACCT.getCode());
				//支付类型 -还款
				subOrderLogPay.setBizType("02");
				//1 待支付、2 支付中、3 已支付、 4 已取消
				subOrderLogPay.setOrderStatus("1");
				subOrderLogPay.setOrderStatusDesc("待支付");
				subOrderLogPay.setCurrency("CNY");
				subOrderLogPay.setRespCode(null);
				subOrderLogPay.setRespMsg(null);
				subOrderLogPay.setQuotaUpdateStatus(null);
				//支付场景 04-手动还款
				subOrderLogPay.setBizScenes("04");
				subOrderLogPay.setDevcInfo(reqDto.getDevcInfo());
				PaymentOrderInfoDto subPaymentOrderInfoDto = reqDto.getOrderInfo();
				BeanUtils.copyProperties(subPaymentOrderInfoDto, subOrderLogPay);
				//子订单金额
				subOrderLogPay.setOrderSumAmt(orderInfoDtoList.get(i).getAmt());
				subOrderLogPay.setPayAmt(orderInfoDtoList.get(i).getAmt());
				subOrderLogPay.setOrderPayAmt(orderInfoDtoList.get(i).getAmt());
				//支付源订单号
				subOrderLogPay.setRepayOriOrderId(orderInfoDtoList.get(i).getOriOrderId());
				//借据号
				subOrderLogPay.setIouId(orderInfoDtoList.get(i).getIouId());
				//还款订单编号
				subOrderLogPay.setRepayPlanId(orderInfoDtoList.get(i).getRepayPlanId());
				subOrderLogPay.setRepayStatus(RepayStatusEnum.WAIT_REPAY.getCode());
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
