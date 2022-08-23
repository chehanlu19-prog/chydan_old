package com.sunyard.woopay.service.recon.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.kuye.chydan.service.core.dto.resp.CoreAcqGalleryInfoResDto;
import com.kuye.chydan.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.ReconGalleryTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.service.recon.manager.GalleryDataCompare;
import com.sunyard.woopay.service.recon.manager.GalleryDownloadRecFile;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * User: li.xiang
 * Date:2022/2/28 16:59
 * Description:通道对账定时任务
 */
@Slf4j
@Service
public class GalleryReconSchedule {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private ChydanCoreFeign coreFeign;

	@Autowired
	private GalleryDownloadRecFile galleryDownloadRecFile;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private GalleryDataCompare galleryDataCompare;

	/**
	 * 通道对账任务
	 */
	@XxlJob("galleryReconTask")
	public void galleryReconTask(){
		//查询对账进度表 对账日期=今天 执行节点：01-数据同步 02-通道对账
		//String reconDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));

		String reconDate = null;
		if(StringUtils.isNotEmpty(XxlJobHelper.getJobParam())){
			log.info("通道对账任务，执行参数：{}", XxlJobHelper.getJobParam());
			reconDate = XxlJobHelper.getJobParam();
			reconDate = reconDate.replace("-","");
		} else {
			// 默认对账执行日期为当日
			reconDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));
		}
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
				//调核心接口查询有那些通道编号
				R<List<CoreAcqGalleryInfoResDto>> result = coreFeign.queryGalleryInfos(SecurityConstants.FROM_IN);
				if(!result.isSuccess()){
					throw new BusinessProcessFailException(ReconBizDealError.RE_ORDER_RECON_QUERY_DATA_FAILD);
				}
				List<CoreAcqGalleryInfoResDto> list = result.getData();
				for(CoreAcqGalleryInfoResDto coreAcqGalleryInfo : list){
					//根据进度编号，查询对账进度明细表  1
					QueryWrapper queryWrapper = new QueryWrapper();
					queryWrapper.eq("process_id",reProcessLog.getProcessId());
					queryWrapper.eq("node_type",ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
					queryWrapper.eq("gallery_id",coreAcqGalleryInfo.getGalleryId());
					ReProcessDtlLog reProcessDtlLog = reProcessDtlLogService.getOne(queryWrapper);
					//如果不存在对账进度表，则生成对账进度表 执行状态：执行中
					if(reProcessDtlLog == null){
						//生成对账进度明细表
						reProcessDtlLog = saveReProcessLog(reProcessLog,coreAcqGalleryInfo.getGalleryId());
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
						log.error("通道对账异常失败！！！", e);
						//更新对账明细表进度 执行状态：失败
						boolean flag = reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_FAILD.getCode(),e.getMessage());
						if(!flag){
							log.error("更新对账明细表进度 执行状态为失败时失败");
						}
						throw new BusinessProcessFailException("",e.getMessage());
					}

				}

			}catch (Exception e){
				log.error("通道对账总流程异常失败！！！", e);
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
				//登记异常差错记录表
				sendMessageNotify.saveExceLog(reProcessLog,errorCode,errorMsg);
				//发送异常至消息中心
				MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
				messageNotifyDto.setEventId("EventId_00012");
				messageNotifyDto.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
				messageNotifyDto.setReconDate(reProcessLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
				messageNotifyDto.setReconNode(ReconProcessNodeEnum.GALLERY_CICC_RECON.getMsg());
				sendMessageNotify.sendExceToMessage(messageNotifyDto);
				//设置定时任务执行失败，进行重试
				XxlJobHelper.handleFail("通道对账执行失败......");
			}
		}

	}


	/**
	 * 对账进度明细表dto
	 * @param reProcessLog
	 * @return
	 */
	public ReProcessDtlLog saveReProcessLog(ReProcessLog reProcessLog,String galleryId){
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
		newReProcessDtlLog.setGalleryId(galleryId);
		newReProcessDtlLog.setGalleryType(ReconGalleryTypeEnum.CICCPAY.getCode());
		if(!reProcessDtlLogService.save(newReProcessDtlLog)){
			throw new BusinessProcessFailException(ReconBizDealError.RE_SAVE_FAILD);
		}
		return newReProcessDtlLog;
	}


}
