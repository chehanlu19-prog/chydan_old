package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.MakeLoanReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.channel.dto.request.PayQueryDto;
import com.sunyard.woopay.service.channel.dto.request.RefundQueryDto;
import com.sunyard.woopay.service.channel.dto.response.PayQueryResDto;
import com.sunyard.woopay.service.channel.dto.response.RefundQueryResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundQueryRespDto;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:主动查询状态订单信息
 * @Auther: li.xiang
 * @create: 2021/12/2
 */
@Slf4j
@Service
@AllArgsConstructor
public class QueryManager {

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private PayNotifyManager payNotifyManager;

	@Autowired
	private IntoFeign intoFeign;

	private final OrderLogPayService orderLogPayService;

	private final OrderLogRefundService orderLogRefundService;
	/**
	 * 主动查询订单的支付结果
	 * @return
	 */
	public void payResultQuery() {
		//查询订单表中状态为支付中的流水 条件：订单状态为支付中，查询笔数<=5，查询日期为当天的订单
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus("2","","" ,LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		for(OrderLogPay orderLogPay :orderList){
			PayQueryDto payQueryDto = new PayQueryDto();
			payQueryDto.setTxSN(orderLogPay.getOrderId());
			payQueryDto.setSourceTxTime("");
		/*	log.info("调通道前置发起订单查询入参payQueryDto:{}",payQueryDto);
			R result = cannelFeign.payQuery(payQueryDto);
			if(result.isFail()){
				log.info("调通道前置发起订单查询失败，失败原因：{}",result.getMsg());
			}
			PayQueryResDto respDto = ConvertUtils.convertData(result.getData(),PayQueryResDto.class);
			log.info("调通道前置发起订单查询出参PayQueryResDto:{}",respDto);*/

			//todo 模拟返回参数
			PayQueryResDto respDto = new PayQueryResDto();
			respDto.setTxSN(orderLogPay.getOrderId());
			respDto.setAmount(orderLogPay.getOrderPayAmt().toString());
			respDto.setStatus("30");
			respDto.setPayAmount(orderLogPay.getOrderPayAmt().toString());

			PayResultnNotifyReqDto respDto1 = new PayResultnNotifyReqDto();
			respDto1.setGalleryPayNo(respDto.getTxSN());
			respDto1.setOrderId(respDto.getTxSN());
			respDto1.setPayAmt(new BigDecimal(respDto.getPayAmount()).divide(new BigDecimal(100)));
			respDto1.setRespCode(respDto.getResponseCode());
			respDto1.setRespMsg(respDto.getResponseMessage());
			/**
			 * 支付状态: 10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭
			 */
			if(respDto.getStatus().equals("30")){
				respDto1.setOrderStatus("3");
			}else if(respDto.getStatus().equals("40")){
				respDto1.setOrderStatus("4");
			}
			log.info("调支付结果通知服务入参respDto1：{}",respDto1);
			if(StringUtils.isNotEmpty(respDto1.getOrderStatus())){
				payNotifyManager.payResultnNotify(respDto1);
			}

		}
	}

	/**
	 * 发起放款
	 * @return
	 */
	public void makeLoan() {

		OrderLogPay ordPay = new OrderLogPay();
		//调信贷中心 发起放款
		MakeLoanReqDto makeLoanReqDto = new MakeLoanReqDto();
		makeLoanReqDto.setFunderId(ordPay.getFunderId());
		makeLoanReqDto.setLoanAmt(ordPay.getFunderPayAmt());
		makeLoanReqDto.setPayOrderID(ordPay.getOrderId());
		R loanResult =intoFeign.makeLoan(makeLoanReqDto);
		if(loanResult.isFail()){
			log.info("调信贷中心发起放款服务失败，失败原因：【{}】",loanResult.getMsg());
		}
	}


	/**
	 * 查询退款结果
	 * @return
	 */
	public void refundResultQuery() {
		//查询退款流水表中为退款中的流水
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_status","01");
		List<OrderLogRefund> list = orderLogRefundService.list(wrapper);
		for(OrderLogRefund orderLogRefund :list){
			RefundQueryDto refundQueryDto = new RefundQueryDto();
			refundQueryDto.setTxSN(orderLogRefund.getRefundId());
			R result = cannelFeign.refundQuery(refundQueryDto);
			if(result.isFail()){
				log.info("调通道前置发起退款查询失败，失败原因：{}",result.getMsg());
			}
			RefundQueryResDto respDto = (RefundQueryResDto)result.getData();
			//调退款结果到账通知
			/**
			 * 退款状态，10=受理成功，20=退款成功，30=退款失败，40=退票
			 */
			if(respDto.getStatus().equals("20")||respDto.getStatus().equals("30")){

			}

		}
	}

	/**
	 * 退款订单查询
	 * @return
	 */
	public R queryOrderRefund(OrderRefundQueryReqDto reqDto){
		try {
			//参数校验
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.eq("out_order_id",reqDto.getOutRfndOrdId());
			List<OrderLogRefund> list = orderLogRefundService.list(wrapper);
			if(list.isEmpty()){
				return R.failed("退款订单为创建");
			}
			OrderRefundQueryRespDto orderRefundQueryRespDto =new OrderRefundQueryRespDto();
			List<OrderRefundQueryRespDto.RefundDetail> refundDetailList = new ArrayList<>();
			for(OrderLogRefund logRefund:list){
				OrderRefundQueryRespDto.RefundDetail refundDetail = new OrderRefundQueryRespDto.RefundDetail();
				BeanUtils.copyProperties(logRefund, refundDetail);
				refundDetailList.add(refundDetail);
			}
			orderRefundQueryRespDto.setRefundDetails(refundDetailList);
			return R.ok(orderRefundQueryRespDto);
		} catch (Exception e) {
			log.error("查询退款订单信息，处理异常失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}



}
