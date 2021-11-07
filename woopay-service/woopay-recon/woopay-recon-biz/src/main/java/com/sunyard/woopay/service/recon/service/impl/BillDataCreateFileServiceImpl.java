package com.sunyard.woopay.service.recon.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.BoaStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.BoaTaskEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.order.po.MchOrdOnlinePayLog;
import com.sunyard.woopay.service.order.po.RefOrdOnlineLog;
import com.sunyard.woopay.service.recon.entity.BoaBillTask;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.entity.BoaFileRecord;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 20:28
 * @Description: 对账单文件生成（废弃）
 */
@Deprecated
@Slf4j
@Service
public class BillDataCreateFileServiceImpl implements BillDataCreateFileService {

	@Autowired
	private OssService ossService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${billFilePutPath}")
	private String billFilePutPath;

	@Value("${billFileBucketName}")
	private String billFileBucketName;

	@Autowired
	private BoaEventParamBasicService boaEventParamBasicService;

	@Autowired
	private BoaResultDetailService boaResultDetailService;

	@Autowired
	private BoaFileRecordService boaFileRecordService;

	@Autowired
	private BoaBillTaskService boaBillTaskService;

	/**
	 * 对账文件创建
	 * @param boaEvent
	 * @param boaBillTask
	 */
	@Override
	public void createBillFile(BoaEvent boaEvent, BoaBillTask boaBillTask) {

		/*// 1、查询基础配置参数，获取生成文件格式（csv、excel）
		BoaEventParamBasic boaEventParamBasic = boaEventParamBasicService.getOne(
				Wrappers.<BoaEventParamBasic>lambdaQuery()
						.eq(BoaEventParamBasic::getBasicParamId, boaEvent.getBasicParamId()));
		log.info("查询对账事件基础配置：{}", JSONObject.toJSON(boaEventParamBasic));
		if(null == boaEventParamBasic){
			throw new BoaException(BizException.ILLEGAL_EVENT_PARAM_BASIC);
		}

		// 2、获取本次对账结果明细
		List<BoaResultDetail> boaResultDetailList = queryBoaResultDetails(boaBillTask);
		log.info("查询对账对账结果明细，size：{}", boaResultDetailList.size());

		// 3、根据对账文件格式，进行文件生成处理，并同步上传至文件服务器
		log.info("开始生成[{}]日对账文件", boaBillTask.getBoaDate());
		String fileName = boaBillTask.getBizSysId() + boaEvent.getEventType() + boaBillTask.getBoaDate();
		File billFile = null;
		switch (BillFileTypeEnum.get(boaEventParamBasic.getBillFileType())){
			case CSV:
				// 标题栏内容（可考虑配置化）
				List<String> exportData = buildCsvHead();
				// 数据筛选，文件内容
				List<List<String>> datalist = handlerCsvBody(boaResultDetailList, boaBillTask);
				// 创建文件
				billFile = CsvUtil.createCSVFile(exportData, datalist, billFilePutPath, fileName);
				break;

			case EXCEL:
				// TODO
				break;

			default:
				// 不支持生成此类型对账单文件
				throw new BoaException(BizException.NOT_SUPPORTED_BILLFILE_CREATE);
		}

		// 4、上传文件服务器
		uploadFileSystem(billFile, boaEvent, boaBillTask);

		// 5、新增对账单文件生成记录
		updateOrSaveBillFileRecord(boaEvent, boaBillTask, billFile.getName(), billFile.length());*/

		// 6、更新对账任务状态
		boaBillTaskService.updateTask(boaBillTask.getId(), BoaTaskEnum.FINISH.getStatus());
	}

	private List<String> buildCsvHead() {
		List<String> exportData = new ArrayList<>();
		exportData.add("业务系统");
		exportData.add("交易时间");
		exportData.add("订单金额");
		exportData.add("交易类型");
		exportData.add("交易状态");
		exportData.add("商户订单号");
		exportData.add("平台订单号");
//		exportData.add("通道订单号");
		return exportData;
	}

	/**
	 * 处理生成CSV对账文件，文件内容填充
	 * @param boaResultDetailList
	 * @param boaBillTask
	 * @return
	 */
	private List<List<String>> handlerCsvBody(List<BoaResultDetail> boaResultDetailList, BoaBillTask boaBillTask) {

		List<List<String>> dataList = new ArrayList<>();
		boaResultDetailList.stream().forEach(obj -> {
			List<String> boaResultDetail = new ArrayList<String>();
			boaResultDetail.add(boaBillTask.getBizSysId());
			boaResultDetail.add(obj.getBoaDate());
			boaResultDetail.add(obj.getOrderAmount().toString());
			boaResultDetail.add(obj.getOrderType());
			boaResultDetail.add(obj.getOrderStatus());
			// 订单号需要特殊处理
			if(null != obj.getPlatOrderData()){
				if(StringUtils.equals(obj.getOrderType(), "01")){
					// 商户订单号
					JSONObject platOrderData = JSONObject.parseObject(obj.getPlatOrderData().toString());
					MchOrdOnlinePayLog mchOrdOnlinePayLog = JSONObject.toJavaObject(platOrderData, MchOrdOnlinePayLog.class);
					boaResultDetail.add(mchOrdOnlinePayLog.getMchOrdId());
				}else if(StringUtils.equals(obj.getOrderType(), "02")){
					// 商户订单号
					JSONObject platOrderData = JSONObject.parseObject(obj.getPlatOrderData().toString());
					RefOrdOnlineLog refOrdOnlineLog = JSONObject.toJavaObject(platOrderData, RefOrdOnlineLog.class);
					boaResultDetail.add(refOrdOnlineLog.getReqRefOrdId());
				}
			}
			// 平台订单号
			boaResultDetail.add(obj.getOrderId());
			dataList.add(boaResultDetail);
		});

		return dataList;
	}

	/**
	 * 查询对账结果明细数据
	 * @param boaBillTask
	 * @return
	 */
	private List<BoaResultDetail> queryBoaResultDetails(BoaBillTask boaBillTask) {
		List<BoaResultDetail> boaResultDetailList = boaResultDetailService.list(
				Wrappers.<BoaResultDetail>lambdaQuery()
						.eq(BoaResultDetail::getEventId, boaBillTask.getEventId())
						.eq(BoaResultDetail::getProcessId, boaBillTask.getId())
						.eq(BoaResultDetail::getBoaDate, boaBillTask.getBoaDate())
						.eq(BoaResultDetail::getBoaStatus, BoaStatusEnum.SUCCESS.getCode()));
		return boaResultDetailList;
	}

	/**
	 * 更新新增对账文件生成记录
	 * @param boaBillTask
	 * @param fileName
	 * @param fileSize
	 */
	private void updateOrSaveBillFileRecord(BoaEvent boaEvent, BoaBillTask boaBillTask, String fileName, Long fileSize) {

		log.info("task finish，记录 boa_file_record");
		BoaFileRecord boaFileRecord = boaFileRecordService.getOne(
				Wrappers.<BoaFileRecord>lambdaQuery()
						.eq(BoaFileRecord::getBizSysId, boaBillTask.getBizSysId())
//						.eq(BoaFileRecord::getEventId, boaBillTask.getEventId())
						.eq(BoaFileRecord::getBoaDate, boaBillTask.getBoaDate()));
		if(null != boaFileRecord){
			// 更新
			boaFileRecord.setBucketName(billFileBucketName);
			boaFileRecord.setFileName(fileName);
			boaFileRecord.setFileSize(fileSize);
			LocalDateTime currentTime = LocalDateTime.now();
			boaFileRecord.setUpdateTime(currentTime);
			boaFileRecordService.updateById(boaFileRecord);
		} else {
			// 新增
			boaFileRecord = new BoaFileRecord();
			boaFileRecord.setId(sequence.nextNo());
			boaFileRecord.setBizSysId(boaBillTask.getBizSysId());
//			boaFileRecord.setEventId(boaBillTask.getEventId());
			boaFileRecord.setBoaDate(boaBillTask.getBoaDate());
			boaFileRecord.setBucketName(billFileBucketName);
			boaFileRecord.setFileName(fileName);
			boaFileRecord.setFileSize(fileSize);
			boaFileRecord.setType(boaEvent.getEventType());
			LocalDateTime currentTime = LocalDateTime.now();
			boaFileRecord.setCreateTime(currentTime);
			boaFileRecord.setUpdateTime(currentTime);
			boaFileRecordService.save(boaFileRecord);
		}
	}

	/**
	 * 上传对账生成文件，至文件服务器
	 * @param billFile
	 * @param boaEvent
	 * @param boaBillTask
	 */
	private void uploadFileSystem(File billFile, BoaEvent boaEvent, BoaBillTask boaBillTask) {

		log.info("开始上传[{}]日对账文件，至文件服务器》bucketName[{}]", boaBillTask.getBoaDate(), billFileBucketName);
		boolean result = ossService.upload(billFileBucketName, billFile.getName(), billFile);
		if(! result){
			throw new BoaException(BizException.UPLOAD_FILE_SERVICE_FAIL);
		}
		if(null != billFile){
			// 成功上传至文件服务器后，删除本地生成文件
			billFile.delete();
		}
	}
}
