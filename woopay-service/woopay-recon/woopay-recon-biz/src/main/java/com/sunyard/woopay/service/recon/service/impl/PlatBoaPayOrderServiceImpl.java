package com.sunyard.woopay.service.recon.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.BoaStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.order.dto.BoaPayOrdLogDto;
import com.sunyard.woopay.service.order.dto.RefundOrderDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaDataBusiness;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.feign.WoopayBoaOrderFeign;
import com.sunyard.woopay.service.recon.service.BoaDataBusinessService;
import com.sunyard.woopay.service.recon.service.PlatBoaPayOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class PlatBoaPayOrderServiceImpl implements PlatBoaPayOrderService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private WoopayBoaOrderFeign woopayBoaOrderFeign;

	@Autowired
	private BoaDataBusinessService boaDataBusinessService;

	/**
	 * 处理平台对账订单数据
	 * @param boaEvent
	 * @param boaBillTask
	 */
	@Override
	public void handlerPlatOrder(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		this.handlerPlatPayOrder(boaEvent, boaBillTask);
		this.handlerPlatRefundOrder(boaEvent, boaBillTask);
	}

	@Override
	public void handlerPlatPayOrder(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		log.info("获取平台需要对账的支付订单数据");
		R resp = woopayBoaOrderFeign.getBoaPayOrderCount(boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), boaEvent.getEventType());
		log.info("查询平台支付订单待对账总笔数，响应：[{}]", JSONObject.toJSON(resp));
		if(resp.getCode() == 1 || null == resp.getData()){
			log.error("查询平台支付对账订单数据失败");
			throw new BoaException(BizException.PLAT_BILLDATA_ACHIEVE_FAIL);
		}
		// 获取返回订单总数
		int count = Integer.valueOf(resp.getData().toString());
		// 平台支付订单数据存放集合
		List<BoaDataBusiness> boaDataBusinessList = new ArrayList<>();
		for(int i=0; i<count; i+=500){
			// 分页查询获取订单数据，进行入库处理
			R respPayOrder = woopayBoaOrderFeign.pageBoaPayOrder(500, i, boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), boaEvent.getEventType());
			if(respPayOrder.getCode() == 1 && respPayOrder.getData() == null){
				log.error("查询平台支付对账订单数据失败：{}", JSONObject.toJSON(respPayOrder));
				throw new BoaException(null);
			}
			// 返回结果成功，并且有返回数据
			JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respPayOrder.getData()));
			jsonArray.stream().forEach(obj -> {
				// 解析数据
				String jsonObject = JSON.toJSONString(obj);
				BoaPayOrdLogDto payOrderDto= JSONObject.parseObject(jsonObject, BoaPayOrdLogDto.class);
				// 转换对账数据
				BoaDataBusiness business = new BoaDataBusiness();
				business.setId(sequence.nextNo());
				business.setEventId(boaBillTask.getEventId());
				business.setProcessId(boaBillTask.getId());
				business.setBoaDate(boaBillTask.getBoaDate());
				business.setBoaStatus(BoaStatusEnum.INIT.getCode());
				business.setOrderId(payOrderDto.getChnReqPayOrdId());
				business.setOrderType("01");
				business.setOrderAmount(payOrderDto.getOrdAmt());
				business.setOrderStatus(payOrderDto.getTxnStatus());
				business.setOrderData(JSONObject.toJSONString(obj));
				business.setCreatedTime(LocalDateTime.now());
				boaDataBusinessList.add(business);
			});
			if(boaDataBusinessList.size() > 0){
				// 批量新增数据
				boaDataBusinessService.saveBatch(boaDataBusinessList);
				boaDataBusinessList.clear();
			}
		}
	}

	@Override
	public void handlerPlatRefundOrder(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		log.info("获取平台需要对账的退款订单数据");
		// 查询当前待对账的记录总数
		R resp = woopayBoaOrderFeign.getBoaRefundOrderCount(boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), boaEvent.getEventType());
		log.info("查询平台退款订单待对账总笔数，响应：[{}]", JSONObject.toJSON(resp));
		if(resp.getCode() == 1 || null == resp.getData()){
			log.error("查询平台退款对账订单数据失败");
			throw new BoaException(null);
		}
		// 获取返回订单总数
		int count = Integer.valueOf(resp.getData().toString());
		// 平台退款订单数据存放集合
		List<BoaDataBusiness> boaDataBusinessList = new ArrayList<>();
		for(int i=0; i<count; i+=500){
			// 分页查询获取订单数据，进行入库处理
			R respRefundOrder = woopayBoaOrderFeign.pageBoaRefundOrder(500, i, boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), boaEvent.getEventType());
			if(respRefundOrder.getCode() == 1 && respRefundOrder.getData() == null){
				log.error("查询平台退款对账订单数据失败：{}", JSONObject.toJSON(respRefundOrder));
				throw new BoaException(null);
			}
			// 返回结果成功，并且有返回数据
			JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respRefundOrder.getData()));
			jsonArray.stream().forEach(obj -> {
				// 解析数据
				String jsonObject = JSON.toJSONString(obj);
				RefundOrderDto refundOrderDto= JSONObject.parseObject(jsonObject, RefundOrderDto.class);
				// 转换对账数据
				BoaDataBusiness business = new BoaDataBusiness();
				business.setId(sequence.nextNo());
				business.setEventId(boaBillTask.getEventId());
				business.setProcessId(boaBillTask.getId());
				business.setBoaDate(boaBillTask.getBoaDate());
				business.setBoaStatus(BoaStatusEnum.INIT.getCode());
				business.setOrderId(refundOrderDto.getRefOrdId());
				business.setOrderType("02");
				business.setOrderAmount(refundOrderDto.getRefAmt());
				business.setOrderStatus(refundOrderDto.getTxnStatus());
				business.setOrderData(JSONObject.toJSONString(obj));
				business.setCreatedTime(LocalDateTime.now());
				boaDataBusinessList.add(business);
			});
			if(boaDataBusinessList.size() > 0){
				// 批量新增数据
				boaDataBusinessService.saveBatch(boaDataBusinessList);
				boaDataBusinessList.clear();
			}
		}
	}

	/*@Override
	public void handlerPlatPayOrder(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		log.info("获取平台需要对账的支付订单数据");
		R resp = woopayBoaOrderFeign.getBoaPayOrderCount(boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), boaEvent.getEventType());
		log.info("查询平台支付订单待对账总笔数，响应：[{}]", JSONObject.toJSON(resp));
		if(resp.getCode() == 1 || null == resp.getData()){
			log.error("查询平台支付对账订单数据失败");
			throw new BoaException(BizException.PLAT_BILLDATA_ACHIEVE_FAIL);
		}
		// 获取返回订单总数
		int count = Integer.valueOf(resp.getData().toString());
		if(count == 0){
			return;
		}
		// 平台支付订单数据存放集合
		List<BoaDataBusiness> boaDataBusinessList = new ArrayList<>();
		for(int i=0; i<count; i+=500){
			// 分页查询获取订单数据，进行入库处理
			R respPayOrder = woopayBoaOrderFeign.pageBoaPayOrder(500, i, boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), boaEvent.getEventType());
			if(respPayOrder.getCode() == 1 && respPayOrder.getData() == null){
				log.error("查询平台支付对账订单数据失败：{}", JSONObject.toJSON(respPayOrder));
				throw new BoaException(null);
			}
			// 返回结果成功，并且有返回数据
			JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respPayOrder.getData()));
			jsonArray.stream().forEach(obj -> {
				// 解析数据
				String jsonObject = JSON.toJSONString(obj);
				PayOrderDto payOrderDto= JSONObject.parseObject(jsonObject, PayOrderDto.class);
				// 转换对账数据
				BoaDataBusiness business = new BoaDataBusiness();
				business.setId(sequence.nextNo());
				business.setEventId(boaBillTask.getEventId());
				business.setProcessId(boaBillTask.getId());
				business.setBoaDate(boaBillTask.getBoaDate());
				business.setBoaStatus(BoaStatusEnum.INIT.getCode());
				business.setOrderId(payOrderDto.getMchPayOrdId());
				business.setOrderType("01");
				business.setOrderAmount(payOrderDto.getOrdAmt());
				business.setOrderStatus(payOrderDto.getTxnStatus());
				business.setOrderData(JSONObject.toJSONString(obj));
				business.setCreatedTime(LocalDateTime.now());
				boaDataBusinessList.add(business);
			});
			if(boaDataBusinessList.size() > 0){
				// 批量新增数据
				boaDataBusinessService.saveBatch(boaDataBusinessList);
				boaDataBusinessList.clear();
			}
		}
	}*/
}
