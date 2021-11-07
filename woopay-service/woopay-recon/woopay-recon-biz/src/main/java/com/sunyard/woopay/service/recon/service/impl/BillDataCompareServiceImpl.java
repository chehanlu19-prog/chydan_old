package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.BillBelongEnum;
import com.sunyard.woopay.common.core.constant.enums.BillHandlerEnum;
import com.sunyard.woopay.common.core.constant.enums.BoaStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.BoaTaskEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.recon.dto.BillBaseDataDto;
import com.sunyard.woopay.service.recon.entity.*;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.manager.StatisticsManager;
import com.sunyard.woopay.service.recon.service.*;
import com.sunyard.woopay.service.recon.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 对账单比对(Redis)
 *
 * @author daoq.c
 * @date 2021-05-10 16:04:15
 */
@Slf4j
@Service
public class BillDataCompareServiceImpl implements BillDataCompareService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private RedisUtil redisUtil;

	@Autowired
	private BoaDataBillsService boaDataBillsService;

	@Autowired
	private BoaDataBusinessService boaDataBusinessService;

	@Autowired
	private BoaResultDetailService boaResultDetailService;

	@Autowired
	private BoaResultService boaResultService;

	@Autowired
	private StatisticsManager statisticsManager;

	@Autowired
	private BoaBillTaskService boaBillTaskService;

	@Override
	public void compareBill(BoaEvent boaEvent, BoaBillTask boaBillTask) {

		// redis 比对数据存放集合的名称
		String unionSet = null;
		String localSet = null;
		String outerSet = null;
		String localDiffSet = null;
		String outerDiffSet = null;
		try {
			log.info("查询要比对的数据，存放集合中：本地数据（localSet），外部系统数据（outerSet）");
			unionSet = "{boa}:unionSet~" + boaBillTask.getId();
			localSet = "{boa}:localSet~" + boaBillTask.getId();
			outerSet = "{boa}:outerSet~" + boaBillTask.getId();
			localDiffSet = "{boa}:localDiffSet~" + boaBillTask.getId();
			outerDiffSet = "{boa}:outerDiffSet~" + boaBillTask.getId();
			// 查询本地数据
			List<String> localList = boaDataBusinessService.findBoaData(boaBillTask.getEventId(), boaBillTask.getId());
			log.info("Business localList size：{}", localList.size());
			for(String boaDataBusiness : localList){
				// 将localSet存入redis中
				redisUtil.add(localSet, boaDataBusiness);
			}
			// 查询账单数据
			List<String> outerList = boaDataBillsService.findBoaData(boaBillTask.getEventId(), boaBillTask.getId());
			log.info("Bills outerList size：{}", localList.size());
			for(String boaDataBills : outerList){
				// 将outerSet分别存入redis中
				redisUtil.add(outerSet, boaDataBills);
			}
			log.info("触发redis比对对账单数据，得出对账数据的交集、差集");
			redisUtil.sinterstore(0, localSet, outerSet, unionSet);
			redisUtil.sdiffstore(0, localSet, unionSet, localDiffSet);
			redisUtil.sdiffstore(0, outerSet, unionSet, outerDiffSet);

			log.info("获取redis对账结果，处理已对账数据明细");
			handlerBoaUnionResult(boaBillTask, unionSet);
			log.info("获取redis对账结果，处理对账未匹配上数据明细");
			handlerBoaNotUnionResult(boaBillTask, localDiffSet, outerDiffSet);

			log.info("对本次对账任务 ID：{}，汇总对账结果统计", boaBillTask.getId());
			boaResultService.countBoaResult(boaBillTask);

			// 对账差错统计
			statisticsManager.statisticsBoaResult(boaBillTask.getEventId(),boaBillTask.getId(),boaBillTask.getBoaDate());

			log.info("更新对账任务状态，对账单完成比对【status：9】");
			boaBillTaskService.updateTask(boaBillTask.getId(), BoaTaskEnum.FINISH.getStatus());

		} catch (Exception e) {
			log.error("对账比对程序，业务处理失败：", e);
			throw new BoaException(BizException.BILLDATA_COMPARE_FAIL);

		} finally {
			// 对账完成，清空redis比对集合Set
			redisUtil.deleteSet(localSet);
			redisUtil.deleteSet(outerSet);
			redisUtil.deleteSet(unionSet);
			redisUtil.deleteSet(localDiffSet);
			redisUtil.deleteSet(outerDiffSet);
		}
	}

	/**
	 * 处理未匹配对账数据
	 * @param boaBillTask
	 * @param localDiffSet
	 * @param outerDiffSet
	 */
	private void handlerBoaNotUnionResult(BoaBillTask boaBillTask, String localDiffSet, String outerDiffSet) {
		int count = 0;
		// 对账结果明细数据集合
		List<BoaResultDetail> boaResultDetails = new ArrayList<>();
		// 本地数据差集
		List<BillBaseDataDto> boaLocalDiffList = convertBoaLocalDiffSet(localDiffSet);
		// 外部数据差集
		List<BillBaseDataDto> boaOuterDiffList = convertBoaOuterDiffSet(outerDiffSet);
		// 遍历本地数据、外部数据差集集合，找出单边账、金额不等、状态不一等数据
		for(BillBaseDataDto boaLocalDiff : boaLocalDiffList){
			count++;
			for(BillBaseDataDto boaOuterDiff : boaOuterDiffList){
				// 判断是否为同一笔订单交易（EventId、ProcessId、OrderId）
				if(StringUtils.equals(boaLocalDiff.getEventId(), boaOuterDiff.getEventId())
						&& StringUtils.equals(boaLocalDiff.getProcessId(), boaOuterDiff.getProcessId())
						&& StringUtils.equals(boaLocalDiff.getOrderId(), boaOuterDiff.getOrderId())){

					// 通过交易状态、金额，来判断为啥匹配不上，正常情况下只有这两种可能
					BoaResultDetail boaResultDetail = handlerCompareSet(boaOuterDiff, boaLocalDiff, boaBillTask);
					boaResultDetails.add(boaResultDetail);
					// 设置移除标识，不再重复记录到对账结果明细数据表中
					boaOuterDiff.setDelFlag("01");
					boaLocalDiff.setDelFlag("01");
				}
			}
			if(count == 500){
				// 批量新增
				boaResultDetailService.saveBatch(boaResultDetails);
				boaResultDetails.clear();
			}
		}
		if(count > 0){
			// 批量新增
			boaResultDetailService.saveBatch(boaResultDetails);
			boaResultDetails.clear();
		}
		// 保存本地差集数据至对账结果明细
		saveBoaLocalDiffListData(boaLocalDiffList, boaBillTask);
		// 保存账单差集数据至对账结果明细
		saveBoaOuterDiffListData(boaOuterDiffList, boaBillTask);
	}

	private BoaResultDetail handlerCompareSet(BillBaseDataDto boaOuterDiff, BillBaseDataDto boaLocalDiff, BoaBillTask boaBillTask){
		BoaResultDetail boaResultDetail = new BoaResultDetail();
		BeanUtils.copyProperties(boaOuterDiff, boaResultDetail);
		if(!StringUtils.equalsIgnoreCase(boaLocalDiff.getOrderStatus(), boaOuterDiff.getOrderStatus())){
			boaResultDetail.setBoaStatus(BoaStatusEnum.STATUSDIFF.getCode());
		} else if(new BigDecimal(boaLocalDiff.getOrderAmount())
				.compareTo(new BigDecimal(boaOuterDiff.getOrderAmount()))!=0){
			boaResultDetail.setBoaStatus(BoaStatusEnum.AMTDIFF.getCode());
		} else {
			boaResultDetail.setBoaStatus(BoaStatusEnum.SUCCESS.getCode());
		}
		boaResultDetail.setId(sequence.nextNo());
		boaResultDetail.setEventId(boaLocalDiff.getEventId());
		boaResultDetail.setProcessId(boaLocalDiff.getProcessId());
		boaResultDetail.setBoaDate(boaBillTask.getBoaDate());
		boaResultDetail.setOrderId(boaLocalDiff.getOrderId());
		boaResultDetail.setOrderType(boaLocalDiff.getOrderType());
		boaResultDetail.setOrderAmount(new BigDecimal(boaLocalDiff.getOrderAmount()));
		// 查询boa_data_bills
		BoaDataBills boaDataBills = boaDataBillsService.getOne(
				Wrappers.<BoaDataBills>lambdaQuery()
						.eq(BoaDataBills::getOrderId, boaOuterDiff.getOrderId())
						.eq(BoaDataBills::getOrderType, boaOuterDiff.getOrderType())
						.eq(BoaDataBills::getProcessId, boaBillTask.getId()));
		if(null != boaDataBills){
			boaResultDetail.setOutOrderData(boaDataBills.getOrderData());
		}
		// 查询boa_data_business
		BoaDataBusiness boaDataBusiness = boaDataBusinessService.getOne(
				Wrappers.<BoaDataBusiness>lambdaQuery()
						.eq(BoaDataBusiness::getOrderId, boaOuterDiff.getOrderId())
						.eq(BoaDataBusiness::getOrderType, boaOuterDiff.getOrderType())
						.eq(BoaDataBusiness::getProcessId, boaBillTask.getId()));
		if(null != boaDataBusiness){
			boaResultDetail.setPlatOrderData(boaDataBusiness.getOrderData());
		}
		boaResultDetail.setOrderStatus(boaLocalDiff.getOrderStatus());
		LocalDateTime currentTime = LocalDateTime.now();
		boaResultDetail.setCreatedTime(currentTime);
		boaResultDetail.setUpdatedTime(currentTime);
		boaResultDetail.setDataBelong(BillBelongEnum.PLAT.getCode());
		boaResultDetail.setIsHandler(BillHandlerEnum.INIT.getCode());
		return boaResultDetail;
	}

	/**
	 * 保存账单差集数据至对账结果明细
	 * @param boaOuterDiffList
	 * @param boaBillTask
	 */
	private void saveBoaOuterDiffListData(List<BillBaseDataDto> boaOuterDiffList, BoaBillTask boaBillTask) {
		if(boaOuterDiffList.size() > 0){
			List<BoaResultDetail> localBoaResultDetails1 = new ArrayList<>();
			int count = 0;
			for(BillBaseDataDto obj : boaOuterDiffList){
				count ++;
				if(StringUtils.equals(obj.getDelFlag(), "01")){
					continue;
				}
				BoaResultDetail boaResultDetail = new BoaResultDetail();
				BeanUtils.copyProperties(obj, boaResultDetail);
				boaResultDetail.setId(sequence.nextNo());
				boaResultDetail.setEventId(obj.getEventId());
				boaResultDetail.setProcessId(obj.getProcessId());
				boaResultDetail.setBoaDate(boaBillTask.getBoaDate());
				boaResultDetail.setOrderId(obj.getOrderId());
				boaResultDetail.setOrderType(obj.getOrderType());
				boaResultDetail.setOrderAmount(new BigDecimal(obj.getOrderAmount()));
				// 查询boa_data_bills
				BoaDataBills boaDataBills = boaDataBillsService.getOne(
						Wrappers.<BoaDataBills>lambdaQuery()
								.eq(BoaDataBills::getOrderId, obj.getOrderId())
								.eq(BoaDataBills::getOrderType, obj.getOrderType())
								.eq(BoaDataBills::getProcessId, boaBillTask.getId()));
				if(null != boaDataBills){
					boaResultDetail.setOutOrderData(boaDataBills.getOrderData());
				}
				boaResultDetail.setDataBelong(BillBelongEnum.OUT.getCode());
				boaResultDetail.setIsHandler(BillHandlerEnum.NOT.getCode());
				LocalDateTime currentTime = LocalDateTime.now();
				boaResultDetail.setCreatedTime(currentTime);
				boaResultDetail.setUpdatedTime(currentTime);
				boaResultDetail.setBoaStatus(BoaStatusEnum.UNILATERAL.getCode());
				localBoaResultDetails1.add(boaResultDetail);
				if(count == 500){
					// 批量新增
					boaResultDetailService.saveBatch(localBoaResultDetails1);
					localBoaResultDetails1.clear();
				}
			}
			if(count > 0){
				// 批量新增
				boaResultDetailService.saveBatch(localBoaResultDetails1);
				localBoaResultDetails1.clear();
			}
		}
	}

	/**
	 * 保存本地差集数据至对账结果明细
	 * @param boaLocalDiffList
	 * @param boaBillTask
	 */
	private void saveBoaLocalDiffListData(List<BillBaseDataDto> boaLocalDiffList, BoaBillTask boaBillTask) {
		if(boaLocalDiffList.size() == 0){
			return;
		}
		List<BoaResultDetail> localBoaResultDetails2 = new ArrayList<>();
		int count = 0;
		for(BillBaseDataDto obj : boaLocalDiffList){
			count ++;
			if(StringUtils.equals(obj.getDelFlag(), "01")){
				continue;
			}
			// 处理对账结果明细数据
			BoaResultDetail boaResultDetail = buildBoaResultDetail(obj, boaBillTask);
			localBoaResultDetails2.add(boaResultDetail);
			if(count == 500){
				// 批量新增
				boaResultDetailService.saveBatch(localBoaResultDetails2);
				localBoaResultDetails2.clear();
			}
		}
		if(count > 0){
			// 批量新增
			boaResultDetailService.saveBatch(localBoaResultDetails2);
			localBoaResultDetails2.clear();
		}
	}

	private BoaResultDetail buildBoaResultDetail(BillBaseDataDto obj, BoaBillTask boaBillTask){
		BoaResultDetail boaResultDetail = new BoaResultDetail();
		BeanUtils.copyProperties(obj, boaResultDetail);
		boaResultDetail.setId(sequence.nextNo());
		boaResultDetail.setEventId(obj.getEventId());
		boaResultDetail.setProcessId(obj.getProcessId());
		boaResultDetail.setBoaDate(boaBillTask.getBoaDate());
		boaResultDetail.setOrderId(obj.getOrderId());
		boaResultDetail.setOrderType(obj.getOrderType());
		boaResultDetail.setOrderAmount(new BigDecimal(obj.getOrderAmount()));
		// 查询boa_data_business
		BoaDataBusiness boaDataBusiness = boaDataBusinessService.getOne(
				Wrappers.<BoaDataBusiness>lambdaQuery()
						.eq(BoaDataBusiness::getOrderId, obj.getOrderId()).eq(BoaDataBusiness::getOrderType, obj.getOrderType())
						.eq(BoaDataBusiness::getProcessId, boaBillTask.getId()));
		if(null != boaDataBusiness){
			boaResultDetail.setPlatOrderData(boaDataBusiness.getOrderData());
		}
		LocalDateTime currentTime = LocalDateTime.now();
		boaResultDetail.setCreatedTime(currentTime);
		boaResultDetail.setUpdatedTime(currentTime);
		boaResultDetail.setDataBelong(BillBelongEnum.PLAT.getCode());
		boaResultDetail.setIsHandler(BillHandlerEnum.NOT.getCode());
		boaResultDetail.setBoaStatus(BoaStatusEnum.UNILATERAL.getCode());
		return boaResultDetail;
	}

	private List<BillBaseDataDto> convertBoaLocalDiffSet(String localDiffSet){
		// 本地数据差集
		List<BillBaseDataDto> boaLocalDiffList = new ArrayList<>();
		Set<String> boaLocalDiffSet = redisUtil.smembers(localDiffSet);
		// 数据解析处理，Set转换List
		boaLocalDiffSet.forEach((obj)->{
			String values[] = obj.split(",");
			String eventId = values[0];
			String processId = values[1];
			String orderId = values[2];
			String orderStatus = values[3];
			String orderAmount = values[4];
			String orderType = values[5];
			BillBaseDataDto billBaseDataDto = new BillBaseDataDto();
			billBaseDataDto.setEventId(eventId);
			billBaseDataDto.setProcessId(processId);
			billBaseDataDto.setOrderId(orderId);
			billBaseDataDto.setOrderStatus(orderType);
			billBaseDataDto.setOrderAmount(orderAmount);
			billBaseDataDto.setOrderType(orderStatus);
			boaLocalDiffList.add(billBaseDataDto);
		});
		return boaLocalDiffList;
	}

	private List<BillBaseDataDto> convertBoaOuterDiffSet(String outerDiffSet){
		// 外部数据差集
		List<BillBaseDataDto> boaOuterDiffList = new ArrayList<>();
		Set<String> boaOuterDiffSet = redisUtil.smembers(outerDiffSet);
		// 数据解析处理，Set转换List
		boaOuterDiffSet.forEach((obj)->{
			String values[] = obj.split(",");
			String eventId = values[0];
			String processId = values[1];
			String orderId = values[2];
			String orderStatus = values[3];
			String orderAmount = values[4];
			String orderType = values[5];
			BillBaseDataDto billBaseDataDto = new BillBaseDataDto();
			billBaseDataDto.setEventId(eventId);
			billBaseDataDto.setProcessId(processId);
			billBaseDataDto.setOrderId(orderId);
			billBaseDataDto.setOrderStatus(orderType);
			billBaseDataDto.setOrderAmount(orderAmount);
			billBaseDataDto.setOrderType(orderStatus);
			boaOuterDiffList.add(billBaseDataDto);
		});
		return boaOuterDiffList;
	}

	/**
	 * 处理redis交集数据，更新对账结果
	 * @param boaBillTask
	 */
	private void handlerBoaUnionResult(BoaBillTask boaBillTask, String unionSet) {
		int count = 0;
		// 对账结果明细数据存放List
		List<BoaResultDetail> boaResultDetails = new ArrayList<>();
		// 取出redis比对交集数据
		Set<String> boaUnionSet = redisUtil.smembers(unionSet);
		for(String str : boaUnionSet){
			count ++;
			// 解析存放的比对数据
			String values[] = str.split(",");
			String eventId = values[0];
			String processId = values[1];
			String orderId = values[2];
			String orderType = values[3];
			String orderAmount = values[4];
			String orderStatus = values[5];
			// 查询账单数据
			BoaDataBills boaDataBills = boaDataBillsService.getOne(
					Wrappers.<BoaDataBills>lambdaQuery()
							.eq(BoaDataBills::getEventId, eventId).eq(BoaDataBills::getProcessId, processId)
							.eq(BoaDataBills::getOrderId, orderId).eq(BoaDataBills::getOrderType, orderType));
			// 查询业务数据
			BoaDataBusiness boaDataBusiness = boaDataBusinessService.getOne(
					Wrappers.<BoaDataBusiness>lambdaQuery()
							.eq(BoaDataBusiness::getEventId, eventId).eq(BoaDataBusiness::getProcessId, processId)
							.eq(BoaDataBusiness::getOrderId, orderId).eq(BoaDataBusiness::getOrderType, orderType));
			// 组装对账结果明细数据
			BoaResultDetail boaResultDetail = buildBoaResultDetail(boaDataBusiness, boaDataBills, boaBillTask);
			boaResultDetails.add(boaResultDetail);
			// 批量处理对账结果明细数据
			if(count >= 500){
				boaResultDetailService.saveBatch(boaResultDetails);
				boaResultDetails.clear();
			}
		}
		if(count > 0){
			boaResultDetailService.saveBatch(boaResultDetails);
			boaResultDetails.clear();
		}
	}

	private BoaResultDetail buildBoaResultDetail(BoaDataBusiness boaDataBusiness, BoaDataBills boaDataBills, BoaBillTask boaBillTask){
		BoaResultDetail boaResultDetail = new BoaResultDetail();
		BeanUtils.copyProperties(boaDataBusiness, boaResultDetail);
		boaResultDetail.setPlatOrderData(boaDataBusiness.getOrderData());
		boaResultDetail.setOutOrderData(boaDataBills.getOrderData());
		boaResultDetail.setBoaDate(boaBillTask.getBoaDate());
		boaResultDetail.setBoaStatus(BoaStatusEnum.SUCCESS.getCode());
		LocalDateTime currentTime = LocalDateTime.now();
		boaResultDetail.setCreatedTime(currentTime);
		boaResultDetail.setUpdatedTime(currentTime);
		boaResultDetail.setDataBelong(BillBelongEnum.PLAT.getCode());
		boaResultDetail.setIsHandler(BillHandlerEnum.NOT.getCode());
		return boaResultDetail;
	}

}
