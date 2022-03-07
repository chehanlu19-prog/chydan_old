package com.sunyard.woopay.service.recon.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sun.org.apache.bcel.internal.generic.SWITCH;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssTemplate;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.service.channel.dto.request.StatementDownloadDto;
import com.sunyard.woopay.service.channel.dto.response.StatementDownloadResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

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
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	private final OssProperties ossProperties;

	private final OssTemplate minioTemplate;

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
			//更新对账总进度 执行状态：执行中
			reProcessLog.setProcessNode(ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
			reProcessLog.setReconDate(LocalDateTime.now());
			reProcessLog.setProcessStatus(ReconProcessStatusEnum.EXECING.getCode());
			reProcessLogService.updateById(reProcessLog);

			//根据进度编号，查询对账进度明细表
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("process_id",reProcessLog.getProcessId());
			ReProcessDtlLog reProcessDtlLog = reProcessDtlLogService.getOne(queryWrapper);

			//如果不存在对账进度表，则生成对账进度表 执行状态：执行中
			if(reProcessDtlLog == null){
				ReProcessDtlLog newReProcessDtlLog = new ReProcessDtlLog();
				newReProcessDtlLog.setNodeId(sequence.nextNo());
				newReProcessDtlLog.setProcessId(reProcessLog.getProcessId());
				newReProcessDtlLog.setNodeType(ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
				newReProcessDtlLog.setBillDate(reProcessLog.getBillDate());
				newReProcessDtlLog.setReconDate(LocalDateTime.now());
				newReProcessDtlLog.setStartTime(LocalDateTime.now());
				newReProcessDtlLog.setRetryNum("0");
				newReProcessDtlLog.setProgress(ReconProgressEnum.GALLERY_DOWNLOAD.getCode());
				newReProcessDtlLog.setStatus(ReconProcessStatusEnum.EXECING.getCode());
				reProcessDtlLogService.save(newReProcessDtlLog);
				reProcessDtlLog = newReProcessDtlLog;
				//调通道对账单下载
				downloadGalleryRecFile(reProcessDtlLog,null);
				//调通道数据解析入库
				galleryDataRecord(reProcessDtlLog,null);
				//数据比对
				dataCompare(reProcessDtlLog,null);
			}else{
				String retryNum = (Integer.parseInt(reProcessDtlLog.getRetryNum()) + 1) + "";
				//调通道对账单下载
				if((ReconProgressEnum.GALLERY_DOWNLOAD.getCode().equals(reProcessDtlLog.getProgress())
				&& ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus()))
				|| (ReconProgressEnum.GALLERY_PARSE.getCode().equals(reProcessDtlLog.getProgress())
						&& ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus()))){
					//下载对账文件
					downloadGalleryRecFile(reProcessDtlLog,retryNum);
					//调通道数据解析入库
					galleryDataRecord(reProcessDtlLog,null);
					//数据比对
					dataCompare(reProcessDtlLog,null);
				}else if((ReconProgressEnum.GALLERY_DOWNLOAD.getCode().equals(reProcessDtlLog.getProgress())
				&& ReconProcessStatusEnum.EXEC_SUCCESS.getCode().equals(reProcessDtlLog.getStatus()))
				|| (ReconProgressEnum.GALLERY_PARSE.getCode().equals(reProcessDtlLog.getProgress())
						&& ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus()))){
					//调通道数据解析入库
					galleryDataRecord(reProcessDtlLog,retryNum);
					//数据比对
					dataCompare(reProcessDtlLog,null);
				}else if(ReconProgressEnum.GALLERY_PARSE.getCode().equals(reProcessDtlLog.getProgress())
						&&ReconProcessStatusEnum.EXEC_SUCCESS.getCode().equals(reProcessDtlLog.getStatus())
				|| ((ReconProgressEnum.GALLERY_COMP.getCode().equals(reProcessDtlLog.getProgress())
						&& ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus())))){
					//数据比对
					dataCompare(reProcessDtlLog,retryNum);
				}else if(ReconProgressEnum.GALLERY_COMP.getCode().equals(reProcessDtlLog.getProgress())
						&& ReconProcessStatusEnum.EXEC_SUCCESS.getCode().equals(reProcessDtlLog.getStatus())){
					//更新总进度表，执行成功
				}


			}
		}



	}

	/**
	 * 下载中金对账文件
	 */
	public boolean downloadGalleryRecFile(ReProcessDtlLog reProcessDtlLog,String retryNum){

		//更新对账进度明细表 执行状态：执行中
		reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum,ReconProgressEnum.GALLERY_DOWNLOAD.getCode());

		//调中金接口，下载通道对账文件 对账单下载
		StatementDownloadDto downloadDto = new StatementDownloadDto();
		downloadDto.setBillDate(reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		R<StatementDownloadResDto> result = cpcnServiceFeign.statementDownload(downloadDto);
		if(!result.isSuccess()){
			log.info("下载对账文件失败");
			return false;
		}
		if(!"10".equals(result.getData().getStatus())){
			log.info("下载对账文件失败");
			return false;
		}
		String fileContent = result.getData().getBillContent();
		log.info("fileContent:{}",fileContent);
		String plaintext = new String(Base64.getDecoder().decode(fileContent));
		log.info("plaintext:{}",plaintext);
		//登记文件下载记录表

		String fileName = downloadDto.getBillDate() + "_gallery.zip";
		//将数据存放在临时目录
		/*if(!string2File(fileContent,"src/main/resources/reconfile/"+fileName)){
			log.info("中金 对账数据生成文件失败");
			return false;
		} */
		if(!string2File(fileContent,"C:/woopay/sunyardDoc/woopay/"+fileName)){
			log.info("中金 对账数据生成文件失败");
			return false;
		}
		//将文件上传至文件服务器
		//minioTemplate.putObject(ossProperties.getBucketName(), fileName, fileContent.getInputStream());

		//更新执行结果
		reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
		return true;

	}

	/**
	 * 字符转文件
	 * @param res
	 * @param filePath
	 * @return
	 */
	boolean string2File(String res, String filePath) {
		boolean flag = true;
		BufferedReader bufferedReader = null;
		BufferedWriter bufferedWriter = null;
		try {
			File distFile = new File(filePath);
			if (!distFile.getParentFile().exists()) distFile.getParentFile().mkdirs();
			bufferedReader = new BufferedReader(new StringReader(res));
			bufferedWriter = new BufferedWriter(new FileWriter(distFile));
			char[] buf = new char[1024];         //字符缓冲区
			int len;
			while ((len = bufferedReader.read(buf)) != -1) {
				bufferedWriter.write(buf, 0, len);
			}
			bufferedWriter.flush();
			bufferedReader.close();
			bufferedWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
			flag = false;
			return flag;
		} finally {
			if (bufferedReader != null) {
				try {
					bufferedReader.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return flag;
	}

	/**
	 * 文件转字符
	 * @param file
	 * @param encoding
	 * @return
	 */
	String file2String(File file, String encoding) {
		InputStreamReader reader = null;
		StringWriter writer = new StringWriter();
		try {
			if (encoding == null || "".equals(encoding.trim())) {
				reader = new InputStreamReader(new FileInputStream(file), encoding);
			} else {
				reader = new InputStreamReader(new FileInputStream(file));
			}
			//将输入流写入输出流
			char[] buffer = new char[1024];
			int n = 0;
			while (-1 != (n = reader.read(buffer))) {
				writer.write(buffer, 0, n);
			}
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			if (reader != null)
				try {
					reader.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
		}
		//返回转换结果
		if (writer != null)
			return writer.toString();
		else return null;
	}
	/**
	 * 通道数据解析入库
	 */
	public void galleryDataRecord(ReProcessDtlLog reProcessDtlLog,String retryNum){
		//更新对账进度明细表 执行状态：执行中
		reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum,ReconProgressEnum.GALLERY_PARSE.getCode());
		//数据解析入库

		//更新执行结果
		reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_SUCCESS.getCode());

	}

	/**
	 * 通道数据比对
	 */
	public void dataCompare(ReProcessDtlLog reProcessDtlLog,String retryNum){
		//更新对账进度明细表 执行状态：执行中
		reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum,ReconProgressEnum.GALLERY_COMP.getCode());

		//数据比对

		//更新执行结果
		reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_SUCCESS.getCode());

	}


}
