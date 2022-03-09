package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sun.org.apache.bcel.internal.generic.SWITCH;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.FileUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.oss.service.OssTemplate;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReGalleryBillData;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.entity.ReProcessLog;
import com.sunyard.woopay.service.channel.dto.request.StatementDownloadDto;
import com.sunyard.woopay.service.channel.dto.response.StatementDownloadResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.recon.service.ReGalleryBillDataService;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import com.sunyard.woopay.service.recon.service.ReProcessLogService;
import com.sunyard.woopay.service.recon.utils.FileCsvUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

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

	@Autowired
	private OssService ossService;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	private final ReProcessLogService reProcessLogService;
	private final ReProcessDtlLogService reProcessDtlLogService;
	private final ReGalleryBillDataService reGalleryBillDataService;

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
					newReProcessDtlLog.setReconDate(LocalDate.now());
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
			}catch (Exception e){
				//调消息中心通知
				/*MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
				messageNotifyRequestDto.setEventId("EventId_00003");
				EventParam eventParam = new EventParam();
				messageNotifyRequestDto.setEventParam(eventParam);
				//messageNotifyRequestDto.setEventContent(JSONUtil.toJsonStr(request));
				// 组装请求
				R resultMess = messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
				log.info("通知消息中心【商户退款结果】结果：{}",resultMess);
*/
				//更新对账明细表进度 执行状态：失败
				/*ReProcessDtlLog reProDtlLog = new ReProcessDtlLog();
				reProDtlLog.setProcessStatus(ReconProcessStatusEnum.EXEC_FAILD.getCode());
				reProDtlLog.setNodeId(reProcessDtlLog.getN);
				reProDtlLog.setProcessId(reProcessLog.getProcessId());
				reProcessDtlLogService.updateById(reProDtlLog);*/

				log.info("异常："+e.getMessage());
				//更新对账总进度 执行状态：失败
				ReProcessLog reProLog = new ReProcessLog();
				reProLog.setProcessStatus(ReconProcessStatusEnum.EXEC_FAILD.getCode());
				reProLog.setProcessId(reProcessLog.getProcessId());
				reProcessLogService.updateById(reProLog);
			}
		}

	}

	/**
	 * 下载中金对账文件
	 */
	public void downloadGalleryRecFile(ReProcessDtlLog reProcessDtlLog,String retryNum) throws Exception {

		//更新对账进度明细表 执行状态：执行中
		reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum,ReconProgressEnum.GALLERY_DOWNLOAD.getCode());

		//查询对账文件记录表，若已存在，则直接从文件服务器获取

		//调中金接口，下载通道对账文件 对账单下载
		StatementDownloadDto downloadDto = new StatementDownloadDto();
		log.info("调中金接口，下载通道对账文件入参:{}",downloadDto);
		downloadDto.setBillDate(reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		R<StatementDownloadResDto> result = cpcnServiceFeign.statementDownload(downloadDto);
		log.info("调中金接口，下载通道对账文件出参:{}",result);
		if(!result.isSuccess()){
			log.info("下载对账文件失败");
			throw new BusinessProcessFailException(ReconBizDealError.RE_DOWNLOAD_FILE_FAILD);
		}
		if(!"10".equals(result.getData().getStatus())){
			log.info("下载对账文件失败");
			throw new BusinessProcessFailException(ReconBizDealError.RE_DOWNLOAD_FILE_FAILD);
		}
		String fileContent = result.getData().getBillContent();
		//存文件到临时目录
		String filePath = System.getProperty("user.dir").replace("\\","/") + "/woopay-service/woopay-recon/woopay-recon-biz/src/main/resources/reconfile/";
		String fileName = downloadDto.getBillDate() + "_gallery.zip";
		getGalleryFile(filePath,fileName,Base64.getDecoder().decode(fileContent));
		//登记文件下载记录表

		//将文件上传至文件服务器
		boolean flag = ossService.upload(fileName, new File(filePath+fileName));
		if(!flag){
			throw new BusinessProcessFailException(ReconBizDealError.RE_UPLOAD_FILE_FAILD);
		}
		//保存文件上传记录

		//更新执行结果
		reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
	}

	/**
	 * 获取对账单文件
	 * @param filePath
	 * @param fileName
	 * @param fileContent
	 */
	public void getGalleryFile(String filePath, String fileName,byte[] fileContent){
		InputStream fis = null;
		FileOutputStream fos = null;
		try {
			fis = new ByteArrayInputStream(fileContent);
			//fis = IOUtils.toInputStream(plaintext,StandardCharsets.UTF_8);
			byte[] temp = new byte[1024];
			int b;
			fos = new FileOutputStream(new File(filePath+fileName));
			while ((b = fis.read(temp)) != -1) {
				fos.write(temp, 0, b);
				fos.flush();
			}
		}catch (Exception e){
			e.printStackTrace();
		} finally {
			try {
				if(fis!=null) fis.close();
				if(fos!=null) fos.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	//解压对账文件
	List<String> upZipDocFromPayOrgan(String zipFilePath,String outPutFilePath) {
		try {
			File zipFile = new File(zipFilePath);
			if (!zipFile.exists()) {
				return null;
			}
			List<String> fileList = new ArrayList<String>();
			ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFilePath), Charset.forName("UTF-8"));
			ZipEntry entry = null;
			File file = null;
			BufferedOutputStream bos = null;

			while ((entry = zis.getNextEntry()) != null && !entry.isDirectory()) {
				file = new File(outPutFilePath, entry.getName());
				if (!file.exists()) {
					(new File(file.getParent())).mkdirs();
				}
				bos = new BufferedOutputStream(new FileOutputStream(file));
				int n;
				byte[] bytes = new byte[1024];
				while ((n = zis.read(bytes)) != -1) {
					bos.write(bytes, 0, n);
				}
				bos.flush();
				fileList.add(file.getAbsolutePath());
				log.info("fileList:{}",fileList);
			}
			if (zis != null) {
				zis.close();
			}
			if (bos != null) {
				bos.close();
			}
			return fileList;

		}catch (Exception e){
			e.printStackTrace();
			return null;
		}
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
		String billDate = reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		//存文件的目录
		String filePath = System.getProperty("user.dir").replace("\\","/") + "/woopay-service/woopay-recon/woopay-recon-biz/src/main/resources/reconfile/";
		String fileName =  billDate + "_gallery.zip";
		//解压文件
		List<String> fileList = upZipDocFromPayOrgan(filePath+fileName,filePath);
		//数据解析入库
		for(String fileNm: fileList){
			try {
				BufferedReader br = new BufferedReader (new FileReader(fileNm));
				//使用循环来进行改进
				String line;
				List<List> dataLists = new ArrayList();
				List<List> fileDataLists = new ArrayList();
				//可以读取一整行数据。一直读，读到回车换行为止。
				//但是他不会读取回车换行符。
				if(fileNm.contains("_Item_"+billDate)){
					int i = 0;
					while((line = br.readLine()) != null){
						i = i+1;
						if(i<=3){
							continue;
						}
						log.info("line===={}", line);
						List<String> dataList = new ArrayList();
						String[] split = line.split(",");
						dataList.add(split[0].trim());             //交易时间
						dataList.add(split[1].trim());             //交易类型
						dataList.add(split[2].trim());             //产品类型
						dataList.add(split[3].trim());             //交易流水号
						dataList.add(split[4].trim());             //交易金额
						dataList.add(split[5].trim());             //交易状态
						dataList.add(split[6].trim());             //原交易流水号
						dataList.add(split[7].trim());             //结算标识
						dataList.add(split[8].trim());             //结算金额
						dataList.add(split[11].trim());            //支付平台应收服务费
						dataList.add(split[12].trim());            //支付平台应退服务费
						dataLists.add(dataList);
					}
					fileDataLists.add(dataLists);
				}
				//释放资源
				br.close();
				for (List<String> data : dataLists){
					ReGalleryBillData reGalleryBillData = new ReGalleryBillData();
					reGalleryBillData.setGalleryDataId(sequence.nextNo());
					reGalleryBillData.setNodeId(reProcessDtlLog.getNodeId());
					reGalleryBillData.setProcessId(reProcessDtlLog.getProcessId());
					reGalleryBillData.setGalleryOrderId(data.get(3));
					reGalleryBillData.setProductType(data.get(2));
					reGalleryBillData.setTxnType(data.get(1));
					reGalleryBillData.setRecvFeeAmt(new BigDecimal(NumberUtils.centToYuanAsString(data.get(11))));
					reGalleryBillData.setRefundFeeAmt(new BigDecimal(NumberUtils.centToYuanAsString(data.get(12))));
					reGalleryBillData.setSettleAmt(new BigDecimal(NumberUtils.centToYuanAsString(data.get(8))));
					reGalleryBillData.setSettleFlag(data.get(3));
					reGalleryBillData.setTxnAmt(new BigDecimal(NumberUtils.centToYuanAsString(data.get(4))));
					reGalleryBillData.setTxnDate(data.get(0));
					reGalleryBillDataService.save(reGalleryBillData);
				}
				//更新执行结果
				reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_SUCCESS.getCode());

			}catch (Exception e){
				e.printStackTrace();
				//throw new BusinessProcessFailException(,e.printStackTrace());
			}


		}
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
