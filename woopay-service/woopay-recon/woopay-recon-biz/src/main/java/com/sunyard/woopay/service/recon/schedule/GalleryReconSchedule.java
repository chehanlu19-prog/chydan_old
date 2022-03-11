package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.channel.dto.request.StatementDownloadDto;
import com.sunyard.woopay.service.channel.dto.response.StatementDownloadResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.manager.GalleryDataCompare;
import com.sunyard.woopay.service.recon.manager.GalleryDownloadRecFile;
import com.sunyard.woopay.service.recon.service.*;
import com.sunyard.woopay.service.recon.utils.FileUtil;
import com.sunyard.woopay.service.recon.utils.RedisUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/**
 * User: li.xiang
 * Date:2022/2/28 16:59
 * Description:通道对账服务
 */
@Slf4j
@Service
@AllArgsConstructor
public class GalleryReconSchedule {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired
	private GalleryDataCompare galleryDataCompare;

	@Autowired
	private GalleryDownloadRecFile galleryDownloadRecFile;

	private final ReProcessLogService reProcessLogService;
	private final ReProcessDtlLogService reProcessDtlLogService;

	/**
	 * 通道对账任务
	 */
	public void galleryReconTask(){
		//查询对账进度表 对账日期=今天 执行节点：01-数据同步 02-通道对账
		String reconDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));
		List<ReProcessLog> reProcessLogList =reProcessLogService.queryGalleryReconData(reconDate);
		if(reProcessLogList == null){
			log.info("无可通道对账的对账进度！");
		}
		for(ReProcessLog reProcessLog : reProcessLogList){
			try {
				//更新对账总进度 执行状态：执行中
				reProcessLog.setProcessNode(ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
				reProcessLog.setReconDate(LocalDate.now());
				boolean upFlag = reProcessLogService.updateExecStatus(reProcessLog,ReconProcessStatusEnum.EXECING.getCode());
				if(!upFlag){
					throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
				}
				//根据进度编号，查询对账进度明细表
				QueryWrapper queryWrapper = new QueryWrapper();
				queryWrapper.eq("process_id",reProcessLog.getProcessId());
				queryWrapper.eq("node_type",ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
				ReProcessDtlLog reProcessDtlLog = reProcessDtlLogService.getOne(queryWrapper);
				//如果不存在对账进度表，则生成对账进度表 执行状态：执行中
				if(reProcessDtlLog == null){
					//生成对账进度明细表
					reProcessDtlLog = saveReProcessLog(reProcessLog);
				}
				try {
					String retryNum = (Integer.parseInt(reProcessDtlLog.getRetryNum()) + 1) + "";
					//调通道对账单下载
					if((ReconProgressEnum.GALLERY_DOWNLOAD.getCode().equals(reProcessDtlLog.getProgress())
							&& (ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus()) || ReconProcessStatusEnum.EXEC_WAIT.getCode().equals(reProcessDtlLog.getStatus())))
							|| (ReconProgressEnum.GALLERY_PARSE.getCode().equals(reProcessDtlLog.getProgress())
							&& ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus()))){
						//下载对账文件
						galleryDownloadRecFile.downloadGalleryRecFile(reProcessDtlLog,retryNum);
						//调通道数据解析入库
						galleryDownloadRecFile.galleryDataRecord(reProcessDtlLog,null);
						//数据比对
						galleryDataCompare.dataCompare(reProcessDtlLog,null);
					}else if((ReconProgressEnum.GALLERY_DOWNLOAD.getCode().equals(reProcessDtlLog.getProgress())
							&& ReconProcessStatusEnum.EXEC_SUCCESS.getCode().equals(reProcessDtlLog.getStatus()))
							|| (ReconProgressEnum.GALLERY_PARSE.getCode().equals(reProcessDtlLog.getProgress())
							&& ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus()))){
						//调通道数据解析入库
						galleryDownloadRecFile.galleryDataRecord(reProcessDtlLog,retryNum);
						//数据比对
						galleryDataCompare.dataCompare(reProcessDtlLog,null);
					}else if(ReconProgressEnum.GALLERY_PARSE.getCode().equals(reProcessDtlLog.getProgress())
							&&ReconProcessStatusEnum.EXEC_SUCCESS.getCode().equals(reProcessDtlLog.getStatus())
							|| ((ReconProgressEnum.GALLERY_COMP.getCode().equals(reProcessDtlLog.getProgress())
							&& ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus())))){
						//数据比对
						galleryDataCompare.dataCompare(reProcessDtlLog,retryNum);
					}else if(ReconProgressEnum.GALLERY_COMP.getCode().equals(reProcessDtlLog.getProgress())
							&& ReconProcessStatusEnum.EXEC_SUCCESS.getCode().equals(reProcessDtlLog.getStatus())){
						//更新总进度表，执行成功
						boolean upLogFlag = reProcessLogService.updateExecStatus(reProcessLog,ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
						if(!upLogFlag){
							throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
						}
					}else{
						log.info("通道对账中，等待处理完成后再进行处理！");
					}
				}catch (Exception e){
					//更新对账明细表进度 执行状态：失败
					boolean dtlUpFlag =reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_FAILD.getCode());
					if(!dtlUpFlag){
						throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
					}
				}
			}catch (Exception e){
				log.error("通道对账异常失败！！！", e);
				//发送异常至消息中心
				MessageNotifyRequestDto messageNotifyRequestDto = sendExceToMessage();
				log.info("通知消息中心【异常通知】入参：{}",messageNotifyRequestDto);
				R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
				log.info("通知消息中心【异常通知】出参：{}",resultMess);
				//更新对账总进度 执行状态：失败
				reProcessLogService.updateExecStatus(reProcessLog,ReconProcessStatusEnum.EXEC_FAILD.getCode());
			}
		}

	}

	/**
	 * 发送异常至消息中心dto
	 * @return
	 */
	public MessageNotifyRequestDto sendExceToMessage(){
		//调消息中心通知
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId("EventId_00003");
		EventParam eventParam = new EventParam();
		eventParam.setEventType("2");//1-常规通知  2-异常通知（当为异常通知时必输2）
		Map<String,Object> map = new HashMap();
		map.put("1","2");
		eventParam.setTemplateParam(map);
		messageNotifyRequestDto.setEventParam(eventParam);
		JSONObject jsonStr = new JSONObject();
		jsonStr.set("errorType","00");//
		jsonStr.set("errorCode","4");
		jsonStr.set("errorMsg","4");
		messageNotifyRequestDto.setEventContent(JSONUtil.toJsonStr(jsonStr));
		return messageNotifyRequestDto;
	}
	/**
	 * 对账进度明细表dto
	 * @param reProcessLog
	 * @return
	 */
	public ReProcessDtlLog saveReProcessLog(ReProcessLog reProcessLog){
		ReProcessDtlLog newReProcessDtlLog = new ReProcessDtlLog();
		newReProcessDtlLog.setNodeId(sequence.nextNo());
		newReProcessDtlLog.setProcessId(reProcessLog.getProcessId());
		newReProcessDtlLog.setNodeType(ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
		newReProcessDtlLog.setBillDate(reProcessLog.getBillDate());
		newReProcessDtlLog.setReconDate(LocalDate.now());
		newReProcessDtlLog.setStartTime(LocalDateTime.now());
		newReProcessDtlLog.setRetryNum("0");
		newReProcessDtlLog.setProgress(ReconProgressEnum.GALLERY_DOWNLOAD.getCode());
		newReProcessDtlLog.setStatus(ReconProcessStatusEnum.EXEC_WAIT.getCode());
		if(!reProcessDtlLogService.save(newReProcessDtlLog)){
			throw new BusinessProcessFailException("","生成对账进度明细表失败！");
		}
		return newReProcessDtlLog;
	}


}
