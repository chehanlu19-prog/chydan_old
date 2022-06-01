package com.sunyard.woopay.service.recon.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.ReGalleryPlatDataMapper;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.*;
import com.sunyard.woopay.service.recon.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Description:通道数据比对
 * User: li.xiang
 * Date:2022/3/11 13:42
 */
@Slf4j
@Service
public class GalleryDataCompare {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private RedisUtil redisUtil;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Autowired
	private ReGalleryRsltDtlErrorService reGalleryRsltDtlErrorService;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private ReGalleryBillDataService reGalleryBillDataService;

	@Autowired
	private ReGalleryPlatDataService reGalleryPlatDataService;

	@Autowired
	private ReGalleryPlatDataMapper reGalleryPlatDataMapper;

	/**
	 * 通道数据比对
	 * @param reProcessDtlLog
	 * @param retryNum
	 * @throws Exception
	 */
	public void dataCompare(ReProcessDtlLog reProcessDtlLog, String retryNum)throws Exception {
		//更新对账进度明细表 执行状态：执行中
		boolean upFlag =reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum, ReconProgressEnum.GALLERY_COMP.getCode());
		if(!upFlag){
			throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
		}
		//将该进度编号的平台通道数据表的状态修改为 00 待对账
		reGalleryPlatDataService.updateReconStatusInitial(reProcessDtlLog.getProcessId(),reProcessDtlLog.getGalleryId());
		//若该进度编号（等同账单日期）已产生对账明细，则先删除通道对账明细，通道对账明细差错表数据
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("node_id",reProcessDtlLog.getNodeId());
		List<ReGalleryBillData> dtlErrorDataList = reGalleryRsltDtlErrorService.list(queryWrapper);
		if(dtlErrorDataList != null){
			reGalleryRsltDtlErrorService.remove(queryWrapper);
		}
		// redis 比对数据存放集合的名称
		String unionSet = null;
		String localSet = null;
		String outerSet = null;
		String localDiffSet = null;
		String outerDiffSet = null;
		try {
			log.info("查询要比对的数据，存放集合中：本地数据（localSet），外部系统数据（outerSet）");
			unionSet = "{gallery}:unionSet~" + reProcessDtlLog.getNodeId();
			localSet = "{gallery}:localSet~" + reProcessDtlLog.getNodeId();
			outerSet = "{gallery}:outerSet~" + reProcessDtlLog.getNodeId();
			localDiffSet = "{gallery}:localDiffSet~" + reProcessDtlLog.getNodeId();
			outerDiffSet = "{gallery}:outerDiffSet~" + reProcessDtlLog.getNodeId();
			// 查询本地数据
			List<String> srcBillDataList= reGalleryPlatDataService.findPlatBillData(reProcessDtlLog.getProcessId());
			for(String srcbillData : srcBillDataList){
				// 将localSet存入redis中
				redisUtil.add(localSet, srcbillData);
			}
			// 查询账单数据
			List<String> trgtbillPayDataList= reGalleryBillDataService.findGalleryBillData(reProcessDtlLog.getNodeId());
			for(String trgtbillData : trgtbillPayDataList){
				// 将localSet存入redis中
				redisUtil.add(outerSet, trgtbillData);
			}
			log.info("触发redis比对对账单数据，得出对账数据的交集、差集");
			redisUtil.sinterstore(0, localSet, outerSet, unionSet);
			redisUtil.sdiffstore(0, localSet, unionSet, localDiffSet);
			redisUtil.sdiffstore(0, outerSet, unionSet, outerDiffSet);

			log.info("获取redis对账结果，处理已对账数据明细");
			handlerGalleryUnionResult(reProcessDtlLog, unionSet);
			log.info("获取redis对账结果，处理对账未匹配上数据明细");
			handlerGalleryNotUnionResult(reProcessDtlLog, localDiffSet, outerDiffSet);

			QueryWrapper queryWrapper1 = new QueryWrapper();
			queryWrapper1.eq("node_id",reProcessDtlLog.getNodeId());
			int num = reGalleryRsltDtlErrorService.count(queryWrapper1);
			String status = null;
			if (num > 0){
				status = ReconProcessStatusEnum.EXEC_ERROR.getCode();
				//发送异常至消息中心
				MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
				messageNotifyDto.setEventId("EventId_00013");
				messageNotifyDto.setBillDate(reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
				messageNotifyDto.setReconDate(reProcessDtlLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
				messageNotifyDto.setReconNode(ReconProcessNodeEnum.GALLERY_CICC_RECON.getMsg());
				sendMessageNotify.sendExceToMessage(messageNotifyDto);
			}else {
				status = ReconProcessStatusEnum.EXEC_SUCCESS.getCode();
			}
			//更新对账进度明细表，执行结果：执行成功
			upFlag =reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(), status,null);
			if(!upFlag){
				throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
			}
			//更新更新对账总进度，执行结果:执行成功
			ReProcessLog reProLog = new ReProcessLog();
			reProLog.setProcessId(reProcessDtlLog.getProcessId());
			reProLog.setProcessNode(ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
			upFlag = reProcessLogService.updateExecStatus(reProLog,status);
			if(!upFlag){
				throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
			}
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
	 * 处理redis交集数据，更新对账结果
	 * @param reProcessDtlLog
	 */
	private void handlerGalleryUnionResult(ReProcessDtlLog reProcessDtlLog, String unionSet) {
		int count = 0;
		// 对账结果明细数据存放List
		List<ReGalleryPlatData> galleryResultDetails = new ArrayList<>();
		// 取出redis比对交集数据
		Set<String> galleryUnionSet = redisUtil.smembers(unionSet);
		for(String str : galleryUnionSet){
			count ++;
			// 解析存放的比对数据
			String values[] = str.split(",");
			String galleryOrderId = values[0];
			ReGalleryPlatData reGalleryPlatData = new ReGalleryPlatData();
			reGalleryPlatData.setGalleryOrderId(galleryOrderId);
			reGalleryPlatData.setReconStatus("02");//02 对账成功
			galleryResultDetails.add(reGalleryPlatData);
			// 批量处理对账结果明细数据
			if(count == 500){
				reGalleryPlatDataService.updateBatchByGalleryId(galleryResultDetails);
				galleryResultDetails.clear();
				count = 0;
			}
		}
		if(count > 0){
			reGalleryPlatDataService.updateBatchByGalleryId(galleryResultDetails);
			galleryResultDetails.clear();
		}
	}

	/**
	 * 处理未匹配对账数据
	 * @param reProcessDtlLog
	 * @param localDiffSet
	 * @param outerDiffSet
	 */
	private void handlerGalleryNotUnionResult(ReProcessDtlLog reProcessDtlLog, String localDiffSet, String outerDiffSet) {
		int count = 0;
		// 对账结果明细数据集合
		List<ReGalleryRsltDtlError> galleryResultDetailsEr = new ArrayList<>();
		// 本地数据差集
		List<ReGalleryRsltDtl> galleryLocalDiffList = convertGalleryDiffSet(localDiffSet,reProcessDtlLog);
		// 外部数据差集
		List<ReGalleryRsltDtl> galleryOuterDiffList = convertGalleryDiffSet(outerDiffSet,reProcessDtlLog);
		List<ReGalleryPlatData> updateResultDetails = new ArrayList<>();
		// 遍历本地数据、外部数据差集集合，找出单边账、金额不等、状态不一等数据
		for(ReGalleryRsltDtl boaLocalDiff : galleryLocalDiffList){
			for(ReGalleryRsltDtl boaOuterDiff : galleryOuterDiffList){
				// 判断是否为同一笔订单交易（GalleryOrderId）
				if(StringUtils.equals(boaLocalDiff.getGalleryOrderId(), boaOuterDiff.getGalleryOrderId())
						&& StringUtils.equals(boaLocalDiff.getProcessId(), boaOuterDiff.getProcessId())){
					count++;
					// 通过交易状态、金额，来判断为啥匹配不上，正常情况下只有这两种可能
					ReGalleryRsltDtlError boaResultDetail = handlerCompareSet(boaOuterDiff, boaLocalDiff, reProcessDtlLog);
					galleryResultDetailsEr.add(boaResultDetail);
					ReGalleryPlatData reGalleryPlatData = new ReGalleryPlatData();
					reGalleryPlatData.setGalleryOrderId(boaLocalDiff.getGalleryOrderId());
					reGalleryPlatData.setReconStatus(ReconStatusEnum.FAILD.getCode());//03 对账失败
					updateResultDetails.add(reGalleryPlatData);

					// 设置移除标识，不再重复记录到对账结果明细数据表中
					boaOuterDiff.setReconStatus("03");
					boaLocalDiff.setReconStatus("03");
				}
			}
			if(count == 500){
				// 批量新增
				reGalleryRsltDtlErrorService.saveBatch(galleryResultDetailsEr);
				reGalleryPlatDataMapper.updateBatchFaildByGalleryId(updateResultDetails);
				updateResultDetails.clear();
				galleryResultDetailsEr.clear();
				count = 0;
			}
		}
		if(count > 0){
			// 批量新增
			reGalleryRsltDtlErrorService.saveBatch(galleryResultDetailsEr);
			galleryResultDetailsEr.clear();
			reGalleryPlatDataMapper.updateBatchFaildByGalleryId(updateResultDetails);
			updateResultDetails.clear();
		}
		// 保存本地差集数据至对账结果明细
		saveBoaDiffListData(galleryLocalDiffList, reProcessDtlLog,"S");
		// 保存账单差集数据至对账结果明细
		saveBoaDiffListData(galleryOuterDiffList, reProcessDtlLog,"T");
	}

	private List<ReGalleryRsltDtl> convertGalleryDiffSet(String diffSet, ReProcessDtlLog reProcessDtlLog){
		// 本地数据差集
		List<ReGalleryRsltDtl> boaLocalDiffList = new ArrayList<>();
		Set<String> boaLocalDiffSet = redisUtil.smembers(diffSet);
		// 数据解析处理，Set转换List
		boaLocalDiffSet.forEach((obj)->{
			String values[] = obj.split(",");
			String galleryOrderId = values[0];
			String trxAmt = values[1];
			String trxStatus = values[2];
			ReGalleryRsltDtl billBaseDataDto = new ReGalleryRsltDtl();
			billBaseDataDto.setProcessId(reProcessDtlLog.getProcessId());
			billBaseDataDto.setGalleryDtlId(sequence.nextNo());
			billBaseDataDto.setGalleryOrderId(galleryOrderId);
			billBaseDataDto.setTrxStatus(trxStatus);
			billBaseDataDto.setTrxAmt(new BigDecimal(trxAmt));
			boaLocalDiffList.add(billBaseDataDto);
		});
		return boaLocalDiffList;
	}

	private ReGalleryRsltDtlError handlerCompareSet(ReGalleryRsltDtl boaOuterDiff, ReGalleryRsltDtl boaLocalDiff, ReProcessDtlLog reProcessDtlLog){
		ReGalleryRsltDtlError resultDetailEr = new ReGalleryRsltDtlError();
		resultDetailEr.setMissType("02");
		resultDetailEr.setGalleryDtlErrId(sequence.nextNo());
		resultDetailEr.setNodeId(reProcessDtlLog.getNodeId());
		resultDetailEr.setProcessId(reProcessDtlLog.getProcessId());
		JSONObject srcObject = new JSONObject();
		srcObject.set("srcGalleryOrderId",boaLocalDiff.getGalleryOrderId());
		srcObject.set("srcTrxAmt",boaLocalDiff.getTrxAmt());
		srcObject.set("srcTrxStatus",boaLocalDiff.getTrxStatus());
		JSONObject trgtObject = new JSONObject();
		trgtObject.set("trgtGalleryOrderId",boaOuterDiff.getGalleryOrderId());
		trgtObject.set("trgtTrxAmt",boaOuterDiff.getTrxAmt());
		trgtObject.set("trgtTrxStatus",boaOuterDiff.getTrxStatus());
		resultDetailEr.setBillDate(reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		resultDetailEr.setReconDate(reProcessDtlLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		resultDetailEr.setGalleryId(reProcessDtlLog.getGalleryId());
		resultDetailEr.setReconStatus("03");
		resultDetailEr.setHandlerStatus("00");
		// 查询boa_data_bills
		ReGalleryPlatData reGalleryPlatData = reGalleryPlatDataService.getOne(
				Wrappers.<ReGalleryPlatData>lambdaQuery()
						.eq(ReGalleryPlatData::getProcessId, reProcessDtlLog.getProcessId())
						.eq(ReGalleryPlatData::getGalleryOrderId, boaLocalDiff.getGalleryOrderId()));
		if(null != reGalleryPlatData){
			resultDetailEr.setOrderType(reGalleryPlatData.getOrderType());
			resultDetailEr.setOrderId(reGalleryPlatData.getOrderId());
			resultDetailEr.setSplitType(reGalleryPlatData.getSplitType());
			srcObject.set("srcPlatDataId",reGalleryPlatData.getPlatGalleryDataId());

		}
		resultDetailEr.setSrcGalleryData(JSONUtil.toJsonStr(srcObject));

		ReGalleryBillData reGalleryBillData = reGalleryBillDataService.getOne(
				Wrappers.<ReGalleryBillData>lambdaQuery()
						.eq(ReGalleryBillData::getNodeId, reProcessDtlLog.getNodeId())
						.eq(ReGalleryBillData::getGalleryOrderId, boaOuterDiff.getGalleryOrderId()));
		if(null != reGalleryBillData){
			trgtObject.set("trgtGalleryDataId",reGalleryBillData.getGalleryDataId());
		}
		resultDetailEr.setTrgtGalleryData(JSONUtil.toJsonStr(trgtObject));
		return resultDetailEr;
	}
	/**
	 * 保存本地差集数据至对账结果明细差错表
	 * @param boaLocalDiffList
	 * @param reProcessDtlLog
	 */
	private void saveBoaDiffListData(List<ReGalleryRsltDtl> boaLocalDiffList, ReProcessDtlLog reProcessDtlLog, String type) {
		if(boaLocalDiffList.size() == 0){
			return;
		}
		List<ReGalleryRsltDtlError> localBoaResultDetails2 = new ArrayList<>();
		List<ReGalleryPlatData> updateResultDetails = new ArrayList<>();
		int count = 0;
		for(ReGalleryRsltDtl obj : boaLocalDiffList){
			count ++;
			if(StringUtils.equals(obj.getReconStatus(), ReconStatusEnum.FAILD.getCode())){
				continue;
			}
			// 处理对账结果明细数据
			ReGalleryRsltDtlError boaResultDetail = buildBoaResultDetail(obj, reProcessDtlLog,type);
			if("S".equals(type)){
				ReGalleryPlatData reGalleryPlatData = new ReGalleryPlatData();
				reGalleryPlatData.setGalleryOrderId(obj.getGalleryOrderId());
				reGalleryPlatData.setReconStatus(ReconStatusEnum.FAILD.getCode());//03 对账失败
				updateResultDetails.add(reGalleryPlatData);
				log.error("reGalleryPlatData:",reGalleryPlatData);
			}
			localBoaResultDetails2.add(boaResultDetail);
			if(count == 500){
				// 批量新增
				reGalleryRsltDtlErrorService.saveBatch(localBoaResultDetails2);
				if(updateResultDetails.size()>0){
					reGalleryPlatDataMapper.updateBatchFaildByGalleryId(updateResultDetails);
					updateResultDetails.clear();
				}
				localBoaResultDetails2.clear();
				count = 0;
			}
		}
		if(count > 0){
			// 批量新增
			reGalleryRsltDtlErrorService.saveBatch(localBoaResultDetails2);
			if(updateResultDetails.size()>0){
				reGalleryPlatDataMapper.updateBatchFaildByGalleryId(updateResultDetails);
				updateResultDetails.clear();
			}
			localBoaResultDetails2.clear();
		}
	}

	private ReGalleryRsltDtlError buildBoaResultDetail(ReGalleryRsltDtl obj, ReProcessDtlLog reProcessDtlLog, String type){
		ReGalleryRsltDtlError resultDetailEr = new ReGalleryRsltDtlError();
		resultDetailEr.setGalleryDtlErrId(sequence.nextNo());
		resultDetailEr.setNodeId(reProcessDtlLog.getNodeId());
		resultDetailEr.setProcessId(reProcessDtlLog.getProcessId());
		resultDetailEr.setBillDate(reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		resultDetailEr.setReconDate(reProcessDtlLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		resultDetailEr.setGalleryId(reProcessDtlLog.getGalleryId());
		JSONObject object = new JSONObject();
		if("S".equals(type)){
			object.set("srcGalleryOrderId",obj.getGalleryOrderId());
			object.set("srcTrxAmt",obj.getTrxAmt());
			object.set("srcTrxStatus",obj.getTrxStatus());
			resultDetailEr.setMissType(ReconMissTypeEnum.PLAT_EXIST.getCode());
			// 查询boa_data_bills
			ReGalleryPlatData reGalleryPlatData = reGalleryPlatDataService.getOne(
					Wrappers.<ReGalleryPlatData>lambdaQuery()
							.eq(ReGalleryPlatData::getProcessId, reProcessDtlLog.getProcessId())
							.eq(ReGalleryPlatData::getGalleryOrderId, obj.getGalleryOrderId())
							.eq(ReGalleryPlatData::getIsGalleryRe, "Y"));
			if(null != reGalleryPlatData){
				resultDetailEr.setOrderType(reGalleryPlatData.getOrderType());
				resultDetailEr.setOrderId(reGalleryPlatData.getOrderId());
				resultDetailEr.setSplitType(reGalleryPlatData.getSplitType());
				object.set("srcPlatDataId",reGalleryPlatData.getPlatGalleryDataId());
			}
			resultDetailEr.setSrcGalleryData(JSONUtil.toJsonStr(object));
		}else{
			object.set("trgtGalleryOrderId",obj.getGalleryOrderId());
			object.set("trgtTrxAmt",obj.getTrxAmt());
			object.set("trgtTrxStatus",obj.getTrxStatus());
			resultDetailEr.setMissType(ReconMissTypeEnum.GALLERY_EXIST.getCode());
			ReGalleryBillData reGalleryBillData = reGalleryBillDataService.getOne(
					Wrappers.<ReGalleryBillData>lambdaQuery()
							.eq(ReGalleryBillData::getNodeId, reProcessDtlLog.getNodeId())
							.eq(ReGalleryBillData::getGalleryOrderId, obj.getGalleryOrderId()));
			if(null != reGalleryBillData){
				object.set("trgtGalleryDataId",reGalleryBillData.getGalleryDataId());
			}
			resultDetailEr.setTrgtGalleryData(JSONUtil.toJsonStr(object));
		}
		resultDetailEr.setReconStatus(ReconStatusEnum.FAILD.getCode());
		resultDetailEr.setHandlerStatus(ReconHandlerStatusEnum.WAIT.getCode());
		return resultDetailEr;
	}

}
