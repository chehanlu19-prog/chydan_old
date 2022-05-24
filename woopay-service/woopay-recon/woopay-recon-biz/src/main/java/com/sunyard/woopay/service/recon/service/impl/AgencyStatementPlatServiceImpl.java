package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.sunyard.woopay.common.core.constant.enums.BizScenesEnum;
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
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * User: li.xiang
 * Date:2022/4/11 09:28
 * Description:平台对账单生成
 */
@Slf4j
@Service
public class AgencyStatementPlatServiceImpl implements AgencyStatementPlatService {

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
	private ReStatisticsPlatService reStatisticsPlatService;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private ReOrganBillFileLogMapper reOrganBillFileLogMapper;

	@Autowired
	private ReOrderDtlLogMapper reOrderDtlLogMapper;

	@Autowired
	private ReOrderDtlLogService reOrderDtlLogService;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	@Autowired
	private OrderLogPayMapper orderLogPayMapper;

	@Autowired
	private CoreCustomerInfMapper coreCustomerInfMapper;

	@Autowired
	private OrderLogRefundMapper orderLogRefundMapper;

	@Override
	public R agencyStatementPlat(ReProcessLog processLog) throws Exception{
		//删除平台对账单生成记录
		deleteForFileLog(processLog.getBillDate());
		//平台对账文件生成
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		//使用平台对账单时开放
		return getAgencyStatementPlat(processLog,processLog.getBillDate().format(fmt));
	}

	private void deleteForFileLog(LocalDate billDay){
		//删除对账单文件记录表内容
		Map map = new HashMap<>();
		map.put("bill_type","06");
		map.put("file_type","01");
		map.put("bill_date",billDay);
		reBillRecordLogService.removeByMap(map);
	}

	private void agencyStatementPlat(ReProcessLog processLog,LocalDate billDay) throws Exception {
		String mchMsg = "";
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		try{
			//平台对账文件生成
			getAgencyStatementPlat(processLog,billDay.format(fmt));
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


	/**
	 * 组装平台明细信息
	 * @param billDate
	 * @return
	 */
	private R getAgencyStatementPlat(ReProcessLog processLog,String billDate) throws Exception {
		try{
			List<CoreOrganInfo> organList = coreOrganInfoMapper.queryStatisticalOrderId("P");
			DateTimeFormatter smf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			for(CoreOrganInfo orderDtlLog:organList){
				QueryWrapper wrapper2 = new QueryWrapper();
				wrapper2.eq("bill_date",billDate);
				wrapper2.eq("organ_id",orderDtlLog.getOrganId());
				int count = reStatisticsPlatService.count(wrapper2);
				if(count==0){
					continue;
				}
				List<List<String>> list = new ArrayList<>();
				List<List<String>> list1 = new ArrayList<>();

				List<ReOrderDtlLog> platList = reOrderDtlLogMapper.findReOrderDtlLogByPalt( billDate);
				if (platList.isEmpty() || platList == null){
					return R.ok();
				}
				//明细
				for(ReOrderDtlLog dtlLog:platList){
					List<String> platLists = new ArrayList<>();
					//拆蛋交易号
//					platLists.add(dtlLog.getOrderId());
					if ("02".equals(dtlLog.getOrderType())) {
						platLists.add(dtlLog.getRefundOriOrderId());
					} else {
						platLists.add(dtlLog.getOrderId());
					}
					//商户订单号
					if ("02".equals(dtlLog.getOrderType())) {
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
						platLists.add(logPay.getOutOrderId() != null ? logPay.getOutOrderId() : "");
					} else if("03".equals(dtlLog.getOrderType())){
						QueryWrapper wrapper1 = new QueryWrapper();
						wrapper1.eq("order_id",dtlLog.getPrntOrderId());
						ReOrderDtlLog reOrderDtlLog = reOrderDtlLogService.getOne(wrapper1);
						platLists.add(reOrderDtlLog.getOutOrderId() !=null ? reOrderDtlLog.getOutOrderId() : "");
					}else {
						String outOrderId = dtlLog.getOutOrderId() != null ? dtlLog.getOutOrderId() : "";
						platLists.add(outOrderId);
					}
					//业务类型
					if("01".equals(dtlLog.getOrderType())){
						platLists.add("支付");
					}
					if("02".equals(dtlLog.getOrderType())){
						platLists.add("退款");
					}
					if("03".equals(dtlLog.getOrderType())){
						platLists.add("还款");
					}
					//TODO 支付场景
					if("02".equals(dtlLog.getOrderType())){
						//退款
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
						platLists.add(BizScenesEnum.get(logPay.getBizScenes()).getMsg());
					}else if("01".equals(dtlLog.getOrderType())){
						//支付
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getOrderId());
						platLists.add(BizScenesEnum.get(logPay.getBizScenes()).getMsg());
					}else {
						platLists.add("-");
					}
					//支付类型
					if ("01".equals(dtlLog.getOrderType())) {
						if("00".equals(dtlLog.getPayType())){
							platLists.add("全款支付");
						} else {
							platLists.add("拆4次付");
						}
					} else {
						platLists.add("");
					}
					//商品名称
					if ("02".equals(dtlLog.getOrderType())) {
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
						platLists.add(logPay.getSubject());
					} else {
						platLists.add(dtlLog.getSubject());
					}
					//交易状态
					if ("01".equals(dtlLog.getOrderType())) {
						if ("3".equals(dtlLog.getTxnStatus()) || "7".equals(dtlLog.getTxnStatus()) || "6".equals(dtlLog.getTxnStatus())) {
							platLists.add("成功");
						}else{
							platLists.add("失败");
						}
					} else if ("02".equals(dtlLog.getOrderType())) {
						if ("3".equals(dtlLog.getTxnStatus())) {
							platLists.add("成功");
						}else{
							platLists.add("退款中");
						}
					}else if("03".equals(dtlLog.getOrderType())){
						if ("3".equals(dtlLog.getTxnStatus()) || "7".equals(dtlLog.getTxnStatus()) || "6".equals(dtlLog.getTxnStatus())) {
							platLists.add("成功");
						}else{
							platLists.add("失败");
						}
					}
					//结算状态
					if ("02".equals(dtlLog.getReconStatus())) {
						platLists.add("结算成功");
					} else {
						platLists.add("结算中");
					}
					//创建时间
					platLists.add(smf.format(dtlLog.getTrxPayCreateTime()));
					//完成时间
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
					SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					if("02".equals(dtlLog.getReconStatus()) && StringUtils.isNotEmpty(dtlLog.getTrxPayTime())){
						Date time = sdf.parse(dtlLog.getTrxPayTime());
						platLists.add(sdf1.format(time));
					} else {
						platLists.add("");
					}
					//商户号/PID
					platLists.add(dtlLog.getMerchantId()!= null ? dtlLog.getMerchantId() : "");
					//商家主体
					platLists.add(dtlLog.getMerchantName()!= null ? dtlLog.getMerchantName() : "");
					//用户账户
					CustNameResultDto custName = coreCustomerInfMapper.queryCustNameById(dtlLog.getCustomerId());
					if(custName != null){
						StringBuilder customerName = new StringBuilder(custName.getCustomerName());
						StringBuilder customerPhone = new StringBuilder(custName.getPhoneNumber());
						platLists.add(customerName.replace(1,2,"*").toString()+"  "+customerPhone.replace(3,7,"****"));
					} else {
						platLists.add(" ");
					}
					//订单金额
					String orderSumAmt = dtlLog.getOrderSumAmt() != null ? dtlLog.getOrderSumAmt().toString() : "0.00";
					//首付用户实付金额 /尾款用户实付金额
					String orderPayAmt = dtlLog.getOrderPayAmt() != null ? dtlLog.getOrderPayAmt().toString() : "0.00";
					//拆蛋优惠
					String platMktAmt = dtlLog.getPlatMktAmt() != null ? dtlLog.getPlatMktAmt() : "0.00";
					//商家优惠
					String merchantMktAmt = dtlLog.getMerchantMktAmt() != null ? dtlLog.getMerchantMktAmt() : "0.00";
					// 资方垫资金额
					String funderPayAmt = "0.00";
					if("6".equals(dtlLog.getFunderPayStatus())){
						funderPayAmt = dtlLog.getFunderPayAmt() != null ? dtlLog.getFunderPayAmt().toString() : "0.00";
					}
					//拆蛋服务费
					String platFeeAmt = dtlLog.getPlatFeeAmt() != null ? dtlLog.getPlatFeeAmt().toString() : "0.00";
					//收单手续费
					String acqFeeAmt = dtlLog.getGalleryFeeAmt() != null ? dtlLog.getGalleryFeeAmt().toString() : "0.00";
					//中金通道费
					String galleryActualFeeAmt = dtlLog.getGalleryActualFeeAmt() != null ? dtlLog.getGalleryActualFeeAmt().toString() : "0.00";
					if ("02".equals(dtlLog.getOrderType())) {
						if (!"0.00".equals(orderSumAmt)) {
							orderSumAmt = "-" + orderSumAmt;
						}
						if (!"0.00".equals(orderPayAmt)) {
							orderPayAmt = "-" + orderPayAmt;
						}
						if (!"0.00".equals(platMktAmt)) {
							platMktAmt = "-" + platMktAmt;
						}
						if (!"0.00".equals(merchantMktAmt)) {
							merchantMktAmt = "-" + merchantMktAmt;
						}
						if (!"0.00".equals(funderPayAmt)) {
							funderPayAmt = "-" + funderPayAmt;
						}
						if (!"0.00".equals(acqFeeAmt)) {
							acqFeeAmt = "-" + acqFeeAmt;
						}
						if (!"0.00".equals(galleryActualFeeAmt)) {
							galleryActualFeeAmt = "-" + galleryActualFeeAmt;
						}
					}
					//订单金额
					platLists.add(orderSumAmt);
					//首付用户实付金额
					if("01".equals(dtlLog.getOrderType())){
						platLists.add(orderPayAmt);
					}else if("02".equals(dtlLog.getOrderType())){
						//查询退款用户首付金额
						String onePayAmt =orderLogRefundMapper.getSumRefRepayAmt(dtlLog.getPrntOrderId(),"00");
						platLists.add(onePayAmt);
					}else if("03".equals(dtlLog.getOrderType())){
						platLists.add("");
					}
					//尾款用户实付金额
					if("01".equals(dtlLog.getOrderType())){
						platLists.add("");
					}else if("02".equals(dtlLog.getOrderType())){
						//查询退款用户已还款金额
						String refRepayAmt =orderLogRefundMapper.getSumRefRepayAmt(dtlLog.getPrntOrderId(),"01");
						platLists.add(refRepayAmt);
					}else if("03".equals(dtlLog.getOrderType())){
						platLists.add(orderPayAmt);
					}
					//拆蛋优惠
					platLists.add(platMktAmt);
					//商家优惠
					platLists.add(merchantMktAmt);
					//券核销金额
					platLists.add("");
					//券名称
					platLists.add("");
					//资方垫资金额
					if("01".equals(dtlLog.getOrderType())){
						platLists.add(funderPayAmt);
					}else if("02".equals(dtlLog.getOrderType())){
						platLists.add(funderPayAmt);
					}else if("03".equals(dtlLog.getOrderType())){
						platLists.add("0.00");
					}
					//拆蛋服务费
					if("01".equals(dtlLog.getOrderType()) && "01".equals(dtlLog.getPayType())){
						platLists.add(platFeeAmt);
					}else{
						platLists.add("0.00");
					}
					//收单手续费
					if("01".equals(dtlLog.getOrderType())){
						platLists.add(acqFeeAmt);
					}else if("02".equals(dtlLog.getOrderType())){
						platLists.add(acqFeeAmt);
					}else if("03".equals(dtlLog.getOrderType())){
						platLists.add("0.00");
					}
					//中金通道费
					platLists.add(galleryActualFeeAmt);
					//退款批次号
					if ("02".equals(dtlLog.getOrderType())) {
						String outOrderId = dtlLog.getPrntOrderId() != null ? dtlLog.getPrntOrderId() : "";
						platLists.add(outOrderId);
					} else {
						platLists.add("");
					}
					list.add(platLists);
				}
				File r = agencyStatementPlat(list,orderDtlLog.getOrganId(),billDate);
				//汇总
				List<String> platLists = new ArrayList<>();
				// 查询平台汇总统计金额
				QueryWrapper mchQuery3 = new QueryWrapper();
				mchQuery3.eq("organ_id",orderDtlLog.getOrganId());
				mchQuery3.eq("bill_date",billDate);
				ReStatisticsPlat reStatisticsPlat = reStatisticsPlatService.getOne(mchQuery3);
				if(reStatisticsPlat == null){
					throw new BusinessProcessFailException(ReconBizDealError.RE_STATISTIC_PLAT_FAILD);
				}
				platLists.add(reStatisticsPlat.getPlatRecvAmt().toString());//平台收入（元）
				platLists.add(reStatisticsPlat.getPlatOutAmt().toString());//平台支出（元）
				platLists.add(reStatisticsPlat.getFunderPayAmt().toString());//资方垫资金额（元）
				platLists.add(reStatisticsPlat.getOnePayAmt().toString());//首付用户实付金额（元）
				platLists.add(reStatisticsPlat.getRepayPayAmt().toString());//尾款用户实付金额（元）
				platLists.add(reStatisticsPlat.getRefundOrderCnt());//退款订单数（元）
				platLists.add(reStatisticsPlat.getRefundSerialCnt());//退款流水笔数（元）
				platLists.add(reStatisticsPlat.getOneRefundAmt().toString());//首付退款金额（元）
				platLists.add(reStatisticsPlat.getRepayRefundAmt().toString());//尾款退款金额（元）
				platLists.add(reStatisticsPlat.getAcqRefundFee().toString());//收单手续费退款金额（元）
				platLists.add(reStatisticsPlat.getGalleryRefundFee().toString());//中金通道费退款金额（元）
				list1.add(platLists);

//				trxPayCreateTime = processLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
				File r1 = agencyStatementPlatCollect(list1,orderDtlLog.getOrganId(),billDate);

				List<File> fileList = new ArrayList<>();
				fileList.add(r);
				fileList.add(r1);
				//压缩文件
				String zipFileName = orderDtlLog.getOrganId()+"_"+billDate+".zip";
				File zipFileFolder = new File(mchantZipPath);
				if (!zipFileFolder.exists()) {
					zipFileFolder.mkdir();
				}
				File zipFile = new File(mchantZipPath+zipFileName);
				FileOutputStream fos2 = new FileOutputStream(zipFile);
				ZipUtil.toZip(fileList,fos2);

				//上传
				DateTimeFormatter smf1 = DateTimeFormatter.ofPattern("yyyyMMdd");
				boolean flag = ossService.upload(zipFileName, zipFile);
				if(!flag){
					ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
					reBillRecordLog.setOrganId(orderDtlLog.getOrganId());
//					reBillRecordLog.setBillDate(LocalDate.parse(billDate,smf1));
					reBillRecordLog.setBillDate(billDate);
					reBillRecordLog.setRecorddate(LocalDate.now());
					reBillRecordLog.setBillType("06");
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
				reBillRecordLog.setBillType("06");
				reBillRecordLog.setFileType("01");
				reBillRecordLog.setBillFileName(zipFileName);
				reBillRecordLog.setStatus("01");
				reBillRecordLogService.save(reBillRecordLog);

				//插入机构对账单文件表
				insertReOrganBillFileLog(reStatisticsPlat, orderDtlLog, billDate, zipFileName);
				log.info("平台对账单生成结束!!!!");
			}
			return R.ok();
		} catch (Exception e){
			log.error("生成平台对账单失败，业务处理失败：", e);
			throw new BusinessProcessFailException(ReconBizDealError.RE_FUND_CSV_FAILD);
		}
	}

	private void insertReOrganBillFileLog(ReStatisticsPlat reStatisticsPlat, CoreOrganInfo orderDtlLog,String billDate,String zipFileName){
		LocalDate reconDay = LocalDate.now();
		DateTimeFormatter dtfs = DateTimeFormatter.ofPattern("yyyyMMdd");
		ReOrganBillFileLog robFLog = new ReOrganBillFileLog();
		robFLog.setBillId(sequence.nextNo());
		robFLog.setOrganId(orderDtlLog.getOrganId());
		robFLog.setOrganType(orderDtlLog.getType());
		robFLog.setFileType("01");
		robFLog.setBillDate(billDate);
		robFLog.setGenerateDate(dtfs.format(reconDay));
		robFLog.setBillFileName(zipFileName);
		reOrganBillFileLogMapper.insert(robFLog);
	}

	/**
	 * 平台机构对账单生成-明细
	 * @return
	 */
	private File agencyStatementPlat(List<List<String>> exportData,String organId,String billDate){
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
		String titleOne = "#拆蛋业务明细查询";
		String titles = "拆蛋交易号,商户订单号,业务类型,支付场景,支付类型,商品名称,交易状态,结算状态,创建时间,完成时间,商户号/PID,商家主体,用户账户,订单金额（元）,首付用户实付金额（元）,尾款用户实付金额（元）,拆蛋优惠（元）,商家优惠（元）,券核销金额（元）,券名称,资方垫资金额（元）,拆蛋服务费（元）,收单手续费（元）,中金通道费（元）,退款批次号";
		File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务明细列表");

		return tempfile;
	}

	/**
	 * 平台机构对账单生成-汇总
	 * @return
	 */
	private File agencyStatementPlatCollect(List<List<String>> exportData, String organId, String billDate){
		String reconDateE = DateUtils.toDateYmdStr(billDate) + " 23:59:59";
		String reconDateS = DateUtils.toDateYmdStr(billDate) + " 00:00:00";
		// 生成对账单文件
		String fileTempPath = new StringBuffer(mchantZipPath).toString();
		// 创建平台对账单文件生成存放目录
		File fileFolder = new File(fileTempPath);
		if (!fileFolder.exists()) {
			fileFolder.mkdir();
		}
		String fileName = organId + "_" + billDate + "_业务明细(汇总).csv";
		// TODO 待优化
		String titleOne = "#拆蛋业务汇总查询";
		String titles = "平台收入（元）,平台支出（元）,资方垫资金额（元）,首付用户实付金额（元）,尾款用户实付金额（元）,退款订单数,退款流水笔数,首付退款金额（元）,尾款退款金额（元）,收单手续费退款金额（元）,中金通道费退款金额）（元）";
		File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务汇总列表");

		return tempfile;
	}


	//生成Csv文件
	public static File createCsvFile(List<List<String>> exportData, String outPutPath, String fileName, String titles, String transDateS, String transDateE,String organtId,String titleOne,String name) {
		File csvFile = null;
		BufferedWriter csvFileOutputStream = null;
		try {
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
			csvFileOutputStream.write("#平台账号:["+organtId+"]");
			csvFileOutputStream.newLine();
			// 交易日期范围
			csvFileOutputStream.write("#起始日期:["+transDateS+"] 终止日期:["+transDateE+"]");
			csvFileOutputStream.newLine();
			csvFileOutputStream.write("#----------------------------------------------"+name+"---------------------------------------------");
			csvFileOutputStream.newLine();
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
