package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RefundStatusEnum;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.channel.dto.request.PayQueryDto;
import com.sunyard.woopay.service.channel.dto.request.RefundQueryDto;
import com.sunyard.woopay.service.channel.dto.response.PayQueryResDto;
import com.sunyard.woopay.service.channel.dto.response.RefundQueryResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.dto.req.GalleryLogQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryListRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryRespDto;
import com.sunyard.woopay.service.order.manager.PayNotifyManager;
import com.sunyard.woopay.service.order.manager.PayOrderManager;
import com.sunyard.woopay.service.order.manager.RefundNotifyManager;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description:主动查询状态订单信息
 * @Auther: li.xiang
 * @create: 2021/12/2
 */
@Slf4j
@Service
@AllArgsConstructor
public class QuerySchedule {

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private PayNotifyManager payNotifyManager;

	@Autowired
	private PayOrderManager payOrderManager;

	@Autowired
	private RefundNotifyManager refundNotifyManager;

	private final OrderLogPayService orderLogPayService;

	private final OrderLogRefundService orderLogRefundService;
	/**
	 * 主动查询订单的支付结果
	 * @return
	 */
	@XxlJob("payResultQueryHander")
	public void payResultQuery() {
		log.info("主动查询订单的支付结果服务开始：");
		//查询支付流水表中 条件：订单状态为支付中，查询日期为3天内的订单
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAYING.getCode(),"","" ,"");
		if(orderList.isEmpty()){
			log.info("未查询到支付中的订单列表！");
			return;
		}
		for(OrderLogPay orderLogPay :orderList){
			try{
				String galleryId = "";
				if(null != orderLogPay.getPrntOrderId() && !orderLogPay.getOrderId().equals(orderLogPay.getPrntOrderId())){
					continue;
				}else{
					galleryId = galleryOrderId(orderLogPay.getOrderId(),orderLogPay.getBizType());
					if(StringUtils.isEmpty(galleryId)){
						log.info("未查询到支付中的原通道流水号");
						continue;
					}
				}
				PayQueryDto payQueryDto = new PayQueryDto();
				payQueryDto.setTxSN(galleryId);
				payQueryDto.setSourceTxTime("");
				log.info("调【通道前置】发起订单查询入参:{}",payQueryDto);
				R result1 = cannelFeign.payQuery(payQueryDto,SecurityConstants.FROM_IN);
				log.info("调【通道前置】发起订单查询出参:{}",result1);
				if(result1.isFail()){
					log.info("调【通道前置】发起订单查询失败原因：{}",result1.getMsg());
					continue;
				}
				PayQueryResDto respDto = ConvertUtils.convertData(result1.getData(),PayQueryResDto.class);
//				PayQueryResDto respDto = new PayQueryResDto();
//				respDto.setTxSN("534693487572942848");
//				respDto.setAmount("2.00");
//				respDto.setResponseCode("30");
//				respDto.setResponseMessage("支付成功");
//				respDto.setResponseTime("20220115130010332");
//				respDto.setStatus("30");

				PayResultnNotifyReqDto respDto1 = new PayResultnNotifyReqDto();
				respDto1.setGalleryPayNo(respDto.getTxSN());
				respDto1.setOrderId(orderLogPay.getOrderId());
				respDto1.setPayAmt(new BigDecimal(respDto.getAmount()));
				respDto1.setRespCode(respDto.getResponseCode());
				respDto1.setRespMsg(respDto.getResponseMessage());
				respDto1.setResponseTime(respDto.getResponseTime());
				/**
				 * 支付状态: 10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭
				 */
				if(respDto.getStatus().equals("30")){
					respDto1.setOrderStatus("3");
				}else if(respDto.getStatus().equals("40")){
					respDto1.setOrderStatus("4");
				}else if(respDto.getStatus().equals("50")){
					respDto1.setOrderStatus("5");
				}
				log.info("调支付结果通知服务入参：{}",respDto1);
				if(StringUtils.isNotEmpty(respDto1.getOrderStatus())){
					payNotifyManager.payResultnNotify(respDto1);
				}
			}catch (Exception e){
				log.info("当前支付订单号【{}】查询或处理支付结果失败",orderLogPay.getOrderId(),e);
			}
		}
		log.info("主动查询订单的支付结果服务结束：");
	}

	/**
	 * 查询退款结果
	 * @return
	 */
	@XxlJob("refundResultQueryHander")
	public void refundResultQuery() {
		log.info("主动查询订单的退款结果服务开始：");
		//查询退款流水表中为退款中的流水
		List<OrderLogRefund> orderLogRefundList = orderLogRefundService.queryByOrderStatus(RefundStatusEnum.REFUNDING.getCode(), "","","");
		if(orderLogRefundList.isEmpty()){
			log.info("未查询到退款中的退款订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund :orderLogRefundList){
			try{
				if(orderLogRefund.getRefundId().equals(orderLogRefund.getPrntRefundId())){
					log.info("退款父订单无需主动查询退款结果！");
					continue;
				}
				String galleryId = galleryOrderId(orderLogRefund.getRefundId(),"");
				if(StringUtils.isEmpty(galleryId)){
					log.info("未查询到退款中的原通道流水号");
					continue;
				}
				RefundQueryDto refundQueryDto = new RefundQueryDto();
				refundQueryDto.setTxSN(galleryId);
				log.info("调【通道前置】发起退款查询入参:{}",refundQueryDto);
				R result1 = cannelFeign.refundQuery(refundQueryDto,SecurityConstants.FROM_IN);
				log.info("调【通道前置】发起退款查询出参:{}",result1);
				if(result1.isFail()){
					log.info("调通道前置发起退款查询失败，失败原因：{}",result1.getMsg());
					continue;
				}
				RefundQueryResDto respDto = ConvertUtils.convertData(result1.getData(),RefundQueryResDto.class);
	/*			RefundQueryResDto respDto = new RefundQueryResDto();
				respDto.setTxSN("534693487572942848");
				respDto.setAmount("2.00");
				respDto.setResponseCode("30");
				respDto.setResponseMessage("支付成功");
				respDto.setResponseTime("20220115130010332");
				respDto.setStatus("20");*/
				/**
				 * 退款状态，10=受理成功，20=退款成功，30=退款失败，40=退票
				 */
				RefundResultNotifyReqDto respDto1 = new RefundResultNotifyReqDto();
				if(respDto.getStatus().equals("20")){
					respDto1.setOrderStatus("3");
				}else if(respDto.getStatus().equals("30") || respDto.getStatus().equals("40")){
					respDto1.setOrderStatus("4");
				}else{
					continue;
				}
				respDto1.setApplyAmt(respDto.getAmount());
				respDto1.setRefundGalleryId(galleryId);
				respDto1.setResponseTime(respDto.getResponseTime());
				respDto1.setResponseCode(respDto.getResponseCode());
				respDto1.setResponseMessage(respDto.getResponseMessage());
				if(StringUtils.isNotEmpty(respDto1.getOrderStatus())){
					log.info("调退款结果通知服务入参：{}",respDto1);
					refundNotifyManager.refundResultNotify(respDto1);
				}else{
					log.info("退款通道流水号：{}非最终状态，流程结束，等待下次轮询！",galleryId);
				}
			}catch (Exception e){
				log.info("当前退款订单号【{}】查询或处理退款结果失败",orderLogRefund.getRefundId(),e);
			}
		}
		log.info("主动查询订单的退款结果服务结束：");
	}

	/**
	 * 查询通道流水
	 * @param orderId
	 * @return
	 */
	public String galleryOrderId(String orderId,String type){
		String galleryId = "";
		//查询通道流水信息-查询原通道流水号
		GalleryLogQueryReqDto reqDto = new GalleryLogQueryReqDto();
		reqDto.setOrderId(orderId);
		if(BizTypeEnum.ALL.getCode().equals(type) || BizTypeEnum.STAGE.getCode().equals(type)){
			reqDto.setOrderType("00");//支付订单
		}else if(BizTypeEnum.REPAY.getCode().equals(type)){
			reqDto.setOrderType("06");//还款订单
		}else {
			reqDto.setOrderType("01");//退款
		}
		R result= payOrderManager.galleryLogQuery(reqDto);
		if(result.isFail()){
			throw new OrderPayDealException("","查询原通道流水号失败!");
		}
		log.info("查询通道流水信息返回结果：{}",result);
		GalleryQueryListRespDto galleryrespDto = ConvertUtils.convertData(result.getData(),GalleryQueryListRespDto.class);
		List<GalleryQueryRespDto> list = galleryrespDto.getGalleryQueryList();
		for(GalleryQueryRespDto respDto:list){
			if(respDto.getTrxStatus().equals(GalleryOrderStatusEnum.PAYTING.getCode())){
				galleryId = respDto.getGalleryOrderId();
			}
		}
		return galleryId;
	}
}
