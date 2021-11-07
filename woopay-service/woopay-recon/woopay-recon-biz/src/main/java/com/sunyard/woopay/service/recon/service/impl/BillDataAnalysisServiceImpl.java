package com.sunyard.woopay.service.recon.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.BillFormatEnum;
import com.sunyard.woopay.common.core.constant.enums.BoaTaskEnum;
import com.sunyard.woopay.service.recon.dto.BillAnalysisRuleDto;
import com.sunyard.woopay.service.recon.dto.BillsDetailDataDto;
import com.sunyard.woopay.service.recon.entity.*;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.handler.BoaBillHandlerService;
import com.sunyard.woopay.service.recon.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 20:28
 * @Description: 账单解析
 */
@Slf4j
@Service
public class BillDataAnalysisServiceImpl implements BillDataAnalysisService {

	@Autowired
	private BoaRuleAnalysisService boaRuleAnalysisService;

	@Autowired
	private BoaTempBillsService boaTempBillsService;

	@Autowired
	private BoaDataBillsService boaDataBillsService;

	@Autowired
	private BoaDataBusinessService boaDataBusinessService;

	@Autowired
	private BoaBillTaskService boaBillTaskService;

	@Autowired
	private BoaBillHandlerService boaBillHandlerService;

	@Override
    public void billAnalysis(BoaEvent boaEvent, BoaBillTask boaBillTask){

		log.info("开始解析对账单数据：{}", JSONUtil.toJsonStr(boaBillTask));
		BoaEventParamChannel boaEventParamChannel = boaEvent.getBoaEventParamChannel();
		// 查找对账数据解析规则
		BoaRuleAnalysis boaRuleAnalysis = boaRuleAnalysisService.getOne(
				Wrappers.<BoaRuleAnalysis>lambdaQuery()
						.eq(BoaRuleAnalysis::getChannelParamId, boaEventParamChannel.getChannelParamId())
						.eq(BoaRuleAnalysis::getBillFormat, boaEventParamChannel.getBillFormat()));
		// 解析对账数据
		switch (BillFormatEnum.get(boaRuleAnalysis.getBillFormat())) {
			case VARIABLE:
				handlerVariable(boaEvent, boaBillTask, boaRuleAnalysis);
				break;
			default:
				// 暂不支持该格式类型的报文进行解析
				throw new BoaException(BizException.NOT_SUPPORTED_BILLFORMAT_ANALYSIS);
		}
		log.info("更新对账任务状态，对账单完成解析【status：2】");
		boaBillTaskService.updateTask(boaBillTask.getId(), BoaTaskEnum.ANALYSIS.getStatus());
    }

	/**
	 *
	 * @param boaEvent
	 * @param boaBillTask
	 * @param boaRuleAnalysis
	 */
	private void handlerVariable(BoaEvent boaEvent, BoaBillTask boaBillTask, BoaRuleAnalysis boaRuleAnalysis){
		try {
			log.info("变长报文格式类对账数据，解析转换为统一数据处理");
			String ruleTemplate = JSONObject.toJSONString(boaRuleAnalysis.getRuleTemplate());
			log.info("对账单数据解析规则：{}", ruleTemplate);

			List<BoaDataBusiness> boaDataBusinesses = new ArrayList<BoaDataBusiness>();
			// 查询对账单临时表数据
			int count = boaTempBillsService.count(
					Wrappers.<BoaTempBills>lambdaQuery()
							.eq(BoaTempBills::getEventId, boaBillTask.getEventId())
							.eq(BoaTempBills::getProcessId, boaBillTask.getId()));
			log.info("待解析的对账临时数据，size：{}", count);
			for(int i=0; i<count; i+=500){
				String eventId = boaBillTask.getEventId();
				String processId = boaBillTask.getId();
				List<BoaTempBills> boaTempBillsList = boaTempBillsService.pageQuery(500, i, eventId, processId);
				log.info("批量获取对账临时数据，进行解析处理，size：" + boaTempBillsList.size());
				// 处理数据
				List<BillsDetailDataDto> billsDetailDataDtos = new ArrayList<>();
				for(BoaTempBills boaTempBill : boaTempBillsList){
					// 解析临时账单数据
					BillsDetailDataDto billsDetailDataDto = analysisBill(boaTempBill, ruleTemplate);
					billsDetailDataDto.setEventId(boaTempBill.getEventId());
					billsDetailDataDto.setProcessId(boaTempBill.getProcessId());
					billsDetailDataDto.setTxnDate(boaBillTask.getBoaDate());
					billsDetailDataDtos.add(billsDetailDataDto);
				}
				// 账单规范不一，对需要的数据，进行转换统一格式
				List<BoaDataBills> boaDataBillss = boaBillHandlerService.handlerUnifiedSpecBill(boaEvent, billsDetailDataDtos);

				log.info("批量保存解析完成的账单数据、平台数据", count);
				boaDataBillsService.saveBatch(boaDataBillss);
				boaDataBusinessService.saveBatch(boaDataBusinesses);
				boaDataBillss.clear();
			}
		} catch (Exception e) {
			log.error("变长报文格式类对账数据，解析转换为统一数据处理，处理失败：", e);
			throw new BoaException(BizException.BILLFILE_SAVE_FAIL);
		}
	}

	/**
	 * 对账单数据解析
	 * @param boaTempBill
	 * @param ruleTemplate
	 * @return
	 * @throws Exception
	 */
	private BillsDetailDataDto analysisBill(BoaTempBills boaTempBill, String ruleTemplate) throws Exception {
		BillsDetailDataDto billsDetailDataDto = new BillsDetailDataDto();
		// 对账单源数据
		String billRowData = boaTempBill.getRowData();

		// 对账单解析规则
		String jsonRuleStr = ruleTemplate.replace("\\", "").substring(1, ruleTemplate.replace("\\", "").length() - 1);
		List<BillAnalysisRuleDto> billAnalysisRuleDtoList = JSON.parseArray(jsonRuleStr, BillAnalysisRuleDto.class);

		for(BillAnalysisRuleDto billAnalysisRuleDto : billAnalysisRuleDtoList){
			// 截取账单数据
			String[] split = billRowData.substring(0, billRowData.length()).split(billAnalysisRuleDto.getTags());
			// 校验读取行标
			int index = Integer.valueOf(billAnalysisRuleDto.getIndex());
			if(index > split.length-1){
				continue;
			}
			String value = split[index].trim();
			if(value.contains("`")){
				// 去除特殊字符
				value = value.replace("`", "");
			}
			// 反射获取bean属性field
			String keyId = billAnalysisRuleDto.getKeyId();
			billsDetailDataDto.getClass().getDeclaredField(keyId);
			// 获得属性描述器，进行set
			PropertyDescriptor propertyDescriptor = new PropertyDescriptor(keyId, billsDetailDataDto.getClass());
			Method setMethod = propertyDescriptor.getWriteMethod();
			setMethod.invoke(billsDetailDataDto, value);
		}
		return billsDetailDataDto;
	}
}
