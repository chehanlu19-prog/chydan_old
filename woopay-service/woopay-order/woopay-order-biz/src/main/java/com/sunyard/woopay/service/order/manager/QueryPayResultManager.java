package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.channel.dto.request.PayQueryDto;
import com.sunyard.woopay.service.channel.dto.response.PayQueryResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.dto.req.GalleryLogQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryListRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.schedule.QuerySchedule;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description:根据订单号主动查询该笔订单信息
 * @Auther: ali.lv
 * @create: 2022/01/22
 */
@Slf4j
@Service
@AllArgsConstructor
public class QueryPayResultManager {

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private PayNotifyManager payNotifyManager;

	@Autowired
	private PayOrderManager payOrderManager;

	private final OrderLogPayService orderLogPayService;
	/**
	 * 根据订单号主动查询订单的支付结果
	 * @return
	 */
	public R queryPayResult(String orderId) {
		log.info("根据订单号主动查询订单的支付结果服务开始：");
		//返回结果
		PayOrderQueryInfoRespDto payOrderResultResp = new PayOrderQueryInfoRespDto();
		OrderLogPay orderLogPay = orderLogPayService.getById(orderId);
		if(null == orderLogPay){
			log.error("未查询到该笔订单信息！");
			return R.failed("未查询到该笔订单信息");
		}
		try{
			String galleryId = galleryOrderId(orderLogPay.getOrderId());
			if(StringUtils.isEmpty(galleryId)){
				log.info("未查询到的原通道流水号");
				return R.failed("未查询到的原通道流水号");
			}
			PayQueryDto payQueryDto = new PayQueryDto();
			payQueryDto.setTxSN(galleryId);
			payQueryDto.setSourceTxTime("");
			log.info("调【通道前置】发起订单查询入参:{}",payQueryDto);
			R result1 = cannelFeign.payQuery(payQueryDto,SecurityConstants.FROM_IN);
			log.info("调【通道前置】发起订单查询出参:{}",result1);
			if(result1.isFail()){
				log.info("调【通道前置】发起订单查询失败原因：{}",result1.getMsg());
				return R.failed("调【通道前置】发起订单查询失败原因：{}"+result1.getMsg());
			}
			PayQueryResDto respDto = ConvertUtils.convertData(result1.getData(),PayQueryResDto.class);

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
			if(respDto.getStatus().equals("20")){
				payOrderResultResp.setOrderStatus("2");
				return R.ok(payOrderResultResp);
			}else if(respDto.getStatus().equals("30")){
				respDto1.setOrderStatus("3");
			}else if(respDto.getStatus().equals("40")){
				respDto1.setOrderStatus("4");
			}else if(respDto.getStatus().equals("50")){
				respDto1.setOrderStatus("5");
			}
			log.info("调支付结果通知服务入参：{}",respDto1);
			if(StringUtils.isNotEmpty(respDto1.getOrderStatus())){
				payNotifyManager.payResultnNotify(respDto1);
				OrderLogPay payOrderResult = orderLogPayService.queryByOrderId(orderId,null);
				payOrderResultResp = payOrderManager.orderRespDto(payOrderResult);
			}
			return R.ok(payOrderResultResp);
		}catch (Exception e){
			log.info("当前支付订单号【{}】查询或处理支付结果失败",orderLogPay.getOrderId(),e);
			return R.failed("当前订单号支付结果查询失败");
		}
	}


	/**
	 * 查询通道流水
	 * @param orderId
	 * @return
	 */
	public String galleryOrderId(String orderId){
		String galleryId = "";
		//查询通道流水信息-查询原通道流水号
		GalleryLogQueryReqDto reqDto = new GalleryLogQueryReqDto();
		reqDto.setOrderId(orderId);
		R result= payOrderManager.galleryLogQuery(reqDto);
		if(result.isFail()){
			throw new OrderPayDealException("","查询原通道流水号失败!");
		}
		log.info("查询通道流水信息返回结果：{}",result);
		GalleryQueryListRespDto galleryrespDto = ConvertUtils.convertData(result.getData(),GalleryQueryListRespDto.class);
		List<GalleryQueryRespDto> list = galleryrespDto.getGalleryQueryList();
		for(GalleryQueryRespDto respDto:list){
			galleryId = respDto.getGalleryOrderId();
		}
		return galleryId;
	}
}
