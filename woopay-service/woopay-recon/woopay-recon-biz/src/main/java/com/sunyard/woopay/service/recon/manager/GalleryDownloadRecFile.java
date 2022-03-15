package com.sunyard.woopay.service.recon.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReBillRecordLog;
import com.sunyard.woopay.data.entity.ReGalleryBillData;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.service.channel.dto.request.StatementDownloadDto;
import com.sunyard.woopay.service.channel.dto.response.StatementDownloadResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.recon.service.ReBillRecordLogService;
import com.sunyard.woopay.service.recon.service.ReGalleryBillDataService;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import com.sunyard.woopay.service.recon.utils.FileUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Description:通道对账文件下载解析
 * User: li.xiang
 * Date:2022/3/11 13:37
 */
@Slf4j
@Service
@AllArgsConstructor
public class GalleryDownloadRecFile {

	@Autowired(required=false)
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private OssService ossService;

	@Autowired
	private FileUtil fileUtil;

/*
	@Value("${envir}")
	private String envir;
*/

	private final ReProcessDtlLogService reProcessDtlLogService;
	private final ReGalleryBillDataService reGalleryBillDataService;
	private final ReBillRecordLogService reBillRecordLogService;

	/**
	 * 下载通道对账文件
	 * @param reProcessDtlLog
	 * @param retryNum
	 * @throws Exception
	 */
	public void downloadGalleryRecFile(ReProcessDtlLog reProcessDtlLog,String retryNum) throws Exception {
		//更新对账进度明细表 执行状态：执行中
		boolean upFlag = reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum,ReconProgressEnum.GALLERY_DOWNLOAD.getCode());
		if(!upFlag){
			throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
		}
		//存文件到临时目录
		String billDate = reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd"));
		String filePath = System.getProperty("user.dir").replace("\\","/") + "/woopay-service/woopay-recon/woopay-recon-biz/src/main/resources/reconfile/";
		String fileName = billDate +reProcessDtlLog.getNodeId()+reProcessDtlLog.getNodeType()+"_gallery.zip";
		//判断节点类型，处理不同通道的数据解析
		switch (ReconProcessNodeEnum.get(reProcessDtlLog.getNodeType())) {
			case GALLERY_CICC_RECON:
				downloadCiccRecFile(reProcessDtlLog,fileName,filePath,billDate);
				break;
			default:
				log.info("暂不支持该节点类型下载对账单文件！");
				throw new BusinessProcessFailException(ReconBizDealError.RE_DOWNLOAD_FAILD);
		}
		//更新对账进度明细表，执行结果：执行成功，执行状态：20-通道对账单下载
		upFlag = reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(),ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
		if(!upFlag){
			throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
		}
	}

	/**
	 * 下载中金对账文件
	 * @param reProcessDtlLog
	 * @param fileName
	 * @param filePath
	 * @param billDate
	 */
	public void downloadCiccRecFile(ReProcessDtlLog reProcessDtlLog,String fileName ,String filePath,String billDate){
		InputStream fis = null;
		//查询对账文件记录表，若已存在，则直接从文件服务器获取
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("DATE_FORMAT(BILL_DATE,'%Y%m%d')",billDate);
		queryWrapper.eq("bill_type","03");//03-上传中金对账单文件
		ReBillRecordLog recordLog =reBillRecordLogService.getOne(queryWrapper);
		//若对账文件已存在
		if(recordLog !=null){
			//去文件服务器下载对账文件
			fis = ossService.loadStream(fileName);
			//把文件存在本地临时目录
			if(!fileUtil.saveFileByStream(filePath,fileName,fis)){
				throw new BusinessProcessFailException(ReconBizDealError.RE_DOWNLOAD_FILE_FAILD);
			}
		}else{
			//调中金接口，下载通道对账文件 对账单下载
			StatementDownloadDto downloadDto = new StatementDownloadDto();
			downloadDto.setBillDate(billDate);
			log.info("调中金接口，下载通道对账文件入参:{}",downloadDto);
			R<StatementDownloadResDto> result = cpcnServiceFeign.statementDownload(downloadDto);
			log.info("调中金接口，下载通道对账文件出参:{}",result);
			if(!result.isSuccess()){
				log.info("下载对账文件失败");
				throw new BusinessProcessFailException(ReconBizDealError.RE_UPLOAD_GALLERY_FILE_FAILD);
			}
			if(!"10".equals(result.getData().getStatus())){
				log.info("下载对账文件失败");
				throw new BusinessProcessFailException(ReconBizDealError.RE_UPLOAD_GALLERY_FILE_FAILD);
			}
			String fileContent = result.getData().getBillContent();
			fis = new ByteArrayInputStream(Base64.getDecoder().decode(fileContent));
			//存放在本地目录
			if(!fileUtil.saveFileByStream(filePath,fileName,fis)){
				throw new BusinessProcessFailException(ReconBizDealError.RE_DOWNLOAD_FILE_FAILD);
			}
			//登记文件下载记录表
			saveReBillRecordLog(reProcessDtlLog,result,fileName);
			//将文件上传至文件服务器
			if(!ossService.upload(fileName, new File(filePath+fileName))){
				throw new BusinessProcessFailException(ReconBizDealError.RE_UPLOAD_FILE_FAILD);
			}
			//登记文件上传记录
			saveReBillRecordLog(reProcessDtlLog,fileName);
		}
	}
	/**
	 * 保存文件下载记录
	 * @param reProcessDtlLog
	 * @param result
	 * @param fileName
	 * @return
	 */
	public void saveReBillRecordLog(ReProcessDtlLog reProcessDtlLog, R<StatementDownloadResDto> result, String fileName){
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
		if(!reBillRecordLogService.save(reBillRecordLog)){
			throw new BusinessProcessFailException(ReconBizDealError.RE_SAVE_FILE_DL_RECORD_FAILD);
		}
	}


	/**
	 * 保存文件上传记录
	 * @param reProcessDtlLog
	 * @param fileName
	 */
	public void saveReBillRecordLog(ReProcessDtlLog reProcessDtlLog, String fileName){
		ReBillRecordLog upRecordLog = new ReBillRecordLog();
		upRecordLog.setBillDate(reProcessDtlLog.getBillDate());
		upRecordLog.setRecorddate(LocalDate.now());
		upRecordLog.setBillType("03");//01-下载中金对账单文件 02-下载商户对账单文件 03-上传中金对账单文件
		upRecordLog.setFileType("01");//01-日账单 02-月账单
		upRecordLog.setBillFileId(fileName);
		upRecordLog.setBillFileName(fileName);
		upRecordLog.setStatus("01");//01 成功 02 失败
		if(!reBillRecordLogService.save(upRecordLog)){
			throw new BusinessProcessFailException(ReconBizDealError.RE_SAVE_FILE_UP_RECORD_FAILD);
		}
	}

	/**
	 * 中金通道数据解析入库
	 * @param reProcessDtlLog
	 * @param retryNum
	 */
	public void galleryDataRecord(ReProcessDtlLog reProcessDtlLog,String retryNum)throws Exception {
		//更新对账进度明细表 执行状态：执行中
		boolean upFlag = reProcessDtlLogService.updateGalleryExecing(reProcessDtlLog.getNodeId(),retryNum, ReconProgressEnum.GALLERY_PARSE.getCode());
		if(!upFlag){
			throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
		}
		//若数据库已存在该对账日期的数据，则先删除数据
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("node_id",reProcessDtlLog.getNodeId());
		List<ReGalleryBillData> rebillDataList = reGalleryBillDataService.list(queryWrapper);
		if(!rebillDataList.isEmpty()){
			reGalleryBillDataService.remove(queryWrapper);
		}
		//存文件的目录
		String billDate = reProcessDtlLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		String filePath = System.getProperty("user.dir").replace("\\","/") + "/woopay-service/woopay-recon/woopay-recon-biz/src/main/resources/reconfile/";
		String fileName = billDate +reProcessDtlLog.getNodeId()+reProcessDtlLog.getNodeType()+"_gallery.zip";
		//解压对账文件
		List<String> fileList = fileUtil.upZip(filePath+fileName,filePath);
		if(fileList == null){
			throw new BusinessProcessFailException(ReconBizDealError.RE_UNZIP_RECON_FAILD);
		}
		//判断节点类型，处理不同通道的数据解析
		switch (ReconProcessNodeEnum.get(reProcessDtlLog.getNodeType())) {
			case GALLERY_CICC_RECON:
				parseCiccData(reProcessDtlLog,fileList,billDate);
				break;
			default:
				log.info("暂不支持该节点类型解析对账单文件！");
				throw new BusinessProcessFailException(ReconBizDealError.RE_PARSE_FAILD);
		}
		//更新对账进度明细执行结果
		upFlag = reProcessDtlLogService.updateGalleryExecResult(reProcessDtlLog.getNodeId(), ReconProcessStatusEnum.EXEC_SUCCESS.getCode());
		if(!upFlag){
			throw new BusinessProcessFailException(ReconBizDealError.RE_UPDATE_TABLE_DATA_FAILD);
		}

	}

	/**
	 * 解析中金的对账文件
	 * @param reProcessDtlLog
	 * @param fileList
	 * @param billDate
	 * @throws Exception
	 */
	public void parseCiccData(ReProcessDtlLog reProcessDtlLog,List<String> fileList,String billDate) throws Exception{
		//数据解析入库
		for(String fileNm: fileList){
			BufferedReader br = new BufferedReader (new FileReader(fileNm));
			//使用循环来进行改进
			String line;
			List<List> dataLists = new ArrayList();
			List<List> fileDataLists = new ArrayList();
			//可以读取一整行数据。一直读，读到回车换行为止。
			if(fileNm.contains("_Item_"+billDate)){
				int i = 0;
			/*	boolean flag=false;
				int j = 0;*/
				while((line = br.readLine()) != null){
					i = i+1;
					if(i<=3){
						continue;
					}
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
				/*	if(split[13].trim() !=null && "sit".equals(split[13].trim())){
						flag = true;
						j = 1;
					}
					if(j==1 ||(flag && (split[13].trim() ==null))){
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
						j++;
					}else{
						flag = false;
					}*/
				}
				fileDataLists.add(dataLists);
			}
			//释放资源
			br.close();
			int count = 0;
			//批量存数据到数据库
			List<ReGalleryBillData> billDataList = new ArrayList<>();
			for (List<String> data : dataLists){
				count ++;
				ReGalleryBillData reGalleryBillData = new ReGalleryBillData();
				reGalleryBillData.setGalleryDataId(sequence.nextNo());
				reGalleryBillData.setNodeId(reProcessDtlLog.getNodeId());
				reGalleryBillData.setProcessId(reProcessDtlLog.getProcessId());
				reGalleryBillData.setBillDate(reProcessDtlLog.getBillDate());
				reGalleryBillData.setGalleryOrderId(data.get(3));
				reGalleryBillData.setProductType(data.get(2));
				reGalleryBillData.setTxnType(data.get(1));
				reGalleryBillData.setOriGalleryOrderId(data.get(6));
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
				if(count == 500){
					// 批量新增
					if(!reGalleryBillDataService.saveBatch(billDataList)){
						throw new BusinessProcessFailException(ReconBizDealError.RE_SAVE_FAILD);
					}
					billDataList.clear();
				}
			}
			if(count > 0){
				// 批量新增
				if(!reGalleryBillDataService.saveBatch(billDataList)){
					throw new BusinessProcessFailException(ReconBizDealError.RE_SAVE_FAILD);
				}
				billDataList.clear();
			}
		}
	}

}
