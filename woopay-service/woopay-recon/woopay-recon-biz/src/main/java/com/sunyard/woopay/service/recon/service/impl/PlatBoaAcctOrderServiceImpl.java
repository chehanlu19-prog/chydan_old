package com.sunyard.woopay.service.recon.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.BoaStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.BoaAcctConsumeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRechargeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRefundConsumeDto;
import com.sunyard.woopay.service.account.dto.BoaAcctRefundRechargeDto;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaDataBusiness;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.feign.WoopayBoaAcctOrderFeign;
import com.sunyard.woopay.service.recon.service.BoaDataBusinessService;
import com.sunyard.woopay.service.recon.service.PlatBoaAcctOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class PlatBoaAcctOrderServiceImpl implements PlatBoaAcctOrderService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private WoopayBoaAcctOrderFeign woopayBoaAcctOrderFeign;

	@Autowired
	private BoaDataBusinessService boaDataBusinessService;

	/**
	 * 处理平台记账订单数据（主流程）
	 * @param boaEvent
	 * @param boaBillTask
	 */
	@Override
	public void handlerPlatOrder(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		this.handlerBoaAcctConsume(boaEvent, boaBillTask);
		this.handlerBoaAcctRecharge(boaEvent, boaBillTask);
		this.handlerBoaAcctRefundConsume(boaEvent, boaBillTask);
		this.handlerBoaAcctRefundRecharge(boaEvent, boaBillTask);
	}

	@Override
	public void handlerBoaAcctConsume(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		log.info("获取平台需要对账的记账订单数据");
		R resp = woopayBoaAcctOrderFeign.countBoaAcctConsume(boaBillTask.getBoaDate(), boaBillTask.getBizSysId());
		log.info("查询平台记账订单待对账总笔数，响应：[{}]", JSONObject.toJSON(resp));
		if(resp.getCode() == 1 || null == resp.getData()){
			log.error("查询平台记账订单待对账总笔数失败");
			throw new BoaException(BizException.PLAT_BILLDATA_ACHIEVE_FAIL);
		}
		int count = Integer.valueOf(resp.getData().toString());
		if(count == 0){
			return;
		}
		List<BoaDataBusiness> boaDataBusinessList = new ArrayList<>();
		for(int i=0; i<count; i+=500){
			// 分页查询获取记账订单数据，进行入库处理
			R respPayOrder = woopayBoaAcctOrderFeign.pageQueryBoaAcctConsume(boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), 500, i);
			if(respPayOrder.getCode() == 1 && respPayOrder.getData() == null){
				log.error("查询平台记账订单数据失败：{}", JSONObject.toJSON(respPayOrder));
				throw new BoaException(null);
			}
			// 返回结果成功，并且有返回数据
			JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respPayOrder.getData()));
			jsonArray.stream().forEach(obj -> {
				String jsonObject = JSON.toJSONString(obj);
				BoaAcctConsumeDto payOrderDto = JSONObject.parseObject(jsonObject, BoaAcctConsumeDto.class);
				// 转换对账数据
				BoaDataBusiness business = new BoaDataBusiness();
				business.setId(sequence.nextNo());
				business.setEventId(boaBillTask.getEventId());
				business.setProcessId(boaBillTask.getId());
				business.setBoaDate(boaBillTask.getBoaDate());
				business.setBoaStatus(BoaStatusEnum.INIT.getCode());
				business.setOrderId(payOrderDto.getSrcTransId());
				business.setOrderType("01");
				business.setOrderAmount(payOrderDto.getAmount());
				business.setOrderStatus(payOrderDto.getStatus());
				business.setOrderData(JSONObject.toJSONString(obj));
				business.setCreatedTime(LocalDateTime.now());
				boaDataBusinessList.add(business);
			});
			if(boaDataBusinessList.size() > 0){
				boaDataBusinessService.saveBatch(boaDataBusinessList);
				boaDataBusinessList.clear();
			}
		}
	}

	@Override
	public void handlerBoaAcctRecharge(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		log.info("获取平台需要对账的记账订单数据");
		R resp = woopayBoaAcctOrderFeign.countBoaAcctRecharge(boaBillTask.getBoaDate(), boaBillTask.getBizSysId());
		log.info("查询平台记账订单待对账总笔数，响应：[{}]", JSONObject.toJSON(resp));
		if(resp.getCode() == 1 || null == resp.getData()){
			log.error("查询平台记账订单待对账总笔数失败");
			throw new BoaException(BizException.PLAT_BILLDATA_ACHIEVE_FAIL);
		}
		int count = Integer.valueOf(resp.getData().toString());
		if(count == 0){
			return;
		}
		List<BoaDataBusiness> boaDataBusinessList = new ArrayList<>();
		for(int i=0; i<count; i+=500){
			// 分页查询获取记账订单数据，进行入库处理
			R respPayOrder = woopayBoaAcctOrderFeign.pageQueryBoaAcctRecharge(boaBillTask.getBoaDate(), boaBillTask.getBizSysId(),500, i);
			if(respPayOrder.getCode() == 1 && respPayOrder.getData() == null){
				log.error("查询平台记账订单数据失败：{}", JSONObject.toJSON(respPayOrder));
				throw new BoaException(null);
			}
			// 返回结果成功，并且有返回数据
			JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respPayOrder.getData()));
			jsonArray.stream().forEach(obj -> {
				String jsonObject = JSON.toJSONString(obj);
				BoaAcctRechargeDto payOrderDto= JSONObject.parseObject(jsonObject, BoaAcctRechargeDto.class);
				// 转换对账数据
				BoaDataBusiness business = new BoaDataBusiness();
				business.setId(sequence.nextNo());
				business.setEventId(boaBillTask.getEventId());
				business.setProcessId(boaBillTask.getId());
				business.setBoaDate(boaBillTask.getBoaDate());
				business.setBoaStatus(BoaStatusEnum.INIT.getCode());
				business.setOrderId(payOrderDto.getSrcTransId());
				business.setOrderType("01");
				business.setOrderAmount(payOrderDto.getAmount());
				business.setOrderStatus(payOrderDto.getStatus());
				business.setOrderData(JSONObject.toJSONString(obj));
				business.setCreatedTime(LocalDateTime.now());
				boaDataBusinessList.add(business);
			});
			if(boaDataBusinessList.size() > 0){
				boaDataBusinessService.saveBatch(boaDataBusinessList);
				boaDataBusinessList.clear();
			}
		}
	}

	@Override
	public void handlerBoaAcctRefundConsume(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		log.info("获取平台需要对账的下账订单数据");
		R resp = woopayBoaAcctOrderFeign.countBoaAcctRefundConsume(boaBillTask.getBoaDate(), boaBillTask.getBizSysId());
		log.info("查询平台下账订单待对账总笔数，响应：[{}]", JSONObject.toJSON(resp));
		if(resp.getCode() == 1 || null == resp.getData()){
			log.error("查询平台下账订单待对账总笔数失败");
			throw new BoaException(null);
		}
		int count = Integer.valueOf(resp.getData().toString());
		if(count == 0){
			return;
		}
		// 平台退款下账订单数据存放集合
		List<BoaDataBusiness> boaDataBusinessList = new ArrayList<>();
		for(int i=0; i<count; i+=500){
			R respRefundOrder = woopayBoaAcctOrderFeign.pageQueryBoaAcctRefundConsume(boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), 500, i);
			if(respRefundOrder.getCode() == 1 && respRefundOrder.getData() == null){
				log.error("查询平台退款下账对账订单数据失败：{}", JSONObject.toJSON(respRefundOrder));
				throw new BoaException(null);
			}
			// 返回结果成功，并且有返回数据
			JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respRefundOrder.getData()));
			jsonArray.stream().forEach(obj -> {
				String jsonObject = JSON.toJSONString(obj);
				BoaAcctRefundConsumeDto refundOrderDto= JSONObject.parseObject(jsonObject, BoaAcctRefundConsumeDto.class);
				// 转换对账数据
				BoaDataBusiness business = new BoaDataBusiness();
				business.setId(sequence.nextNo());
				business.setEventId(boaBillTask.getEventId());
				business.setProcessId(boaBillTask.getId());
				business.setBoaDate(boaBillTask.getBoaDate());
				business.setBoaStatus(BoaStatusEnum.INIT.getCode());
				business.setOrderId(refundOrderDto.getRefundId());
				business.setOrderType("02");
				business.setOrderAmount(refundOrderDto.getAmount());
				business.setOrderStatus(refundOrderDto.getStatus());
				business.setOrderData(JSONObject.toJSONString(obj));
				business.setCreatedTime(LocalDateTime.now());
				boaDataBusinessList.add(business);
			});
			if(boaDataBusinessList.size() > 0){
				boaDataBusinessService.saveBatch(boaDataBusinessList);
				boaDataBusinessList.clear();
			}
		}
	}

	@Override
	public void handlerBoaAcctRefundRecharge(BoaEvent boaEvent, BoaBillTask boaBillTask) {
		log.info("获取平台需要对账的下账订单数据");
		R resp = woopayBoaAcctOrderFeign.countBoaAcctRefundRecharge(boaBillTask.getBoaDate(), boaBillTask.getBizSysId());
		log.info("查询平台下账订单待对账总笔数，响应：[{}]", JSONObject.toJSON(resp));
		if(resp.getCode() == 1 || null == resp.getData()){
			log.error("查询平台下账订单待对账总笔数失败");
			throw new BoaException(null);
		}
		int count = Integer.valueOf(resp.getData().toString());
		if(count == 0){
			return;
		}
		// 平台退款下账订单数据存放集合
		List<BoaDataBusiness> boaDataBusinessList = new ArrayList<>();
		for(int i=0; i<count; i+=500){
			R respRefundOrder = woopayBoaAcctOrderFeign.pageQueryBoaAcctRefundRecharge(boaBillTask.getBoaDate(), boaBillTask.getBizSysId(), 500, i);
			if(respRefundOrder.getCode() == 1 && respRefundOrder.getData() == null){
				log.error("查询平台退款下账对账订单数据失败：{}", JSONObject.toJSON(respRefundOrder));
				throw new BoaException(null);
			}
			// 返回结果成功，并且有返回数据
			JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(respRefundOrder.getData()));
			jsonArray.stream().forEach(obj -> {
				String jsonObject = JSON.toJSONString(obj);
				BoaAcctRefundRechargeDto refundOrderDto= JSONObject.parseObject(jsonObject, BoaAcctRefundRechargeDto.class);
				// 转换对账数据
				BoaDataBusiness business = new BoaDataBusiness();
				business.setId(sequence.nextNo());
				business.setEventId(boaBillTask.getEventId());
				business.setProcessId(boaBillTask.getId());
				business.setBoaDate(boaBillTask.getBoaDate());
				business.setBoaStatus(BoaStatusEnum.INIT.getCode());
				business.setOrderId(refundOrderDto.getRefundId());
				business.setOrderType("02");
				business.setOrderAmount(refundOrderDto.getAmount());
				business.setOrderStatus(refundOrderDto.getStatus());
				business.setOrderData(JSONObject.toJSONString(obj));
				business.setCreatedTime(LocalDateTime.now());
				boaDataBusinessList.add(business);
			});
			if(boaDataBusinessList.size() > 0){
				boaDataBusinessService.saveBatch(boaDataBusinessList);
				boaDataBusinessList.clear();
			}
		}
	}
}
