package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sun.org.apache.bcel.internal.generic.SWITCH;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.oss.OssProperties;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.oss.service.OssTemplate;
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
import com.sunyard.woopay.service.recon.service.*;
import com.sunyard.woopay.service.recon.utils.FileCsvUtil;
import com.sunyard.woopay.service.recon.utils.RedisUtil;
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
	private RedisUtil redisUtil;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

	private final ReProcessLogService reProcessLogService;
	private final ReProcessDtlLogService reProcessDtlLogService;
	private final ReGalleryBillDataService reGalleryBillDataService;
	private final ReBillRecordLogService reBillRecordLogService;
	private final ReGalleryPlatDataService reGalleryPlatDataService;
	private final ReGalleryRsltDtlService reGalleryRsltDtlService;
	private final ReGalleryRsltDtlErrorService reGalleryRsltDtlErrorService;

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
				queryWrapper.eq("node_type",ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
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
					newReProcessDtlLog.setStatus(ReconProcessStatusEnum.EXEC_WAIT.getCode());
					reProcessDtlLogService.save(newReProcessDtlLog);
					reProcessDtlLog = newReProcessDtlLog;

				}
				try {
					String retryNum = (Integer.parseInt(reProcessDtlLog.getRetryNum()) + 1) + "";
					//调通道对账单下载
					if((ReconProgressEnum.GALLERY_DOWNLOAD.getCode().equals(reProcessDtlLog.getProgress())
							&& (ReconProcessStatusEnum.EXEC_FAILD.getCode().equals(reProcessDtlLog.getStatus()) || ReconProcessStatusEnum.EXEC_WAIT.getCode().equals(reProcessDtlLog.getStatus())))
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
				}catch (Exception e){
					//更新对账明细表进度 执行状态：失败
					ReProcessDtlLog reProDtlLog = new ReProcessDtlLog();
					reProDtlLog.setStatus(ReconProcessStatusEnum.EXEC_FAILD.getCode());
					reProDtlLog.setNodeId(reProcessDtlLog.getNodeId());
					reProDtlLog.setProcessId(reProcessLog.getProcessId());
					reProcessDtlLogService.updateById(reProDtlLog);
					throw new BusinessProcessFailException("","通道对账失败！");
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
				log.error("通道对账异常失败！！！", e);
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
		String billDate = reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));
		//存文件到临时目录
		String filePath = System.getProperty("user.dir").replace("\\","/") + "/woopay-service/woopay-recon/woopay-recon-biz/src/main/resources/reconfile/";
		String fileName = billDate + "_gallery.zip";
		//查询对账文件记录表，若已存在，则直接从文件服务器获取
		/*QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("DATE_FORMAT(BILL_DATE,'%Y%m%d')",billDate);
		queryWrapper.eq("bill_type","03");//03-上传中金对账单文件
		ReBillRecordLog recordLog =reBillRecordLogService.getOne(queryWrapper);
		if(recordLog !=null){
			InputStream fis = null;
			FileOutputStream fos = null;
			try {
				fis = ossService.loadStream(fileName);
				byte[] temp = new byte[1024];
				int b;
				fos = new FileOutputStream(new File(filePath+fileName));
				while ((b = fis.read(temp)) != -1) {
					fos.write(temp, 0, b);
					fos.flush();
				}
			}catch (Exception e){
				e.printStackTrace();
				log.info("存文件失败:{}",e);
			} finally {
				try {
					if(fis!=null) fis.close();
					if(fos!=null) fos.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}else{*/
			//调中金接口，下载通道对账文件 对账单下载
			StatementDownloadDto downloadDto = new StatementDownloadDto();
			log.info("调中金接口，下载通道对账文件入参:{}",downloadDto);
			downloadDto.setBillDate(billDate);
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
			//存放在本地目录
			getGalleryFile(filePath,fileName,Base64.getDecoder().decode(fileContent));
			//登记文件下载记录表
			ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
			reBillRecordLog.setBillDate(reProcessDtlLog.getBillDate());
			reBillRecordLog.setRecorddate(LocalDate.now());
			reBillRecordLog.setBillType("01");//01-下载中金对账单文件 02-下载商户对账单文件 03-上传中金对账单文件
			reBillRecordLog.setHandlerCode(result.getData().getResponseCode());
			reBillRecordLog.setHandlerMsg(result.getData().getResponseMessage());
			reBillRecordLog.setFileType("01");//01-日账单 02-月账单
			reBillRecordLog.setBillFileId(fileName);
			reBillRecordLog.setBillFileName(fileName);
			reBillRecordLog.setStatus("01");//01 成功 02 失败
			reBillRecordLogService.save(reBillRecordLog);
			//将文件上传至文件服务器
			boolean flag = ossService.upload(fileName, new File(filePath+fileName));
			if(!flag){
				throw new BusinessProcessFailException(ReconBizDealError.RE_UPLOAD_FILE_FAILD);
			}
			//登记文件上传记录
			ReBillRecordLog upRecordLog = new ReBillRecordLog();
			upRecordLog.setBillDate(reProcessDtlLog.getBillDate());
			upRecordLog.setRecorddate(LocalDate.now());
			upRecordLog.setBillType("03");//01-下载中金对账单文件 02-下载商户对账单文件 03-上传中金对账单文件
			upRecordLog.setFileType("01");//01-日账单 02-月账单
			upRecordLog.setBillFileId(fileName);
			upRecordLog.setBillFileName(fileName);
			upRecordLog.setStatus("01");//01 成功 02 失败
			reBillRecordLogService.save(upRecordLog);
		//}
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
			log.info("解压中金通道对账文件异常："+e);
			return null;
		}
	}

	/**
	 * 中金通道数据解析入库
	 * @param reProcessDtlLog
	 * @param retryNum
	 */
	public void galleryDataRecord(ReProcessDtlLog reProcessDtlLog,String retryNum)throws Exception {
		//更新对账进度明细表 执行状态：执行中
		reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum,ReconProgressEnum.GALLERY_PARSE.getCode());
		String billDate = reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		//若数据库已存在该对账日期的数据，则先删除数据
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("node_id",reProcessDtlLog.getNodeId());
		List<ReGalleryBillData> rebillDataList = reGalleryBillDataService.list(queryWrapper);
		if(rebillDataList != null){
			reGalleryBillDataService.remove(queryWrapper);
		}
		//存文件的目录
		String filePath = System.getProperty("user.dir").replace("\\","/") + "/woopay-service/woopay-recon/woopay-recon-biz/src/main/resources/reconfile/";
		String fileName =  billDate + "_gallery.zip";
		//解压文件
		List<String> fileList = upZipDocFromPayOrgan(filePath+fileName,filePath);
		//数据解析入库
		for(String fileNm: fileList){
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
				//批量存数据到数据库
				List<ReGalleryBillData> billDataList = new ArrayList<>();
				for (List<String> data : dataLists){
					ReGalleryBillData reGalleryBillData = new ReGalleryBillData();
					reGalleryBillData.setGalleryDataId(sequence.nextNo());
					reGalleryBillData.setNodeId(reProcessDtlLog.getNodeId());
					reGalleryBillData.setProcessId(reProcessDtlLog.getProcessId());
					reGalleryBillData.setBillDate(reProcessDtlLog.getBillDate());
					reGalleryBillData.setGalleryOrderId(data.get(3));
					reGalleryBillData.setProductType(data.get(2));
					reGalleryBillData.setTxnType(data.get(1));
					String txnStatus = null;
					if("30".equals(data.get(5))){
						txnStatus = "3";
					}else if("40".equals(data.get(5))){
						txnStatus = "4";
					}else if("20".equals(data.get(5))){
						txnStatus = "2";
					}else{
						txnStatus = data.get(5);
					}
					reGalleryBillData.setTxnStatus(txnStatus);
					reGalleryBillData.setRecvFeeAmt(new BigDecimal(NumberUtils.centToYuanAsString(data.get(9))));
					reGalleryBillData.setRefundFeeAmt(new BigDecimal(NumberUtils.centToYuanAsString(data.get(10))));
					reGalleryBillData.setSettleAmt(new BigDecimal(NumberUtils.centToYuanAsString(data.get(8))));
					reGalleryBillData.setSettleFlag(data.get(3));
					reGalleryBillData.setTxnAmt(new BigDecimal(NumberUtils.centToYuanAsString(data.get(4))));
					reGalleryBillData.setTxnDate(data.get(0));
					billDataList.add(reGalleryBillData);
				}
				reGalleryBillDataService.saveBatch(billDataList);
				//更新执行结果
				reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
			}
	}

	/**
	 * 通道数据比对
	 */
	public void dataCompare(ReProcessDtlLog reProcessDtlLog,String retryNum)throws Exception {
		//更新对账进度明细表 执行状态：执行中
		reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum,ReconProgressEnum.GALLERY_COMP.getCode());

		//若该进度编号（等同账单日期）已产生对账明细，则先删除通道对账明细，通道对账明细差错表数据
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("node_id",reProcessDtlLog.getNodeId());
		List<ReGalleryBillData> dtlDataList = reGalleryRsltDtlService.list(queryWrapper);
		List<ReGalleryBillData> dtlErrorDataList = reGalleryRsltDtlErrorService.list(queryWrapper);
		if(dtlDataList != null){
			reGalleryRsltDtlService.remove(queryWrapper);
		}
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

			//更新对账进度明细表，执行结果：执行成功
			reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
			//更新更新对账总进度，执行结果:执行成功
			ReProcessLog reProLog = new ReProcessLog();
			reProLog.setProcessStatus(ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
			reProLog.setProcessId(reProcessDtlLog.getProcessId());
			reProcessLogService.updateById(reProLog);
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
		List<ReGalleryRsltDtl> galleryResultDetails = new ArrayList<>();
		// 取出redis比对交集数据
		Set<String> galleryUnionSet = redisUtil.smembers(unionSet);
		for(String str : galleryUnionSet){
			count ++;
			// 解析存放的比对数据
			String values[] = str.split(",");
			String galleryOrderId = values[0];
			// 查询账单数据
			ReGalleryPlatData reGalleryPlatData = reGalleryPlatDataService.getOne(
					Wrappers.<ReGalleryPlatData>lambdaQuery()
							.eq(ReGalleryPlatData::getGalleryOrderId, galleryOrderId).eq(ReGalleryPlatData::getProcessId, reProcessDtlLog.getProcessId()));
			// 组装对账结果明细数据
			ReGalleryRsltDtl reGalleryRsltDtl = buildGalleryResultDetail(reGalleryPlatData,reProcessDtlLog);
			galleryResultDetails.add(reGalleryRsltDtl);
			// 批量处理对账结果明细数据
			if(count >= 500){
				reGalleryRsltDtlService.saveBatch(galleryResultDetails);
				galleryResultDetails.clear();
			}
		}
		if(count > 0){
			reGalleryRsltDtlService.saveBatch(galleryResultDetails);
			galleryResultDetails.clear();
		}
	}

	public ReGalleryRsltDtl buildGalleryResultDetail(ReGalleryPlatData reGalleryPlatData,ReProcessDtlLog reProcessDtlLog){
		ReGalleryRsltDtl rsltDtl = new ReGalleryRsltDtl();
		BeanUtils.copyProperties(reGalleryPlatData,rsltDtl);
		rsltDtl.setGalleryDtlId(sequence.nextNo());
		rsltDtl.setPlatLogId(reGalleryPlatData.getPlatGalleryDataId());
		rsltDtl.setTrxAmt(reGalleryPlatData.getPayAmt());
		rsltDtl.setNodeId(reProcessDtlLog.getNodeId());
		rsltDtl.setReconStatus("02");
		return rsltDtl;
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
		// 遍历本地数据、外部数据差集集合，找出单边账、金额不等、状态不一等数据
		for(ReGalleryRsltDtl boaLocalDiff : galleryLocalDiffList){
			count++;
			for(ReGalleryRsltDtl boaOuterDiff : galleryOuterDiffList){
				// 判断是否为同一笔订单交易（GalleryOrderId）
				if(StringUtils.equals(boaLocalDiff.getGalleryOrderId(), boaOuterDiff.getGalleryOrderId())
						&& StringUtils.equals(boaLocalDiff.getProcessId(), boaOuterDiff.getProcessId())){
					// 通过交易状态、金额，来判断为啥匹配不上，正常情况下只有这两种可能
					ReGalleryRsltDtlError boaResultDetail = handlerCompareSet(boaOuterDiff, boaLocalDiff, reProcessDtlLog);
					galleryResultDetailsEr.add(boaResultDetail);
					// 设置移除标识，不再重复记录到对账结果明细数据表中
					boaOuterDiff.setReconStatus("03");
					boaLocalDiff.setReconStatus("03");
				}
			}
			if(count == 500){
				// 批量新增
				reGalleryRsltDtlErrorService.saveBatch(galleryResultDetailsEr);
				galleryResultDetailsEr.clear();
			}
		}
		if(count > 0){
			// 批量新增
			reGalleryRsltDtlErrorService.saveBatch(galleryResultDetailsEr);
			galleryResultDetailsEr.clear();
		}
		// 保存本地差集数据至对账结果明细
		saveBoaDiffListData(galleryLocalDiffList, reProcessDtlLog,"S");
		// 保存账单差集数据至对账结果明细
		saveBoaDiffListData(galleryOuterDiffList, reProcessDtlLog,"T");
	}

	private List<ReGalleryRsltDtl> convertGalleryDiffSet(String diffSet,ReProcessDtlLog reProcessDtlLog){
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
		srcObject.set("galleryOrderId",boaLocalDiff.getGalleryOrderId());
		srcObject.set("trxAmt",boaLocalDiff.getTrxAmt());
		srcObject.set("trxStatus",boaLocalDiff.getTrxStatus());
		resultDetailEr.setSrcGalleryData(JSONUtil.toJsonStr(srcObject));
		JSONObject trgtObject = new JSONObject();
		trgtObject.set("galleryOrderId",boaOuterDiff.getGalleryOrderId());
		trgtObject.set("trxAmt",boaOuterDiff.getTrxAmt());
		trgtObject.set("trxStatus",boaOuterDiff.getTrxStatus());
		resultDetailEr.setTrgtGalleryData(JSONUtil.toJsonStr(trgtObject));
		resultDetailEr.setBillDate(reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		resultDetailEr.setReconDate(reProcessDtlLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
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
		}
		return resultDetailEr;
	}
	/**
	 * 保存本地差集数据至对账结果明细差错表
	 * @param boaLocalDiffList
	 * @param reProcessDtlLog
	 */
	private void saveBoaDiffListData(List<ReGalleryRsltDtl> boaLocalDiffList, ReProcessDtlLog reProcessDtlLog,String type) {
		if(boaLocalDiffList.size() == 0){
			return;
		}
		List<ReGalleryRsltDtlError> localBoaResultDetails2 = new ArrayList<>();
		int count = 0;
		for(ReGalleryRsltDtl obj : boaLocalDiffList){
			count ++;
			if(StringUtils.equals(obj.getReconStatus(), "03")){
				continue;
			}
			// 处理对账结果明细数据
			ReGalleryRsltDtlError boaResultDetail = buildBoaResultDetail(obj, reProcessDtlLog,type);
			localBoaResultDetails2.add(boaResultDetail);
			if(count == 500){
				// 批量新增
				reGalleryRsltDtlErrorService.saveBatch(localBoaResultDetails2);
				localBoaResultDetails2.clear();
			}
		}
		if(count > 0){
			// 批量新增
			reGalleryRsltDtlErrorService.saveBatch(localBoaResultDetails2);
			localBoaResultDetails2.clear();
		}
	}

	private ReGalleryRsltDtlError buildBoaResultDetail(ReGalleryRsltDtl obj, ReProcessDtlLog reProcessDtlLog,String type){
		ReGalleryRsltDtlError resultDetailEr = new ReGalleryRsltDtlError();
		resultDetailEr.setGalleryDtlErrId(sequence.nextNo());
		resultDetailEr.setNodeId(reProcessDtlLog.getNodeId());
		resultDetailEr.setProcessId(reProcessDtlLog.getProcessId());
		resultDetailEr.setBillDate(reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		resultDetailEr.setReconDate(reProcessDtlLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		JSONObject object = new JSONObject();
		object.set("galleryOrderId",obj.getGalleryOrderId());
		object.set("trxAmt",obj.getTrxAmt());
		object.set("trxStatus",obj.getTrxStatus());
		log.info("type=====:{}",type);
		if("S".equals(type)){
			resultDetailEr.setSrcGalleryData(JSONUtil.toJsonStr(object));
			resultDetailEr.setMissType("00");
			// 查询boa_data_bills
			ReGalleryPlatData reGalleryPlatData = reGalleryPlatDataService.getOne(
					Wrappers.<ReGalleryPlatData>lambdaQuery()
							.eq(ReGalleryPlatData::getProcessId, reProcessDtlLog.getProcessId())
							.eq(ReGalleryPlatData::getGalleryOrderId, obj.getGalleryOrderId()));
			if(null != reGalleryPlatData){
				resultDetailEr.setOrderType(reGalleryPlatData.getOrderType());
				resultDetailEr.setOrderId(reGalleryPlatData.getOrderId());
				resultDetailEr.setSplitType(reGalleryPlatData.getSplitType());
			}
		}else{
			resultDetailEr.setTrgtGalleryData(JSONUtil.toJsonStr(object));
			resultDetailEr.setMissType("01");
		}
		resultDetailEr.setReconStatus("03");
		resultDetailEr.setHandlerStatus("00");

		return resultDetailEr;
	}
}
