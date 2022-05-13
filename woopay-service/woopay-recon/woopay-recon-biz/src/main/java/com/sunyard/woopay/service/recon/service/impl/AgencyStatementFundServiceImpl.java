package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.*;
import com.sunyard.woopay.data.po.CustNameResultDto;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
import com.sunyard.woopay.service.recon.service.*;
import com.sunyard.woopay.service.recon.utils.ZipUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class AgencyStatementFundServiceImpl implements AgencyStatementFundService {

	@Value("${recon.mchantZipPath}")
	private String mchantZipPath;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private OssService ossService;

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private ReBillRecordLogService reBillRecordLogService;

	@Autowired
	private ReOrderDtlLogService reOrderDtlLogService;

	@Autowired
	private ReOrderDtlLogMapper reOrderDtlLogMapper;

	@Autowired
	private ReStatisticsFundService reStatisticsFundService;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private OrderLogPayMapper orderLogPayMapper;

	@Autowired
	private CoreCustomerInfMapper coreCustomerInfMapper;

	@Autowired
	private ReOrganBillFileLogMapper reOrganBillFileLogMapper;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	@Override
	public R agencyStatementFund(ReProcessLog processLog) throws Exception{
		//删除对账单生成记录
		//TODO 使用资方对账单时开放
		deleteForFileLog(processLog.getBillDate());
		//资方对账文件生成
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		//TODO 使用资方对账单时开放
		return getAgencyStatementFund(processLog,processLog.getBillDate().format(fmt));
		//return R.ok();
	}


	private void agencyStatement(ReProcessLog processLog,LocalDate billDay) throws Exception {
		String mchMsg = "";
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		try{
			//资方对账文件生成
			getAgencyStatementFund(processLog,billDay.format(fmt));
		} catch (Exception e){
			String errorCode = null;
			String errorMsge = null;
			if (e instanceof BusinessProcessFailException) {
				errorCode =((BusinessProcessFailException) e).getErrCode();
				errorMsge = ((BusinessProcessFailException) e).getMessage();
			}else{
				errorCode ="RE_ORDER_FAILD";
				errorMsge = e.getMessage();
			}
			updateProcessDtlLog(processLog.getProcessId(),"03","50",mchMsg);
			updateReProcessLog(processLog.getProcessId(),"03");
			//登记异常差错记录表
			sendMessageNotify.saveExceLog(processLog,errorCode,errorMsge);
			//发送异常至消息中心
			MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
			messageNotifyDto.setEventId("EventId_00012");
			messageNotifyDto.setEventType("2");
			messageNotifyDto.setBillDate(processLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			messageNotifyDto.setReconNode(ReconProcessNodeEnum.ORGAN_BILL_PROD.getMsg());
			log.info("异常捕获通知内容："+messageNotifyDto);
			sendMessageNotify.sendExceToMessage(messageNotifyDto);
		}

	}

	private void deleteForFileLog(LocalDate billDay){
		//删除对账单文件记录表内容
		Map map1 = new HashMap<>();
		map1.put("bill_type","05");
		map1.put("file_type","01");
		map1.put("bill_date",billDay);
		reBillRecordLogService.removeByMap(map1);
	}

	/**
	 * 组装资方明细信息
	 * @param billDate
	 * @return
	 */
	private R getAgencyStatementFund(ReProcessLog processLog,String billDate) throws Exception {
		try{
			List<CoreOrganInfo> organList = coreOrganInfoMapper.queryStatisticalOrderId("F");
			DateTimeFormatter smf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			for(CoreOrganInfo orderDtlLog:organList){
				QueryWrapper wrapper2 = new QueryWrapper();
				wrapper2.eq("bill_date",billDate);
				wrapper2.eq("organ_id",orderDtlLog.getOrganId());
				int count = reStatisticsFundService.count(wrapper2);
				if(count==0){
					continue;
				}
				List<List<String>> list = new ArrayList<>();
				List<List<String>> list1 = new ArrayList<>();

				List<ReOrderDtlLog> funderList = reOrderDtlLogService.findReOrderDtlLog(orderDtlLog.getOrganId(), billDate);
				String trxPayCreateTime = "";
				if (funderList.isEmpty() || funderList == null){
					return R.ok();
				}
				//明细
				for(ReOrderDtlLog dtlLog:funderList){
					List<String> funderLists = new ArrayList<>();
					//拆蛋交易号
					funderLists.add(dtlLog.getOrderId());
					//还款计划编号
					if("03".equals(dtlLog.getOrderType())){
						funderLists.add(dtlLog.getRepayPlanId());
					} else {
						funderLists.add("");
					}
					//业务类型
					if("01".equals(dtlLog.getOrderType())){
						funderLists.add("支付");
					}
					if("02".equals(dtlLog.getOrderType())){
						funderLists.add("退款");
					}
					if("03".equals(dtlLog.getOrderType())){
						funderLists.add("还款");
					}
					//商品名称
					if("02".equals(dtlLog.getOrderType())){
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
						funderLists.add(logPay.getSubject());
					} else {
						funderLists.add(dtlLog.getSubject());
					}
					//创建时间
					funderLists.add(smf.format(dtlLog.getTrxPayCreateTime()));
					trxPayCreateTime = smf.format(dtlLog.getTrxPayCreateTime()).substring(0,10);
					//完成时间
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
					SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					if("02".equals(dtlLog.getReconStatus()) && StringUtils.isNotEmpty(dtlLog.getTrxPayTime())){
						Date time = sdf.parse(dtlLog.getTrxPayTime());
						funderLists.add(sdf1.format(time));
					} else {
						funderLists.add("");
					}
					//对方账户
					CustNameResultDto custName = coreCustomerInfMapper.queryCustNameById(dtlLog.getCustomerId());
					if(custName != null){
						StringBuilder customerName = new StringBuilder(custName.getCustomerName());
						StringBuilder customerPhone = new StringBuilder(custName.getPhoneNumber());
						funderLists.add(customerName.replace(1,2,"*").toString()+"  "+customerPhone.replace(3,7,"****"));
					} else {
						funderLists.add(" ");
					}
					//放款金额
					if("01".equals(dtlLog.getOrderType()) && "01".equals(dtlLog.getPayType())){
						if(null!=dtlLog.getFunderPayAmt() && dtlLog.getFunderPayAmt().compareTo(BigDecimal.ZERO)==1){
							funderLists.add("-"+dtlLog.getFunderPayAmt().toString());
						} else {
							funderLists.add("0.00");
						}
					} else {
						funderLists.add("0.00");
					}
					//还款金额
					if("03".equals(dtlLog.getOrderType())){
						if(null!=dtlLog.getOrderSumAmt() && dtlLog.getOrderSumAmt().compareTo(BigDecimal.ZERO)==1){
							funderLists.add(dtlLog.getOrderSumAmt().toString());
						} else {
							funderLists.add("0.00");
						}
					} else {
						funderLists.add("0.00");
					}
					//商家退款金额
					if("02".equals(dtlLog.getOrderType())){
						if(null!=dtlLog.getFunderPayAmt() && dtlLog.getFunderPayAmt().compareTo(BigDecimal.ZERO)==1){
							funderLists.add(dtlLog.getFunderPayAmt().toString());
						} else {
							funderLists.add("0.00");
						}
					} else {
						funderLists.add("0.00");
					}
					//资方退客户金额
					if("02".equals(dtlLog.getOrderType())){
						String mchFundSumAmt = reOrderDtlLogMapper.getMchFunderOrderSumAmt(dtlLog.getPrntOrderId());
						if(new BigDecimal(mchFundSumAmt).compareTo(BigDecimal.ZERO)==1){
							funderLists.add("-"+mchFundSumAmt);
						} else {
							funderLists.add(mchFundSumAmt);
						}
					} else {
						funderLists.add("0.00");
					}
					funderLists.add("");
					list.add(funderLists);
				}
				File r = agencyStatementMch(list,orderDtlLog.getOrganId(),billDate);
				//汇总
				List<String> funderLists = new ArrayList<>();

				//资方放款总笔数
				QueryWrapper mchQuery = new QueryWrapper();
				mchQuery.eq("funder_id",orderDtlLog.getOrganId());
				mchQuery.eq("order_type","01");
                mchQuery.eq("bill_date",billDate);
                mchQuery.eq("pay_type","01");
				mchQuery.eq("recon_status","02");
				mchQuery.eq("funder_pay_status","6");
				int payCnt = reOrderDtlLogService.count(mchQuery);
				funderLists.add(String.valueOf(payCnt));
				//尾款支付总笔数
				QueryWrapper mchQuery1 = new QueryWrapper();
				mchQuery1.eq("funder_id",orderDtlLog.getOrganId());
				mchQuery1.eq("order_type","03");
				mchQuery1.eq("bill_date",billDate);
				mchQuery1.eq("recon_status","02");
				mchQuery1.apply("order_id != prnt_order_id","");
				int payCnt1 = reOrderDtlLogService.count(mchQuery1);
				funderLists.add(String.valueOf(payCnt1));
				//退款订单总笔数
				QueryWrapper mchQuery2 = new QueryWrapper();
				mchQuery2.eq("funder_id",orderDtlLog.getOrganId());
				mchQuery2.eq("order_type","02");
				mchQuery2.eq("funder_pay_status","6");
				mchQuery2.eq("bill_date",billDate);
                mchQuery2.eq("pay_type","01");
				mchQuery2.eq("recon_status","02");
				mchQuery2.apply("order_id = prnt_order_id","");
				int refundCnt = reOrderDtlLogService.count(mchQuery2);
				funderLists.add(String.valueOf(refundCnt));

				// 查询资方汇总统计金额
				QueryWrapper mchQuery3 = new QueryWrapper();
				mchQuery3.eq("organ_id",orderDtlLog.getOrganId());
				mchQuery3.eq("bill_date",billDate);
				ReStatisticsFund reStatisticsFund = reStatisticsFundService.getOne(mchQuery3);
				if(reStatisticsFund == null){
					throw new BusinessProcessFailException(ReconBizDealError.RE_STATISTIC_FUND_FAILD);
				}
				funderLists.add(reStatisticsFund.getFunderPayAmt().toString());//放款金额（元）
				funderLists.add(reStatisticsFund.getRepayAmt().toString());//还款金额（元）
				funderLists.add(reStatisticsFund.getMchRefundAmt().toString());//商家退款金额（元）
				funderLists.add(reStatisticsFund.getRefundCustAmt().toString());//资方退客户金额（元）
				list1.add(funderLists);

				File r1 = agencyStatementMchCollect(list1,orderDtlLog.getOrganId(),billDate);

				List<File> fileList = new ArrayList<>();
				fileList.add(r);
				fileList.add(r1);
				//压缩文件
				String zipFileName = orderDtlLog.getOrganId()+"_"+billDate+".zip";
				File zipFileFolder = new File(mchantZipPath);
				//File fileFolder = new File("E:/Date1");
				if (!zipFileFolder.exists()) {
					zipFileFolder.mkdir();
				}
				//File file = new File("E:/Date1/"+fileName);
				File zipFile = new File(mchantZipPath+zipFileName);
				FileOutputStream fos2 = new FileOutputStream(zipFile);
				ZipUtil.toZip(fileList,fos2);

				//上传
				DateTimeFormatter smf1 = DateTimeFormatter.ofPattern("yyyyMMdd");
				boolean flag = ossService.upload(zipFileName, zipFile);
				if(! flag){
					ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
					reBillRecordLog.setOrganId(orderDtlLog.getOrganId());
//					reBillRecordLog.setBillDate(LocalDate.parse(billDate,smf1));
					reBillRecordLog.setBillDate(billDate);
					reBillRecordLog.setRecorddate(LocalDate.now());
					reBillRecordLog.setBillType("05");
					reBillRecordLog.setFileType("01");
					reBillRecordLog.setBillFileName(zipFileName);
					reBillRecordLog.setStatus("02");
					reBillRecordLogService.save(reBillRecordLog);
					throw new BusinessProcessFailException(ReconBizDealError.RE_UPLOAD_FILE_FAILD);
				}
				ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
				reBillRecordLog.setOrganId(orderDtlLog.getOrganId());
//				reBillRecordLog.setBillDate(LocalDate.parse(billDate,smf1));
				reBillRecordLog.setBillDate(billDate);
				reBillRecordLog.setRecorddate(LocalDate.now());
				reBillRecordLog.setBillType("05");
				reBillRecordLog.setFileType("01");
				reBillRecordLog.setBillFileName(zipFileName);
				reBillRecordLog.setStatus("01");
				reBillRecordLogService.save(reBillRecordLog);

				//插入机构对账单文件表
				insertReOrganBillFileLog(orderDtlLog, billDate, zipFileName);
				log.info("资方对账单生成结束!!!!");
			}
			return R.ok();
		} catch (Exception e){
			log.error("生成资方对账单失败，业务处理失败：", e);
			throw new BusinessProcessFailException(ReconBizDealError.RE_FUND_CSV_FAILD);
		}
	}

	private void insertReOrganBillFileLog(CoreOrganInfo orderDtlLog,String billDate,String zipFileName){
		LocalDate reconDay = LocalDate.now();
		DateTimeFormatter dtfs = DateTimeFormatter.ofPattern("yyyyMMdd");
		ReOrganBillFileLog robFLog = new ReOrganBillFileLog();
		robFLog.setBillId(sequence.nextNo());
		robFLog.setOrganId(orderDtlLog.getOrganId());
		robFLog.setOrganType(orderDtlLog.getType());
		robFLog.setFileType("01");
		robFLog.setBillDate(billDate);
		robFLog.setGenerateDate(dtfs.format(reconDay));
		/*robFLog.setPayCnt(String.valueOf(payCnt));
		robFLog.setRefundCnt(String.valueOf(refundCnt));
		robFLog.setPayAmt(reStatisticsFund.getFunderPayAmt());
		robFLog.setRefundAmt(reStatisticsFund.getMchRefundAmt());
		robFLog.setActualAmt(reStatisticsFund.getFunderPayTotalAmt());*/
		robFLog.setBillFileName(zipFileName);
		reOrganBillFileLogMapper.insert(robFLog);
	}

	/**
	 * 资方机构对账单生成-明细
	 * @return
	 */
	private File agencyStatementMch(List<List<String>> exportData,String organId,String billDate){
		String reconDateE = DateUtils.toDateYmdStr(billDate) + " 23:59:59";
		String reconDateS = DateUtils.toDateYmdStr(billDate) + " 00:00:00";
		// 生成对账单文件
		String fileTempPath = new StringBuffer(mchantZipPath).toString();
		// 创建商户对账单文件生成存放目录
		File fileFolder = new File(fileTempPath);
		if (!fileFolder.exists()) {
			fileFolder.mkdir();
		}
		String fileName = organId + "_" + billDate + "_业务明细.csv";
		// TODO 待优化
		String titleOne = "#拆蛋账务明细查询";
		String titles = "拆蛋交易号,还款计划编号,业务类型,商品名称,创建时间,完成时间,对方账户,放款金额（元）,还款金额（元）,商家退款金额（元）,资方退客户金额（元）,备注";
		File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务明细列表");

		return tempfile;
	}

	/**
	 * 资方机构对账单生成-汇总
	 * @return
	 */
	private File agencyStatementMchCollect(List<List<String>> exportData, String organId, String billDate){
		String reconDateE = DateUtils.toDateYmdStr(billDate) + " 23:59:59";
		String reconDateS = DateUtils.toDateYmdStr(billDate) + " 00:00:00";
		// 生成对账单文件
		String fileTempPath = new StringBuffer(mchantZipPath).toString();
		// 创建商户对账单文件生成存放目录
		File fileFolder = new File(fileTempPath);
		if (!fileFolder.exists()) {
			fileFolder.mkdir();
		}
		String fileName = organId + "_" + billDate + "_业务明细(汇总).csv";
		// TODO 待优化
		String titleOne = "#拆蛋业务汇总查询";
		String titles = "资方放款总笔数,尾款支付总笔数,退款订单总笔数,放款金额（元）,还款金额（元）,商家退款金额（元）,资方退客户金额（元）";
		File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务汇总列表");

		return tempfile;
	}


	//生成Csv文件
	public static File createCsvFile(List<List<String>> exportData, String outPutPath, String fileName, String titles, String transDateS, String transDateE,String organtId,String titleOne,String name) {
		File csvFile = null;
		BufferedWriter csvFileOutputStream = null;
		try {
//            outPutPath = outPutPath+ File.separator + merchantId;
			csvFile = new File(fileName);
			File parent = csvFile.getParentFile();
			if (parent != null && !parent.exists()) {
				csvFile.mkdirs();
			}
			//定义文件名格式并创建
			//csvFile = File.createTempFile(fileName, ".csv", csvFile);
			System.out.println("csvFile：" + csvFile);
			// UTF-8使正确读取分隔符","
			csvFileOutputStream = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(
					csvFile), "gbk"), 1024);
			// 标题说明
			csvFileOutputStream.write(titleOne);
			csvFileOutputStream.newLine();
			// 商户号
			csvFileOutputStream.write("#资方账号:["+organtId+"]");
			csvFileOutputStream.newLine();
			// 交易日期范围
			csvFileOutputStream.write("#起始日期:["+transDateS+"] 终止日期:["+transDateE+"]");
			csvFileOutputStream.newLine();
			csvFileOutputStream.write("#----------------------------------------------"+name+"---------------------------------------------");
			csvFileOutputStream.newLine();
//            csvFileOutputStream.write("交易日期,交易时间,商户号,商户订单号,平台订单号,订单标题,总金额（元）,平台手续费（元）,通道手续费（元）,实收金额（元）,交易类型,交易状态,业务渠道,业务场景,业务类型");
			csvFileOutputStream.write(titles);
			csvFileOutputStream.newLine();
			// 写入文件内容
			for(int i=0; i<exportData.size(); i++){
				List<String> row = exportData.get(i);
				for(int j=0; j<row.size(); j++){
					String cell = row.get(j);
					String tt = "'";
					csvFileOutputStream.write(tt = new String(tt.getBytes(StandardCharsets.UTF_8))+cell);
					if(j != (row.size()-1)){
						csvFileOutputStream.write(",");
					}
				}
				csvFileOutputStream.newLine();
			}
			csvFileOutputStream.write("#---------------------------------------------"+name+"结束------------------------------------------");
			csvFileOutputStream.flush();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				csvFileOutputStream.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return csvFile;
	}

	/**
	 * 更新账节点明细
	 * @param processId
	 * @param status
	 */
	private void updateProcessDtlLog(String processId,String status,String progress,String errorMsg){
		//更新明细表
		ReProcessDtlLog updateDtlLog = new ReProcessDtlLog();
		updateDtlLog.setStatus(status);
		updateDtlLog.setProgress(progress);
		if(!"".equals(errorMsg)){
			updateDtlLog.setErrorMsg(errorMsg);
		} else {
			updateDtlLog.setErrorMsg(" ");
		}
		UpdateWrapper updateWrapper = new UpdateWrapper();
		updateWrapper.eq("process_id",processId);
		updateWrapper.eq("node_type","50");
		reProcessDtlLogService.update(updateDtlLog,updateWrapper);
	}

	/**
	 * 更新流程状态
	 * @param processId
	 * @param status
	 */
	private void updateReProcessLog(String processId,String status){
		//更新流程表
		ReProcessLog updateLog = new ReProcessLog();
		updateLog.setProcessId(processId);
		updateLog.setProcessStatus(status);
		updateLog.setEndTime(LocalDateTime.now());
		reProcessLogService.updateById(updateLog);
	}
}
