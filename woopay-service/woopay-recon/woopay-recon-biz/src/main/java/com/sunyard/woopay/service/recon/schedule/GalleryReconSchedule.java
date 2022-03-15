package com.sunyard.woopay.service.recon.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.data.entity.ReTaskErrorLog;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.recon.manager.GalleryDataCompare;
import com.sunyard.woopay.service.recon.manager.GalleryDownloadRecFile;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import com.sunyard.woopay.service.recon.service.ReTaskErrorLogService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * User: li.xiang
 * Date:2022/2/28 16:59
 * Description:通道对账定时任务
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
	private final ReTaskErrorLogService reTaskErrorLogService;

	/**
	 * 通道对账任务
	 */
	@XxlJob("galleryReconTask")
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
						ReProcessLog reProLog = new ReProcessLog();
						reProLog.setProcessId(reProcessDtlLog.getProcessId());
						reProLog.setProcessNode(ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
						boolean upLogFlag = reProcessLogService.updateExecStatus(reProLog,ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
						if(!upLogFlag){
							throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
						}
					}else{
						log.info("通道对账中，等待处理完成后再进行处理！");
					}
				}catch (Exception e){
					//更新对账明细表进度 执行状态：失败
					boolean flag = reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_FAILD.getCode());
					if(!flag){
						log.error("更新对账明细表进度 执行状态为失败时失败");
					}
					throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
				}
			}catch (Exception e){
				log.error("通道对账异常失败！！！", e);
				String errorCode = null;
				String errorMsg = null;
				if (e instanceof BusinessProcessFailException) {
					errorCode =((BusinessProcessFailException) e).getErrCode();
					errorMsg = ((BusinessProcessFailException) e).getMessage();
				}else{
					errorCode ="RE_GALLERY_FAILD";
					errorMsg = e.getMessage();
				}
				//更新对账总进度 执行状态：失败
				reProcessLogService.updateExecStatus(reProcessLog,ReconProcessStatusEnum.EXEC_FAILD.getCode());
				//发送异常至消息中心
				MessageNotifyRequestDto messageNotifyRequestDto = sendExceToMessage(reProcessLog,errorCode,errorMsg);
				log.info("通知消息中心【异常通知】入参：{}",messageNotifyRequestDto);
				R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
				log.info("通知消息中心【异常通知】出参：{}",resultMess);
			}
		}

	}

	/**
	 * 发送异常至消息中心dto
	 * @return
	 */
	public MessageNotifyRequestDto sendExceToMessage(ReProcessLog reProcessLog,String errorCode,String errorMsg){

		ReTaskErrorLog reTaskErrorLog = new ReTaskErrorLog();
		reTaskErrorLog.setErrorId(sequence.nextNo());
		reTaskErrorLog.setProcessId(reProcessLog.getProcessId());
		reTaskErrorLog.setReconScenes("01");
		reTaskErrorLog.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		reTaskErrorLog.setErrorMsg(errorMsg);
		reTaskErrorLog.setExcpType("");
		if(!reTaskErrorLogService.save(reTaskErrorLog)){
			log.error("新增对账任务执行异常记录表失败！！！");
		}

		//调消息中心通知
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		messageNotifyRequestDto.setEventId("EventId_00003");
		EventParam eventParam = new EventParam();
		eventParam.setEventType("2");//1-常规通知  2-异常通知（当为异常通知时必输2）
		Map<String,Object> map = new HashMap();
		map.put("errorCode",errorCode);
		map.put("errorMsg",errorMsg);
		eventParam.setTemplateParam(map);
		messageNotifyRequestDto.setEventParam(eventParam);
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
			throw new BusinessProcessFailException(ReconBizDealError.RE_SAVE_FAILD);
		}
		return newReProcessDtlLog;
	}


}
