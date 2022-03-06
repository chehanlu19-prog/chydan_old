package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizScenesEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.data.entity.CoreStoreInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.message.dto.MessageNotifyResponseDto;
import com.sunyard.woopay.service.message.exception.MessageNotifyException;
import com.sunyard.woopay.service.order.dto.req.notice.CustomerNoticeDto;
import com.sunyard.woopay.service.order.dto.req.NotifyMchPayReqDto;
import com.sunyard.woopay.service.order.dto.req.notice.OrderNoticeDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.sendMerchant.FunderRequest;
import com.sunyard.woopay.service.order.sendMerchant.config.FunderConfig;
import com.sunyard.woopay.service.order.sendMerchant.util.DateUtil;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付结果发送通知 线上/线下静态码
 */
@Slf4j
@AllArgsConstructor
@Service
public class PayOrderMessage {
	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired
	private CoreFeign coreFeign;
	private final FunderConfig funderConfig;

	@Autowired
	private OrderLogPayService orderLogPayService;

	public R sendToMessageNotify(OrderLogPay orderLogPay){
		OrderLogPay payOrder = orderLogPayService.queryByOrderId(orderLogPay.getOrderId(),null);
		log.info("<<=====================================支付结果通知发送至消息服务");
		R result=new R<>();
		//判断 线上订单/线下静态码订单
		log.info("订单信息：{}",orderLogPay);
		if(payOrder.getBizScenes().equals(BizScenesEnum.INITIATIVE_SCAN_STATIC.getCode())){//客户主扫静态码--发送短信
			log.info("静态码订单---发送短信至门店,门店信息:门店编号【{}】，门店名称【{}】",payOrder.getStoreId(),payOrder.getStoreName());

			result=phoneSendMsg(payOrder);


		}
		else if(BizScenesEnum.ONLINE.getCode().equals(payOrder.getBizScenes())){//线上支付
			//TODO 暂不需要
			log.info("线上订单---http通知商户");
			NotifyMchPayReqDto notifyMchPayReqDto=new NotifyMchPayReqDto();
			BeanUtils.copyProperties(payOrder,notifyMchPayReqDto);
			notifyMchPayReqDto=makeDto(notifyMchPayReqDto,payOrder);
			result=sendMsgNotifyUrl(notifyMchPayReqDto);

		}
		log.info("支付结果通知发送至消息服务结束=====================================>>");
		return result;
	}

	/**
	 * 短信发消息中心
	 */
	public R phoneSendMsg(OrderLogPay orderLogPay){
		try {

			CoreStoreInfo coreStoreInfo=new CoreStoreInfo();
			coreStoreInfo.setStoreId(orderLogPay.getStoreId());
			coreStoreInfo.setOrganId(orderLogPay.getMerchantId());
			log.info("调核心服务查询门店入参：{}",coreStoreInfo);
			R<CoreStoreInfo> r=coreFeign.queryStaticStore(coreStoreInfo,SecurityConstants.FROM_IN);
			log.info("调核心服务查询门店出参：{}", r);
			if (!r.isSuccess()){
				throw new OrderException("调核心服务查询门店返回错误:"+r.getMsg());
			}
			CoreStoreInfo store=r.getData();
			//判断分期/全额付
			MessageNotifyRequestDto sendMessageNotifyReqDto = new MessageNotifyRequestDto();
			// TODO 支付结果通知模版-分期/全额付 (预留)
			sendMessageNotifyReqDto.setEventId("EventId_00009");
			EventParam eventParam = new EventParam();
			//门店联系人手机号
			eventParam.setAddress(store.getContactPersonPhone());
			Map map = new HashMap();
			map.put("orderAmt",orderLogPay.getOrderSumAmt());
			map.put("orderId",orderLogPay.getOutOrderId());
			log.info("短信发送模版入参{}",JSONUtil.toJsonStr(sendMessageNotifyReqDto));

			eventParam.setTemplateParam(map);
			sendMessageNotifyReqDto.setEventParam(eventParam);
			log.info("调消息中心入参,{}",sendMessageNotifyReqDto);

			R result = messageNotifyFeign.sendNotify(sendMessageNotifyReqDto,SecurityConstants.FROM_IN);
			MessageNotifyResponseDto dto= ConvertUtils.convertData(result.getData(),MessageNotifyResponseDto.class);
			//TODO 后续补偿机制 发送失败的订单放入队列，由消息中心统一处理
			if (dto.getResult().equals("F")){
				log.info("短信发送至消息中心失败，订单信息{}",JSONUtil.toJsonStr(orderLogPay));
			}
			log.info("调消息中心出参,{}",result);
			return result;
		} catch (Exception e) {
			e.printStackTrace();
			log.error("短信发消息中心异常,发送失败的订单{}",JSONUtil.toJsonStr(orderLogPay));
			throw  new MessageNotifyException("notify_no_found","短信发消息中心异常");
		}
	}

	/**
	 * http发消息中心  暂不需要
	 */
	public R sendMsgNotifyUrl(NotifyMchPayReqDto notifyMchPayReqDto){
		try {
			if(StringUtils.isEmpty(notifyMchPayReqDto.getNotifyUrl())){
				log.info("商家通知地址为空，不发送消息通知！");
				return R.ok();
			}

			//组装通知参数
			//线上通知地址
			NotifyMchPayReqDto reqDto=new NotifyMchPayReqDto();
			BeanUtils.copyProperties(notifyMchPayReqDto,reqDto);
			FunderRequest request = new FunderRequest();
			request.setVersion(funderConfig.getApiVersion());
			request.setSignType(funderConfig.getSignType());
			request.setReqDate(DateUtil.getDate());
			request.setReqTime(DateUtil.getTime());
			request.setSourceType(funderConfig.getSourceType());
			request.setSourceId(funderConfig.getSourceId());
			request.setTransCode(reqDto.getTxnCode());
			request.setBizContent(JSONUtil.toJsonStr(reqDto));

			MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
			messageNotifyRequestDto.setEventId("EventId_00003");
			EventParam eventParam = new EventParam();
			eventParam.setAddress(notifyMchPayReqDto.getNotifyUrl());
			messageNotifyRequestDto.setEventParam(eventParam);
			messageNotifyRequestDto.setEventContent(JSONUtil.toJsonStr(request));
			log.info("调消息中心入参,{}",messageNotifyRequestDto);


			R result = messageNotifyFeign.sendNotify(messageNotifyRequestDto,SecurityConstants.FROM_IN);
			MessageNotifyResponseDto dto= ConvertUtils.convertData(result.getData(),MessageNotifyResponseDto.class);
			//TODO 后续补偿机制 发送失败的订单放入队列，由消息中心统一处理
			if (dto.getResult().equals("F")){
				log.info("【支付结果通知商户】发送至消息中心失败，订单信息{}",JSONUtil.toJsonStr(notifyMchPayReqDto));
			}
			log.info("调消息中心出参,{}",dto);
			return result;
		} catch (Exception e) {
			e.printStackTrace();
			log.error("消息中心异常");
			throw  new MessageNotifyException("notify_no_found","消息中心异常");
		}
	}

	public NotifyMchPayReqDto makeDto(NotifyMchPayReqDto notifyMchPayReqDto,OrderLogPay orderLogPay){
		//组装客户信息
		CustomerNoticeDto customerNoticeDto=new CustomerNoticeDto();
		customerNoticeDto.setCustomerId(orderLogPay.getCustomerId());
		customerNoticeDto.setCustomerName(orderLogPay.getCustomerName());
		notifyMchPayReqDto.setCustomerInfo(customerNoticeDto);
		//组装订单信息
		OrderNoticeDto orderNoticeDto=new OrderNoticeDto();
		orderNoticeDto.setDisableStg(orderLogPay.getDisableStg());
		orderNoticeDto.setMerchantId(orderLogPay.getMerchantId());
		orderNoticeDto.setMerchantName(orderLogPay.getMerchantName());
		orderNoticeDto.setSubject(orderLogPay.getSubject());
		orderNoticeDto.setSumAmt(orderLogPay.getOrderSumAmt());
		orderNoticeDto.setOrderPayAmt(orderLogPay.getOrderPayAmt());
		orderNoticeDto.setInAcctno(orderLogPay.getInAcctNo());
		notifyMchPayReqDto.setOrderInfo(orderNoticeDto);
		DateTimeFormatter dateTimeFormatter=DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
		notifyMchPayReqDto.setCreatedTime(dateTimeFormatter.format(orderLogPay.getCreatedTime()));

		notifyMchPayReqDto.setBillDate(orderLogPay.getReconDate());
		return notifyMchPayReqDto;
	}


}
