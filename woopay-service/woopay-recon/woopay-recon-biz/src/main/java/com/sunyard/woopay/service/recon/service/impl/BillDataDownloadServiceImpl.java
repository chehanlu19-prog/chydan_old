package com.sunyard.woopay.service.recon.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.BoaTaskEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.calc.entity.SysFile;
import com.sunyard.woopay.service.recon.entity.*;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.feign.WoopayTxnBaseFeign;
import com.sunyard.woopay.service.recon.service.BillDataDownloadService;
import com.sunyard.woopay.service.recon.service.BoaBillTaskService;
import com.sunyard.woopay.service.recon.service.BoaRuleAnalysisService;
import com.sunyard.woopay.service.recon.service.BoaTempBillsService;
import com.sunyard.woopay.service.recon.utils.HttpUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 20:28
 * @Description: 外部对账单下载
 */
@Slf4j
@Service
public class BillDataDownloadServiceImpl implements BillDataDownloadService {

	@Autowired
	private OssService ossService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${outBillFileBucketName}")
	private String outBillFileBucketName;

	@Autowired
	private WoopayTxnBaseFeign woopayTxnBaseFeign;

	@Autowired
	private BoaTempBillsService boaTempBillsService;

	@Autowired
	private BoaRuleAnalysisService boaRuleAnalysisService;

	@Autowired
	private BoaBillTaskService boaBillTaskService;

	/**
	 * 外部对账下载主流程
	 * @param boaEvent
	 * @param boaBillTask
	 */
	@Override
	public void downloadBill(BoaEvent boaEvent, BoaBillTask boaBillTask) {

		log.info("执行下载对账单任务：{}", JSONUtil.toJsonStr(boaBillTask));
		// 对账事件通道配置
		BoaEventParamChannel boaEventParamChannel = boaEvent.getBoaEventParamChannel();
		log.info("对账事件通道配置：{}", JSONUtil.toJsonStr(boaEvent));

		// 查询解析规则
		BoaRuleAnalysis boaRuleAnalysis = boaRuleAnalysisService.getOne(
				Wrappers.<BoaRuleAnalysis>lambdaQuery()
						.eq(BoaRuleAnalysis::getChannelParamId, boaEventParamChannel.getChannelParamId())
						.eq(BoaRuleAnalysis::getBillFormat, boaEventParamChannel.getBillFormat()));
		log.info("对账事件通道对账单解析规则，配置数据：{}", JSONUtil.toJsonStr(boaRuleAnalysis));
		if(null == boaRuleAnalysis){
			throw new BoaException(BizException.ILLEGAL_BOA_ANALYSIS_RULE);
		}
		// 对账单下载地址（文件服务器存放文件ID）
		String billFileId = null;
		switch (boaEventParamChannel.getProtocol()) {
			case "http":
				billFileId = downloadByHttp(boaEventParamChannel, boaBillTask);
				break;
//			case "https":
//				break;
			default:
				throw new BoaException(BizException.ILLEGAL_REQUEST_PROTOCOL);
		}

		// 查询平台统一文件管理服务，获取上传文件名，读取对账单文件
		InputStream inputStream = readBoaBillFile(billFileId);

		log.info("处理解析对账单文件，保存数据库账单临时表");
		handlerBillFileSaveTemp(inputStream, boaRuleAnalysis, boaBillTask, boaEvent);

		log.info("更新对账任务状态，对账单完成下载【status：1】");
		boaBillTaskService.updateTask(boaBillTask.getId(), BoaTaskEnum.DOWNLOAD.getStatus());
	}

	/**
	 * 查找读取对账单文件
	 * @param billFileId
	 * @return
	 */
	private InputStream readBoaBillFile(String billFileId) {
		// 对账单文件下载失败
		if(StringUtils.isEmpty(billFileId)){
			throw new BoaException(BizException.BILLFILE_DOWNLOAD_FAIL);
		}
		log.info("开始请求文件服务器，查找读取对账单文件");
		R<SysFile> result = woopayTxnBaseFeign.filerecordGetById(billFileId);
		if(1 == result.getCode()){
			log.error("查询平台统一文件管理服务，获取上传文件名失败：{}", JSONUtil.toJsonStr(result));
			throw new BoaException(BizException.BILLFILE_DOWNLOAD_FAIL);
		}
		String billFileName = result.getData().getFileName();
		log.info("请求文件服务器读取对账单文件，bucketName：{}，billFileName：{}", outBillFileBucketName, billFileName);

		// 文件服务器下载读取账单文件
		return downloadBillFile(billFileName);
	}

	/**
	 * 文件服务器下载读取账单文件
	 * @param billFileName
	 * @return
	 */
	private InputStream downloadBillFile(String billFileName){
		InputStream inputStream = null;
		try {
			// 请求文件服务器获取
			inputStream = ossService.loadStream(outBillFileBucketName, billFileName);
		} catch (Exception e){
			log.error("请求文件服务器，对账单文件查找失败：", e);
			throw new BoaException(BizException.REQ_FILE_SERVICE_FAIL);
		}
		if(inputStream == null){
			log.error("请求文件服务器，对账单文件查找不存在");
			throw new BoaException(BizException.BILLFILE_ACHIEVE_FAIL);
		}
		return inputStream;
	}

	/**
	 * 读取对账单数据，保存至对账单临时表中
	 * @param inputStream
	 * @param boaBillTask
	 * @return
	 */
	private void handlerBillFileSaveTemp(InputStream inputStream, BoaRuleAnalysis boaRuleAnalysis, BoaBillTask boaBillTask, BoaEvent boaEvent){
		log.info("读取对账单文件数据，处理后保存至数据库对账单临时表");
		try {
			// 1、获取解析规则
			String byteCode = boaRuleAnalysis.getByteCode();
			String startIndex = boaRuleAnalysis.getStartIndex();
			String endTag = boaRuleAnalysis.getFinishTag();
			// 2、处理对账单文件，批量保存至数据库
			int lineIndex = 0;
			List<BoaTempBills> datas = new ArrayList<>();
			DataInputStream in = new DataInputStream(inputStream);
			//设置编码格式，解决中文乱码问题
			BufferedReader br = new BufferedReader(new InputStreamReader(in, byteCode));
			String line = null;
			while ((line = br.readLine()) != null){
				lineIndex ++;
				if(StringUtils.isNotEmpty(endTag) && line.contains(endTag)){
					break;
				}
				// 指定行标读取对账数据
				if(lineIndex < Integer.valueOf(startIndex)){
					continue;
				}
				// 组装数据
				BoaTempBills detailData = new BoaTempBills();
				detailData.setId(sequence.nextNo());
				detailData.setEventId(boaBillTask.getEventId());
				detailData.setRowIndex(String.valueOf(lineIndex));
				detailData.setRowData(line);
				detailData.setProcessId(boaBillTask.getId());
				detailData.setCreatedTime(LocalDateTime.now());
				datas.add(detailData);
				if(datas.size() == Integer.valueOf(500)){
					// 执行入库，并清空集合
					boaTempBillsService.saveBatch(datas);
					log.info("*********insert bill to boa_temp_bills，size：" + datas.size());
					datas.clear();
				}
			}
			// 循环结束，判断list是否>0 ，是入库
			if(datas.size() > 0){
				// 执行入库，并清空集合
				boaTempBillsService.saveBatch(datas);
				log.info("*********insert bill to boa_temp_bills，size：" + datas.size());
				datas.clear();
			}
		} catch (Exception e){
			log.error("读取对账单数据，保存至对账单临时表失败：", e);
			throw new BoaException(BizException.BILLFILE_SAVE_FAIL);
		}
	}

	/**
	 * http方式下载对账单
	 * @param boaEventParamChannel
	 * @param boaBillTask
	 * @return
	 */
	private String downloadByHttp(BoaEventParamChannel boaEventParamChannel, BoaBillTask boaBillTask) {
		// 发送数据
		Map<String, Object> params = buildReqParam(boaEventParamChannel, boaBillTask);
		log.info("发送http请求下载对账单，参数:{}", JSONUtil.toJsonStr(params));
		try {
			// 发送地址
			String sendUrl = boaEventParamChannel.getRequestUrl();
			log.info("发送http请求下载对账单，url:{}", sendUrl);

			// 执行发送
			String responseMsg = HttpUtils.doPost(sendUrl, JSONObject.toJSON(params));
			log.info("发送http请求下载对账单，响应:{}", responseMsg);

			if(StringUtils.isEmpty(responseMsg)){
				return null;
			} else {
				// 解析返回响应结果
				String code = JSONObject.parseObject(responseMsg).getString("code");
				if(StringUtils.equals("10000", code)){
					String data = JSONObject.parseObject(responseMsg).getString("biz_content");
					return JSONObject.parseObject(data).getString("fileId");
				} else {
					return null;
				}
			}

		} catch (Exception e) {
			log.error("发送http请求下载对账单，出现异常:{}", params, e);
			throw new RuntimeException("对账单文件下载失败");
		}
	}

	private Map<String, Object> buildReqParam(BoaEventParamChannel boaEventParamChannel, BoaBillTask boaBillTask){
		Map<String, Object> params = new HashMap<>();
		try {
			// 业务配置参数
			params.put("billDate", boaBillTask.getBoaDate());
			params.put("bizSysId", boaBillTask.getBizSysId());

		} catch (Exception e){
			log.error("发送http请求下载对账单，请求参数组装失败", e);
			throw new BoaException("request params error", "发送http请求下载对账单，请求参数组装失败");
		}
		return params;
	}

	/**
	 * https方式下载对账单
	 * @param boaEventParamChannel
	 * @param boaBillTask
	 * @return
	 */
	private String downloadByHttps(BoaEventParamChannel boaEventParamChannel, BoaBillTask boaBillTask) {
		return null;
	}
}
