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
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class AgencyStatementServiceImpl implements AgencyStatementService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${billFilePutPath}")
	private String billFilePutPath;

	@Value("${recon.mchantZipPath}")
	private String mchantZipPath;

	@Autowired
	private OssService ossService;

	@Autowired
	private ReProcessLogService reProcessLogService;

	@Autowired
	private ReProcessDtlLogService reProcessDtlLogService;

	@Autowired
	private ReOrganBillFileLogMapper reOrganBillFileLogMapper;

	@Autowired
	private ReBillRecordLogService reBillRecordLogService;

	@Autowired
	private ReOrderDtlLogService reOrderDtlLogService;

	@Autowired
	private ReOrderDtlLogMapper reOrderDtlLogMapper;

	@Autowired
	private ReStatisticsMchService reStatisticsMchService;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private OrderLogPayMapper orderLogPayMapper;

	@Autowired
	private CoreCustomerInfMapper coreCustomerInfMapper;

	@Autowired
	private ReStatisticsCollectMchMapper reStatisticsCollectMchMapper;

	@Autowired
	private SendMessageNotify sendMessageNotify;

	@Autowired
	private AgencyStatementFundService agencyStatementFundService;

	@Autowired
	private AgencyStatementPlatService agencyStatementPlatService;

	@Override
	public void agencyStatementGeneration(String billTime,String reconTime) throws Exception{
		//查询当日进度
		QueryWrapper query = new QueryWrapper();
		if(!"".equals(billTime) && billTime != null){
			if(!billTime.matches(reg())){
				throw new BusinessProcessFailException("RE_SYNCDATE_FAILD","时间格式错误");
			} else {
				query.eq("bill_date", billTime);
			}
		} else if(!"".equals(reconTime) && reconTime != null){
			if(!reconTime.matches(reg())){
				throw new BusinessProcessFailException("RE_SYNCDATE_FAILD","时间格式错误");
			} else {
				query.eq("recon_date", reconTime);
			}
		} else {
			query.eq("recon_date", LocalDate.now());
		}
		List<ReProcessLog> processLogList = reProcessLogService.list(query);
		LocalDate reconDay = LocalDate.now();
		LocalDateTime startTime = LocalDateTime.now();
		for(ReProcessLog processLog:processLogList) {
			try {
				if ("02".equals(processLog.getProcessStatus()) && "40".equals(processLog.getProcessNode())) {
					processLog.setProcessNode("50");
					processLog.setProcessStatus("01");
					reProcessLogService.updateById(processLog);
					QueryWrapper processDtlLog = new QueryWrapper();
					processDtlLog.eq("process_id",processLog.getProcessId());
					processDtlLog.eq("node_type","50");
					ReProcessDtlLog reProcessDtlLog = reProcessDtlLogService.getOne(processDtlLog);
					if(reProcessDtlLog != null){
						reProcessDtlLog.setStatus("01");
						reProcessDtlLog.setStartTime(LocalDateTime.now());
						reProcessDtlLogService.updateById(reProcessDtlLog);
					} else {
						ReProcessDtlLog dtlLog = new ReProcessDtlLog();
						dtlLog.setProcessId(processLog.getProcessId());
						dtlLog.setNodeId(sequence.nextNo());
						dtlLog.setNodeType("50");
						dtlLog.setBillDate(processLog.getBillDate());
						dtlLog.setReconDate(reconDay);
						dtlLog.setStartTime(startTime);
						dtlLog.setStatus("01");
						dtlLog.setProgress("51");
						reProcessDtlLogService.save(dtlLog);//商户机构对账单生成-汇总
					}
					//删除对账单生成记录
					deleteForFileLog(processLog.getBillDate());
					//商户对账文件生成
					DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
					R mch = getAgencyStatementMch(processLog,processLog.getBillDate().format(fmt));
					//进行资方对账单生成
					R fund = agencyStatementFundService.agencyStatementFund(processLog);
					//进行平台对账单生成
					R plat = agencyStatementPlatService.agencyStatementPlat(processLog);
					//成功发送邮件
					agencyStatementFinsh(mch,fund,plat,processLog);
				} else if ("03".equals(processLog.getProcessStatus()) && "50".equals(processLog.getProcessNode())) {
					log.info("重新进行机构对账单生成");
					//重新进行对账单生成
					QueryWrapper dtlLogQuery = new QueryWrapper();
					dtlLogQuery.eq("process_id", processLog.getProcessId());
					dtlLogQuery.eq("node_type", "50");
					ReProcessDtlLog processDtlLog = reProcessDtlLogService.getOne(dtlLogQuery);
					processDtlLog.setStatus("01");
					reProcessDtlLogService.updateById(processDtlLog);
					processLog.setProcessStatus("01");
					reProcessLogService.updateById(processLog);
					//删除对账单生成记录
					deleteForFileLog(processLog.getBillDate());
					//商户对账文件生成
					DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
					R mch = getAgencyStatementMch(processLog,processLog.getBillDate().format(fmt));
					//进行资方对账单生成
					R fund = agencyStatementFundService.agencyStatementFund(processLog);
					//进行平台对账单生成
					R plat = agencyStatementPlatService.agencyStatementPlat(processLog);
					//成功发送邮件
					agencyStatementFinsh(mch,fund,plat,processLog);
				}
			} catch (Exception e){
				log.error("对账单生成异常失败！！！", e);
				String errorCode = null;
				String errorMsge = null;
				if (e instanceof BusinessProcessFailException) {
					errorCode =((BusinessProcessFailException) e).getErrCode();
					errorMsge = ((BusinessProcessFailException) e).getMessage();
				}else{
					errorCode ="RE_ORDER_FAILD";
					errorMsge = e.getMessage();
				}
				updateProcessDtlLog(processLog.getProcessId(),"03","50",errorMsge);
				updateReProcessLog(processLog.getProcessId(),"03");
				//登记异常差错记录表
				sendMessageNotify.saveExceLog(processLog,errorCode,errorMsge);
				// 发送通知
				sendMessageNotify(processLog);
			}
		}
	}

	private void agencyStatementFinsh(R mch,R fund,R plat,ReProcessLog processLog){
		if(mch.isSuccess() && fund.isSuccess() && plat.isSuccess()){
			updateProcessDtlLog(processLog.getProcessId(),"02","50","");
			updateReProcessLog(processLog.getProcessId(),"02");
			//发送通知至消息中心
			MessageNotifyDto messageNotifyDto = (MessageNotifyDto)mch.getData();
			log.info("成功通知内容："+messageNotifyDto);
			sendMessageNotify.sendExceToMessage(messageNotifyDto);
		} else {
			String errMsg = mch.getMsg()+fund.getMsg()+plat.getMsg();
			updateProcessDtlLog(processLog.getProcessId(),"03","50",errMsg);
			updateReProcessLog(processLog.getProcessId(),"03");
			//发送异常至消息中心
			sendMessageNotify(processLog);
		}
	}

	private void agencyStatement(ReProcessLog processLog,LocalDate billDay) throws Exception {
		String mchMsg = "";
		String mchCollectMsg = "";
		String errorMsg = "";
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		try{
			//商户对账文件生成
			R mch = getAgencyStatementMch(processLog,billDay.format(fmt));
			if(mch.getMsg()!=null){
				mchMsg = mch.getMsg();
			}
			if(mch.getCode() == 0){
				updateProcessDtlLog(processLog.getProcessId(),"02","50",mchMsg);
				updateReProcessLog(processLog.getProcessId(),"02");
				//发送通知至消息中心
				MessageNotifyDto messageNotifyDto = (MessageNotifyDto)mch.getData();
				log.info("成功通知内容："+messageNotifyDto);
				sendMessageNotify.sendExceToMessage(messageNotifyDto);
			} else {
				updateProcessDtlLog(processLog.getProcessId(),"03","50",mchMsg);
				updateReProcessLog(processLog.getProcessId(),"03");
				errorMsg = mchCollectMsg+mchMsg;
				//发送异常至消息中心
				sendMessageNotify(processLog);
			}
		} catch (Exception e){
			log.error("机构对账单生成异常失败！！！", e);
			updateProcessDtlLog(processLog.getProcessId(),"03","50",mchMsg);
			updateReProcessLog(processLog.getProcessId(),"03");
			//登记异常差错记录表
			sendMessageNotify.saveExceLog(processLog,"RE_SAVE_DATA_FAILD",errorMsg);
			// 发送通知
			sendMessageNotify(processLog);
		}

	}

	private void deleteForFileLog(LocalDate billDay){
		//删除对账单文件记录表内容
		Map map = new HashMap<>();
		map.put("bill_type","04");
		map.put("file_type","01");
		map.put("bill_date",billDay);
		reBillRecordLogService.removeByMap(map);
		//删除机构对账单文件表内容
		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		reOrganBillFileLogMapper.removeReOrganBillFileLog(fmt.format(billDay));
	}

	/**
	 * 组装商户明细信息
	 * @param billDate
	 * @return
	 */
	private R getAgencyStatementMch(ReProcessLog processLog,String billDate) throws Exception {
		List<CoreOrganInfo> organList = coreOrganInfoMapper.queryStatisticalOrderId("M");
		DateTimeFormatter smf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		for (CoreOrganInfo orderDtlLog : organList) {
			try{
				QueryWrapper wrappers = new QueryWrapper();
				wrappers.eq("bill_date", billDate);
				wrappers.eq("organ_id", orderDtlLog.getOrganId());
				reStatisticsCollectMchMapper.delete(wrappers);

				QueryWrapper wrapper2 = new QueryWrapper();
				wrapper2.eq("bill_date", billDate);
				wrapper2.eq("organ_id", orderDtlLog.getOrganId());
				int count = reStatisticsMchService.count(wrapper2);
				if (count == 0) {
					continue;
				}
				List<List<String>> list = new ArrayList<>();
				List<List<String>> list1 = new ArrayList<>();
//				QueryWrapper wrapper = new QueryWrapper();
//				wrapper.eq("bill_date", billDate);
//				wrapper.eq("merchant_id", orderDtlLog.getOrganId());
//				wrapper.apply("(order_type='01' or (order_id = prnt_order_id and order_type='02')) order by field(order_type, '01','03','02')", "");
				List<ReOrderDtlLog> mchList = reOrderDtlLogService.findReOrderDtlLogByMch(orderDtlLog.getOrganId(),billDate);
				//明细
				for (ReOrderDtlLog dtlLog : mchList) {
					List<String> mchLists = new ArrayList<>();
					//拆蛋交易号
					//mchLists.add(dtlLog.getOrderId());
					if ("02".equals(dtlLog.getOrderType())) {
						mchLists.add(dtlLog.getRefundOriOrderId());
					} else {
						mchLists.add(dtlLog.getOrderId());
					}
					//商户订单号
					if ("02".equals(dtlLog.getOrderType())) {
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
						mchLists.add(logPay.getOutOrderId() != null ? logPay.getOutOrderId() : "");
						//mchLists.add(dtlLog.getRefundOriOrderId());
					} else {
						String outOrderId = dtlLog.getOutOrderId() != null ? dtlLog.getOutOrderId() : "";
						mchLists.add(outOrderId);
					}
					//业务类型
					if ("01".equals(dtlLog.getOrderType())) {
						mchLists.add("支付");
					} else if ("02".equals(dtlLog.getOrderType())) {
						mchLists.add("退款");
					}
					//TODO 支付场景
					if("02".equals(dtlLog.getOrderType())){
						//退款
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
						mchLists.add(BizScenesEnum.get(logPay.getBizScenes()).getMsg());
					}else if("01".equals(dtlLog.getOrderType())){
						//支付
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getOrderId());
						mchLists.add(BizScenesEnum.get(logPay.getBizScenes()).getMsg());
					}
					// 支付类型
					if ("01".equals(dtlLog.getOrderType())) {
						if("00".equals(dtlLog.getPayType())){
							mchLists.add("全款支付");
						} else {
							mchLists.add("拆4次付");
						}
					} else {
						mchLists.add("");
					}
					//商品名称
					if ("02".equals(dtlLog.getOrderType())) {
						OrderLogPay logPay = orderLogPayMapper.getExceSubject(dtlLog.getRefundOriOrderId());
						mchLists.add(logPay.getSubject());
					} else {
						mchLists.add(dtlLog.getSubject());
					}
					//交易状态
					if ("01".equals(dtlLog.getOrderType())) {
						if ("3".equals(dtlLog.getTxnStatus()) || "7".equals(dtlLog.getTxnStatus()) || "6".equals(dtlLog.getTxnStatus())) {
							mchLists.add("成功");
						}
					} else if ("02".equals(dtlLog.getOrderType())) {
						if ("3".equals(dtlLog.getTxnStatus())) {
							mchLists.add("成功");
						} else {
							mchLists.add("退款中");
						}
					}

					//结算状态
					if ("02".equals(dtlLog.getReconStatus())) {
						mchLists.add("结算成功");
					} else {
						mchLists.add("结算中");
					}
					//创建时间
					mchLists.add(smf.format(dtlLog.getTrxPayCreateTime()));
					//完成时间
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
					SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					if("02".equals(dtlLog.getReconStatus()) && StringUtils.isNotEmpty(dtlLog.getTrxPayTime())){
						Date time = sdf.parse(dtlLog.getTrxPayTime());
						mchLists.add(sdf1.format(time));
					} else {
						mchLists.add("");
					}
					//门店
					mchLists.add(dtlLog.getStoreId());
					mchLists.add(dtlLog.getStoreName());
					//操作员
					if(StringUtils.isNotEmpty(dtlLog.getOperatorName())){
						mchLists.add(dtlLog.getOperatorName());
					} else {
						mchLists.add("");
					}

					//对方账户
					CustNameResultDto custName = coreCustomerInfMapper.queryCustNameById(dtlLog.getCustomerId());
					if (custName != null) {
						StringBuilder customerName = new StringBuilder(custName.getCustomerName());
						StringBuilder customerPhone = new StringBuilder(custName.getPhoneNumber());
						mchLists.add(customerName.replace(1, 2, "*").toString() + "  " + customerPhone.replace(3, 7, "****"));
					} else {
						mchLists.add("");
					}
					//订单金额
					String orderSumAmt = dtlLog.getOrderSumAmt() != null ? dtlLog.getOrderSumAmt().toString() : "0.00";
					// 商家实收：订单金额-商家优惠
					String merchantAmt = "";
					BigDecimal merchantMktAmt = BigDecimal.ZERO;
					if ("01".equals(dtlLog.getOrderType()) || "02".equals(dtlLog.getOrderType())) {
						// 商家实收 = 订单金额-商家优惠
						merchantMktAmt = dtlLog.getMerchantMktAmt()==null?BigDecimal.ZERO:new BigDecimal(dtlLog.getMerchantMktAmt());
						merchantAmt = String.valueOf(dtlLog.getOrderSumAmt().subtract(merchantMktAmt));
					}
					//收单手续费
					String galleryFeeAmt = dtlLog.getGalleryFeeAmt() != null ? dtlLog.getGalleryFeeAmt().toString() : "0.00";
					//平台服务费-退款默认0
					String platFeeAmt = dtlLog.getPlatFeeAmt() != null ? dtlLog.getPlatFeeAmt().toString() : "0.00";
					if ("02".equals(dtlLog.getOrderType())) {
						if (!"0.00".equals(orderSumAmt)) {
							orderSumAmt = "-" + orderSumAmt;
						}
						if (!"0.00".equals(merchantAmt)) {
							merchantAmt = "-" + merchantAmt;
						}
						if (!"0.00".equals(galleryFeeAmt)) {
							galleryFeeAmt = "-" + galleryFeeAmt;
						}
						platFeeAmt = "0.00";
					}
					//订单金额
					mchLists.add(orderSumAmt);
					//商家实收
					mchLists.add(merchantAmt);
					//拆蛋优惠
					BigDecimal orderSumAjustAmt = dtlLog.getOrderSumAjustAmt() != null ? dtlLog.getOrderSumAjustAmt() : new BigDecimal("0.00");
					String orderSumAjustAmt1 = orderSumAjustAmt.toString();
					if ("02".equals(dtlLog.getOrderType())) {
						if (!"0.00".equals(orderSumAjustAmt1)) {
							orderSumAjustAmt1 = "-" + orderSumAjustAmt1;
						}
					}
					mchLists.add(orderSumAjustAmt1);
					mchLists.add("");
					mchLists.add("");
					mchLists.add("");
					if ("02".equals(dtlLog.getOrderType())) {
						String outOrderId = dtlLog.getPrntOrderId() != null ? dtlLog.getPrntOrderId() : "";
						mchLists.add(outOrderId);
					} else {
						mchLists.add("");
					}
					mchLists.add(platFeeAmt);
					mchLists.add(galleryFeeAmt);
					mchLists.add("");
					list.add(mchLists);
				}
				File r = agencyStatementMch(list, orderDtlLog.getOrganId(), billDate);
				//汇总
				List<ReOrderDtlLog> storeIds = reOrderDtlLogMapper.getStoreId(billDate, orderDtlLog.getOrganId());
				BigDecimal allorderAmt = new BigDecimal("0.00");
				BigDecimal allReFundAmt = new BigDecimal("0.00");
				BigDecimal allpaidIn = new BigDecimal("0.00");
				BigDecimal allmktAmt = new BigDecimal("0.00");
				BigDecimal allplatMktAmt = new BigDecimal("0.00");
				BigDecimal allplatFeeAmt = new BigDecimal("0.00");

				int payCnt = 0;
				int refundCnt = 0;
				BigDecimal allPayCnt = new BigDecimal("0");
				BigDecimal allReFundCnt = new BigDecimal("0");
				for (ReOrderDtlLog store : storeIds) {
					List<String> mchLists = new ArrayList<>();
					QueryWrapper wrapper1 = new QueryWrapper();
					wrapper1.eq("bill_date", billDate);
					wrapper1.eq("store_id", store.getStoreId());
					ReStatisticsMch rsMch = reStatisticsMchService.getOne(wrapper1);
					log.info("当前账务汇总商户号为：" + rsMch.getOrganId());
					//门店编号
					mchLists.add(store.getStoreId());
					//门店名称
					mchLists.add(store.getStoreName() != null ? store.getStoreName() : "");

					//交易订单总笔数
					QueryWrapper mchQuery = new QueryWrapper();
					mchQuery.eq("store_id", store.getStoreId());
					mchQuery.eq("order_type", "01");
					mchQuery.eq("bill_date", billDate);
					mchQuery.eq("recon_status", "02");
					payCnt = reOrderDtlLogService.count(mchQuery);
					mchLists.add(String.valueOf(payCnt));
					//退款订单总笔数
					QueryWrapper mchQuery1 = new QueryWrapper();
					mchQuery1.eq("store_id", store.getStoreId());
					mchQuery1.eq("order_type", "02");
					mchQuery1.eq("bill_date", billDate);
					mchQuery1.eq("recon_status", "02");
					mchQuery1.apply("order_id = prnt_order_id", "");
					refundCnt = reOrderDtlLogService.count(mchQuery1);
					mchLists.add(String.valueOf(refundCnt));
					//订单金额（元）
					BigDecimal orderAmt = rsMch.getPayOrderSumAmt().subtract(rsMch.getRefOrderSumAmt());
					mchLists.add(orderAmt.toString());
					//退款金额（元）
					BigDecimal refundAmt = rsMch.getRefOrderSumAmt();
					mchLists.add(refundAmt.toString());
					//商家实收（元）
					BigDecimal paidIn = rsMch.getPayActualAmt().subtract(rsMch.getRefActualAmt());
					//BigDecimal paidIn = rsMch.getPayOrderSumAmt().subtract(rsMch.getPayMchMktAmt());
					mchLists.add(paidIn.toString());
					//商家优惠（元）
					BigDecimal mktAmt = rsMch.getPayMchMktAmt().subtract(rsMch.getRefMchMktAmt());
					mchLists.add(mktAmt.toString());
					//拆蛋服务费（元）
					BigDecimal platMktAmt = rsMch.getPayPlatFeeAmt().subtract(rsMch.getRefPlatFeeAmt());
					mchLists.add(platMktAmt.toString());
					//收单手续费（元）
					BigDecimal platFeeAmt = rsMch.getPayGalleryFeeAmt().subtract(rsMch.getRefGalleryFeeAmt());
					mchLists.add(platFeeAmt.toString());
					allorderAmt = allorderAmt.add(orderAmt);
					allpaidIn = allpaidIn.add(paidIn);
					allmktAmt = allmktAmt.add(mktAmt);
					allplatMktAmt = allplatMktAmt.add(platMktAmt);
					allplatFeeAmt = allplatFeeAmt.add(platFeeAmt);
					allReFundAmt = allReFundAmt.add(refundAmt);
					allPayCnt = allPayCnt.add(new BigDecimal(payCnt));
					allReFundCnt = allReFundCnt.add(new BigDecimal(refundCnt));
					//营销汇总笔数
				/*QueryWrapper mchQuery2 = new QueryWrapper();
				mchQuery2.eq("merchant_id",store.getMerchantId());
				mchQuery2.gt("order_pay_ajust_amt",new BigDecimal(0.00));
				int count3 = reOrderDtlLogService.count(mchQuery2);*/
					list1.add(mchLists);
				}
				List<String> mchLists = new ArrayList<>();
				mchLists.add("合计");
				mchLists.add("");
				mchLists.add(allPayCnt.toString());
				mchLists.add(allReFundCnt.toString());
				mchLists.add(allorderAmt.toString());
				mchLists.add(allReFundAmt.toString());
				mchLists.add(allpaidIn.toString());
				mchLists.add(allmktAmt.toString());
				mchLists.add(allplatMktAmt.toString());
				mchLists.add(allplatFeeAmt.toString());
				list1.add(mchLists);
				File r1 = agencyStatementMchCollect(list1, orderDtlLog.getOrganId(), billDate);

				List<File> fileList = new ArrayList<>();
				fileList.add(r);
				fileList.add(r1);
				//压缩文件
				String zipFileName = orderDtlLog.getOrganId() + "_" + billDate + ".zip";
				File zipFileFolder = new File(mchantZipPath);
				//File fileFolder = new File("E:/Date1");
				if (!zipFileFolder.exists()) {
					zipFileFolder.mkdir();
				}
				//File file = new File("E:/Date1/"+fileName);
				File zipFile = new File(mchantZipPath + zipFileName);
				FileOutputStream fos2 = new FileOutputStream(zipFile);
				ZipUtil.toZip(fileList, fos2);

				//上传
				DateTimeFormatter smf1 = DateTimeFormatter.ofPattern("yyyyMMdd");
				boolean flag = ossService.upload(zipFileName, zipFile);
				if (!flag) {
					ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
					reBillRecordLog.setOrganId(orderDtlLog.getOrganId());
//					reBillRecordLog.setBillDate(LocalDate.parse(billDate, smf1));
					reBillRecordLog.setBillDate(billDate);
					reBillRecordLog.setRecorddate(LocalDate.now());
					reBillRecordLog.setBillType("04");
					reBillRecordLog.setFileType("01");
					reBillRecordLog.setBillFileName(zipFileName);
					reBillRecordLog.setStatus("02");
					reBillRecordLogService.save(reBillRecordLog);
					return R.failed("机构对账单上传文件服务器失败。");
				}
				ReBillRecordLog reBillRecordLog = new ReBillRecordLog();
				reBillRecordLog.setOrganId(orderDtlLog.getOrganId());
//				reBillRecordLog.setBillDate(LocalDate.parse(billDate, smf1));
				reBillRecordLog.setBillDate(billDate);
				reBillRecordLog.setRecorddate(LocalDate.now());
				reBillRecordLog.setBillType("04");
				reBillRecordLog.setFileType("01");
				reBillRecordLog.setBillFileName(zipFileName);
				reBillRecordLog.setStatus("01");

				reBillRecordLogService.save(reBillRecordLog);
				//插入机构对账单文件表
				insertReOrganBillFileLog(orderDtlLog, billDate, zipFileName);
			}catch (Exception e){
				log.error("生成商户对账单失败，业务处理失败：", e);
				throw new BusinessProcessFailException(ReconBizDealError.RE_MCH_CSV_FAILD);
			}
		}
		String orderNum = "";//订单总笔数
		String repaymentNum = "";//还款总笔数
		String refundNum = "";//退款总笔数
		String totalAmt = "";//总金额
		QueryWrapper orderquery = new QueryWrapper();
		orderquery.eq("order_type", "01");
		orderquery.eq("bill_date", billDate);
		orderNum = String.valueOf(reOrderDtlLogService.count(orderquery));
		QueryWrapper refundquery = new QueryWrapper();
		refundquery.eq("order_type", "02");
		refundquery.eq("bill_date", billDate);
		refundquery.apply("order_id = prnt_order_id", "");
		refundNum = String.valueOf(reOrderDtlLogService.count(refundquery));
		QueryWrapper repaymentquery = new QueryWrapper();
		repaymentquery.eq("order_type", "03");
		repaymentquery.eq("bill_date", billDate);
		repaymentquery.apply("order_id != prnt_order_id", "");
		repaymentNum = String.valueOf(reOrderDtlLogService.count(repaymentquery));
		totalAmt = String.valueOf(reOrderDtlLogService.sumTotalAmt(billDate));
		MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
		messageNotifyDto.setEventId("EventId_00011");
		messageNotifyDto.setEventType("1");
		messageNotifyDto.setBillDate(processLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		messageNotifyDto.setReconDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		messageNotifyDto.setOrderNum(orderNum);
		messageNotifyDto.setRepaymentNum(repaymentNum);
		messageNotifyDto.setRefundNum(refundNum);
		messageNotifyDto.setTotalAmt(totalAmt);
		log.info("商户对账单生成结束！！！！");
		return R.ok(messageNotifyDto);
	}

	//商家支付实收
	private String mchPayMerchantAmt(ReOrderDtlLog dtlLog){
		//商家实收：订单应付金额-平台服务费+资方放款金额-收单手续费
		//订单应付金额
//		BigDecimal orderPayAmt = dtlLog.getOrderPayAmt()!=null?dtlLog.getOrderPayAmt():new BigDecimal("0.00");
//		//平台服务费
//		BigDecimal platFeeAmt1 = dtlLog.getPlatFeeAmt()!=null?dtlLog.getPlatFeeAmt():new BigDecimal("0.00");
//		//资方放款金额
//		BigDecimal funderPayAmt = dtlLog.getFunderPayAmt()!=null?dtlLog.getFunderPayAmt():new BigDecimal("0.00");
//		//收单手续费
//		BigDecimal galleryAmt = dtlLog.getGalleryFeeAmt()!=null?dtlLog.getGalleryFeeAmt():new BigDecimal("0.00");
//		//拆蛋优惠
//		BigDecimal orderSumAjustAmt = dtlLog.getOrderSumAjustAmt()!=null?dtlLog.getOrderSumAjustAmt():new BigDecimal("0.00");
//		BigDecimal orderPayAjustAmt = orderPayAmt.subtract(platFeeAmt1).add(funderPayAmt).subtract(galleryAmt).add(orderSumAjustAmt);
//		String merchantAmt = orderPayAjustAmt.toString();

		BigDecimal orderPayAmt = dtlLog.getOrderPayAmt()!=null?dtlLog.getOrderPayAmt():new BigDecimal("0.00");
		BigDecimal platFeeAmt1 = dtlLog.getPlatFeeAmt()!=null?dtlLog.getPlatFeeAmt():new BigDecimal("0.00");
		BigDecimal funderPayAmt = dtlLog.getFunderPayAmt()!=null?dtlLog.getFunderPayAmt():new BigDecimal("0.00");
		BigDecimal galleryAmt = dtlLog.getGalleryFeeAmt()!=null?dtlLog.getGalleryFeeAmt():new BigDecimal("0.00");
		BigDecimal orderSumAjustAmt = dtlLog.getOrderSumAjustAmt()!=null?dtlLog.getOrderSumAjustAmt():new BigDecimal("0.00");
		BigDecimal orderPayAjustAmt = orderPayAmt.subtract(platFeeAmt1).add(funderPayAmt).subtract(galleryAmt).add(orderSumAjustAmt);
		String merchantAmt = orderPayAjustAmt.toString();

		return merchantAmt;
	}

	//商家退款实收
	private String mchReMerchantAmt(ReOrderDtlLog dtlLog){
		//订单金额
		BigDecimal orderSumAmt = dtlLog.getOrderSumAmt()!=null?dtlLog.getOrderSumAmt():new BigDecimal("0.00");
		//收单手续费
		BigDecimal galleryFeeAmt = dtlLog.getGalleryFeeAmt()!=null?dtlLog.getGalleryFeeAmt():new BigDecimal("0.00");
		//平台服务费_____退款默认0
		BigDecimal platFeeAmt = dtlLog.getPlatFeeAmt()!=null?dtlLog.getPlatFeeAmt():new BigDecimal("0.00");
		BigDecimal merchantAmt = orderSumAmt.subtract(galleryFeeAmt).subtract(platFeeAmt);
		return merchantAmt.toString();
	}

	@Transactional(rollbackFor = Exception.class)
	public void insertReOrganBillFileLog(CoreOrganInfo orderDtlLog,String billDate,String zipFileName){
		// 机构对账单文件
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

		// 商户机构对账汇总统计
		ReStatisticsCollectMch collectMch = new ReStatisticsCollectMch();
		collectMch.setCollectDataId(sequence.nextNo());
		collectMch.setOrganId(orderDtlLog.getOrganId());
		collectMch.setBillDate(billDate);
		QueryWrapper mchQuery = new QueryWrapper();
		mchQuery.eq("merchant_id",orderDtlLog.getOrganId());
		mchQuery.eq("order_type","01");
		mchQuery.eq("bill_date",billDate);
		mchQuery.eq("recon_status","02");
		int billPayCnt = reOrderDtlLogService.count(mchQuery);
		collectMch.setPayCnt(String.valueOf(billPayCnt));

		QueryWrapper mchQuery1 = new QueryWrapper();
		mchQuery1.eq("merchant_id",orderDtlLog.getOrganId());
		mchQuery1.eq("order_type","02");
		mchQuery1.eq("bill_date",billDate);
		mchQuery1.eq("recon_status","02");
		mchQuery1.apply("order_id = prnt_order_id","");
		int billRefundCnt = reOrderDtlLogService.count(mchQuery1);
		collectMch.setRefundCnt(String.valueOf(billRefundCnt));

		QueryWrapper mchQuery2 = new QueryWrapper();
		mchQuery2.eq("organ_id",orderDtlLog.getOrganId());
		mchQuery2.eq("bill_date",billDate);
		List<ReStatisticsMch> mch = reStatisticsMchService.list(mchQuery2);
		BigDecimal payAmt = new BigDecimal(0);
		BigDecimal refundAmt = new BigDecimal(0);
		BigDecimal preRefundAmt = new BigDecimal(0);
		BigDecimal settleAmt = new BigDecimal(0);
		BigDecimal actualAmt = new BigDecimal(0);
		BigDecimal actualNetAmt = new BigDecimal(0);
		for(ReStatisticsMch reStatisticsMch : mch){
//			payAmt = payAmt.add(reStatisticsMch.getPayActualAmt());
			payAmt = payAmt.add(reStatisticsMch.getPayOrderSumAmt());
			preRefundAmt = preRefundAmt.add(reStatisticsMch.getPayRefundPreAmt());
			refundAmt = refundAmt.add(reStatisticsMch.getRefOrderSumAmt());
//			settleAmt = settleAmt.add(reStatisticsMch.getPayActualAmt().subtract(reStatisticsMch.getPayRefundPreAmt()));
			actualAmt = actualAmt.add(reStatisticsMch.getPayActualAmt().subtract(reStatisticsMch.getRefActualAmt()));

			BigDecimal platFeeAmt = reStatisticsMch.getPayPlatFeeAmt().subtract(reStatisticsMch.getRefPlatFeeAmt());
			BigDecimal galleryFeeAmt = reStatisticsMch.getPayGalleryFeeAmt().subtract(reStatisticsMch.getRefGalleryFeeAmt());

			// 商家实收净额
			actualNetAmt = actualNetAmt.add(reStatisticsMch.getPayActualAmt().subtract(reStatisticsMch.getRefActualAmt()).subtract(platFeeAmt).subtract(galleryFeeAmt));
			// 结算金额=商家支付实收净额-退款备付金
			settleAmt = settleAmt.add(reStatisticsMch.getPayActualAmt().subtract(platFeeAmt).subtract(reStatisticsMch.getPayGalleryFeeAmt()).subtract(reStatisticsMch.getPayRefundPreAmt()));
		}
		collectMch.setPayAmt(payAmt);
		collectMch.setRefundAmt(refundAmt);
		// 商家实收总金额（账务统计->商家支付实收金额和-退商家实收金额和）
		collectMch.setActualAmt(actualAmt);
		collectMch.setSettleAmt(settleAmt);
		collectMch.setActualNetAmt(actualNetAmt);
		reStatisticsCollectMchMapper.insert(collectMch);
		reOrganBillFileLogMapper.insert(robFLog);
	}

	/**
	 * 商户机构对账单生成-明细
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
		String titles = "拆蛋交易号,商户订单号,业务类型,支付场景,支付类型,商品名称,交易状态,结算状态,创建时间,完成时间,门店编号,门店名称,操作员,对方账户,订单金额（元）,商家实收（元）,拆蛋优惠（元）,商家优惠（元）,券核销金额（元）,券名称,退款批次号/请求号,拆蛋服务费（元）,收单手续费（元）,备注";
		File tempfile = createCsvFile(exportData, fileTempPath, fileName, titles, reconDateS,reconDateE, organId,titleOne,"业务明细列表");

		return tempfile;
	}

	/**
	 * 商户机构对账单生成-汇总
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
		String titles = "门店编号,门店名称,交易订单总笔数,退款订单总笔数,订单金额（元）,退款金额（元）,商家实收（元）,商家优惠（元）,拆蛋服务费（元）,收单手续费（元）";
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
			csvFileOutputStream.write("#商户账号:["+organtId+"]");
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
		updateDtlLog.setEndTime(LocalDateTime.now());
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

	/**
	 * 发送消息通知
	 * @param reProcessLog
	 */
	private void sendMessageNotify(ReProcessLog reProcessLog){
		//发送异常至消息中心
		MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
		messageNotifyDto.setEventId("EventId_00012");
		messageNotifyDto.setEventType("2");
		messageNotifyDto.setBillDate(reProcessLog.getBillDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		messageNotifyDto.setReconDate(reProcessLog.getReconDate().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
		messageNotifyDto.setReconNode(ReconProcessNodeEnum.ORGAN_BILL_PROD.getMsg());
		sendMessageNotify.sendExceToMessage(messageNotifyDto);
	}

	private String reg(){
		return "(([0-9]{3}[1-9]|[0-9]{2}[1-9][0-9]{1}|[0-9]{1}[1-9][0-9]{2}|[1-9][0-9]{3})-(((0[13578]|1[02])-(0[1-9]|[12][0-9]|3[01]))|\n" +
				"((0[469]|11)-(0[1-9]|[12][0-9]|30))|(02-(0[1-9]|[1][0-9]|2[0-8]))))|((([0-9]{2})(0[48]|[2468][048]|[13579][26])|\n" +
				"((0[48]|[2468][048]|[3579][26])00))-02-29)$";
	}
}
