package com.sunyard.woopay.service.recon.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.dto.req.*;
import com.sunyard.woopay.data.dto.resp.*;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.*;
import com.sunyard.woopay.service.recon.dto.DownloadBillReqDto;
import com.sunyard.woopay.service.recon.dto.DownloadBillRespDto;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;


/**
 * @author wd
 * @program: woopay
 * @description: 前端对账管理
 * @date 2022-03-04 15:40:23
 * @Version 1.0
 */
@Slf4j
@Service
public class FrontManagerReconManager {

	@Autowired
	private ReProcessLogMapper reProcessLogMapper;

	@Autowired
	private ReGalleryRsltDtlErrorService reGalleryRsltDtlErrorService;

	@Autowired
	private ReOrderDtlLogMapper reOrderDtlLogMapper;

	@Autowired
	private ReOrganBillFileLogMapper reOrganBillFileLogMapper;

	@Autowired
	private ReHandlerErrorLogService reHandlerErrorLogService;

	@Autowired
	private ReconFileService reconFileService;

	@Autowired
	private CoreOrganInfoMapper coreOrganInfoMapper;

	@Autowired
	private ReOrderDtlLogService reOrderDtlLogService;

	@Autowired
	private ReStatisticsCollectMchMapper reStatisticsCollectMchMapper;

	@Autowired
	private ReStatisticsFundMapper reStatisticsFundMapper;

	@Autowired
	private ReStatisticsPlatMapper reStatisticsPlatMapper;

	@Autowired
	private ReBillRecordLogService reBillRecordLogService;

	@Value("${oss.bucketName}")
	private String fileBucket;

	@Value("${oss.downloadExpireTime}")
	private int expireTime;

	/**
	 * 对账流程查询
	 * @param page
	 * @param reProcessReqDto
	 * @return
	 */
	public IPage<ReProcessRespDto> queryReprocessList(Page page, ReProcessReqDto reProcessReqDto) {
		IPage<ReProcessRespDto> iPage = reProcessLogMapper.queryReprocessList(page,reProcessReqDto);
		return iPage;
	}

	/**
	 * 通道对账异常结果明细查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	public Page<ReGalleryRsltDtlErrorRespDto> queryChnCheckAcctErrResultDetailList(Page page, ReGalleryErrReqDto bizContent) {
		return reGalleryRsltDtlErrorService.queryChnCheckAcctErrResultDetailList(page,bizContent);
	}

	/**
	 * 通道对账异常结果明细处理
	 */
	public boolean dealChnCheckAcctErrResultDetail(ReCheckAcctDealReqDto req) {
		if(StringUtils.isEmpty(req.getGalleryDtlErrId())){
			throw new BoaException("no_galleryDtlErrId","通道对账异常编号不能为空");
		}
		ReGalleryRsltDtlError reGalleryRsltDtlError = reGalleryRsltDtlErrorService.getById(req.getGalleryDtlErrId());
		reGalleryRsltDtlError.setHandlerStatus(req.getHandlerStatus());
		//获取登录的用户信息
		String userId = "";
		WoopayUser user = SecurityUtils.getUser();
		if(user == null){
			userId = "";
		}
		userId = user.getId().toString();
		//组装对账错误记录表信息
		ReHandlerErrorLog reHandlerErrorLog = packageReHandlerErrorLogByChn(reGalleryRsltDtlError,userId);
		saveReHandlerErrorLog(reHandlerErrorLog);
		return reGalleryRsltDtlErrorService.updateHandlerStatus(reGalleryRsltDtlError);
	}

	/**
	 * 根据通道对账异常信息组装对账错误记录表信息
	 * @param reGalleryRsltDtlError
	 * @param userId
	 * @return
	 */
	private ReHandlerErrorLog packageReHandlerErrorLogByChn(ReGalleryRsltDtlError reGalleryRsltDtlError, String userId) {
		ReHandlerErrorLog reHandlerErrorLog = new ReHandlerErrorLog();
		reHandlerErrorLog.setHandlerId(StringUtils.createId());
		reHandlerErrorLog.setReconScenes("01");
		reHandlerErrorLog.setOrderId(reGalleryRsltDtlError.getOrderId());
		reHandlerErrorLog.setGalleryOrderId(reGalleryRsltDtlError.getGalleryDtlErrId());
		reHandlerErrorLog.setOrderType(reGalleryRsltDtlError.getOrderType());
		reHandlerErrorLog.setHandlerUser(userId);
		LocalDateTime now = LocalDateTime.now();
		reHandlerErrorLog.setCreatedTime(now);
		reHandlerErrorLog.setUpdatedTime(now);
		return reHandlerErrorLog;
	}

	/**
	 * 订单对账结果明细查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	public IPage<ReOrderDtlLogRespDto> queryOrderCheckAcctErrResultDetailList(Page page, ReOrderDtlLogReqDto bizContent) {
		CoreOrganInfo coreOrganInfo = null;
		if(StringUtils.isNotEmpty(bizContent.getOrganId())){
			QueryWrapper qw = new QueryWrapper();
			qw.eq("organ_id",bizContent.getOrganId());
			coreOrganInfo = coreOrganInfoMapper.selectById(qw);
			if(coreOrganInfo ==null){
               throw new BoaException("ORGAN_INFO_NO_ERROR","机构信息不存在！");
			}
			if(OrganTypeEnum.MERCHANT.getType().equals(coreOrganInfo.getType())){
				bizContent.setMerchantId(bizContent.getOrganId());
			}else if(OrganTypeEnum.FUNDER.getType().equals(coreOrganInfo.getType())){
				bizContent.setFunderId(bizContent.getOrganId());
			}
		}
		return reOrderDtlLogService.queryReOrderDtlErrLogList(page,bizContent);
	}

	/**
	 * 订单对账异常结果明细处理
	 * @param reCheckAcctDealReqDto
	 * @return
	 */
	public int dealOrderCheckAcctErrResultDetail(ReCheckAcctDealReqDto reCheckAcctDealReqDto){
		if(StringUtils.isEmpty(reCheckAcctDealReqDto.getOrderDtlId())){
			throw new BoaException("no_orderDtlErrId","订单对账异常编号不能为空");
		}
		//获取登录的用户信息
		String userId = "";
		WoopayUser user = SecurityUtils.getUser();
		if(user == null){
			userId = "";
		}
		userId = user.getId().toString();
		ReOrderDtlLog reOrderDtlLog = reOrderDtlLogMapper.selectById(reCheckAcctDealReqDto.getOrderDtlId());
		//处理状态：02 处理成功
		reOrderDtlLog.setHandlerStatus("02");
		//对账状态：02 对账成功
		reOrderDtlLog.setReconStatus("02");
		ReHandlerErrorLog reHandlerErrorLog = packageReHandlerErrorLogByOrder(reOrderDtlLog,userId);
		saveReHandlerErrorLog(reHandlerErrorLog);
		return reOrderDtlLogMapper.updateById(reOrderDtlLog);
	}

	/**
	 * 组装异常差错处理记录信息根据订单对账详情信息
	 * @param reOrderDtlLog
	 * @param userId
	 * @return
	 */
	private ReHandlerErrorLog packageReHandlerErrorLogByOrder(ReOrderDtlLog reOrderDtlLog, String userId) {
		ReHandlerErrorLog reHandlerErrorLog = new ReHandlerErrorLog();
		reHandlerErrorLog.setHandlerId(StringUtils.createId());
		reHandlerErrorLog.setReconDate(reOrderDtlLog.getBillDate());
		reHandlerErrorLog.setReconScenes("02");
		reHandlerErrorLog.setOrderId(reOrderDtlLog.getOrderId());
		reHandlerErrorLog.setGalleryOrderId(reOrderDtlLog.getGalleryId());
		reHandlerErrorLog.setOrderType(reOrderDtlLog.getOrderType());
		reHandlerErrorLog.setTxnAmt(reOrderDtlLog.getOrderPayAmt());
		reHandlerErrorLog.setSubject(reOrderDtlLog.getSubject());
		reHandlerErrorLog.setTxnStatus(reOrderDtlLog.getTxnStatus());
		reHandlerErrorLog.setHandlerUser(userId);
		LocalDateTime now = LocalDateTime.now();
		reHandlerErrorLog.setCreatedTime(now);
		reHandlerErrorLog.setUpdatedTime(now);
		return reHandlerErrorLog;
	}



	public static long getDay(Calendar c) {
		c.set(Calendar.DAY_OF_MONTH, c.get(Calendar.DAY_OF_MONTH) + 1);
		return c.getTimeInMillis();
	}

	public static long getMonth(Calendar c) {
		c.set(Calendar.MONTH, c.get(Calendar.MONTH) + 1);
		return c.getTimeInMillis();
	}

	/**
	 * 商户对账单文件下载
	 * @param billFileName
	 * @return
	 */
	public void downLoadCheckAcctFile(String billFileName,HttpServletResponse response) {
		reconFileService.getFile(fileBucket, billFileName, response);
	}


	/**
	 * 保存异常差错处理记录信息
	 * @param reHandlerErrorLog
	 * @return
	 */
	private boolean saveReHandlerErrorLog(ReHandlerErrorLog reHandlerErrorLog){
		return reHandlerErrorLogService.save(reHandlerErrorLog);
	}

	/**
	 * 交易统计
	 * @param bizContent
	 * @return
	 */
	public List<TransReportRespDto> transReportTrendqSum(ReOrganFileLogReqDto bizContent) {
		WoopayUser woopayUser = SecurityUtils.getUser();
		if(woopayUser == null){
			throw new BoaException("no_user_login","用户登录信息不存在！");
		}
		String organId = woopayUser.getOrganId();
//		String organType = woopayUser.getOrganType();
		bizContent.setOrganId(organId);
//		List<TransReportRespDto> transReportRespDtoList = reOrganBillFileLogMapper.transReportTrendqSum(bizContent);
		List<TransReportRespDto> transReportRespDtoList = reStatisticsCollectMchMapper.transReportTrendqSum(bizContent);
		if(transReportRespDtoList.size()==0){
			// 查询对账总流程进度
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("bill_date", bizContent.getBillDate());
			ReProcessLog reProcessLog = reProcessLogMapper.selectOne(queryWrapper);
			if(null!=reProcessLog && (reProcessLog.getProcessNode().equals("50") && reProcessLog.getProcessStatus().equals("02"))){
				TransReportRespDto transReportRespDto = new TransReportRespDto();
				transReportRespDto.setActualAmt("0");
				transReportRespDto.setActualNetAmt("0");
				transReportRespDto.setMktAmt("0");
				transReportRespDto.setRefundAmt("0");
				transReportRespDto.setPayCnt("0");
				transReportRespDto.setRefundCnt("0");
				transReportRespDtoList.add(transReportRespDto);
			}
		}
		return transReportRespDtoList;
	}

	/**
	 * 交易趋势列表查询接口
	 * @param bizContent
	 * @return
	 */
	public List<TransReportRespDto> transReportTrendqQueryList(ReOrganFileLogReqDto bizContent) {
		WoopayUser woopayUser = SecurityUtils.getUser();
		if(woopayUser == null){
			throw new BoaException("no_user_login","用户登录信息不存在！");
		}
		String organId = woopayUser.getOrganId();
		bizContent.setOrganId(organId);
		return reStatisticsCollectMchMapper.transReportTrendqQueryList(bizContent);
	}

	/**
	 * 查询指定的文件记录信息
	 * @param downloadBillReqDto
	 * @return
	 */
	public R<DownloadBillRespDto> getDownloadUrl(DownloadBillReqDto downloadBillReqDto) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(StringUtils.isNotEmpty(downloadBillReqDto.getFileType()),"file_type",downloadBillReqDto.getFileType())
				.eq(StringUtils.isNotEmpty(downloadBillReqDto.getOrganId()),"organ_id",downloadBillReqDto.getOrganId())
				.eq(StringUtils.isNotEmpty(downloadBillReqDto.getBillDate()),"bill_date",downloadBillReqDto.getBillDate());
		ReOrganBillFileLog reOrganBillFileLog = reOrganBillFileLogMapper.selectOne(queryWrapper);
		if(reOrganBillFileLog == null){
//			throw new BoaException("BILL_FILE_NO_EXISTENT","对账文件不存在！");
			return R.failed("对账单文件不存在！");
		}
		String url = reconFileService.getFileUrl(fileBucket,reOrganBillFileLog.getBillFileName(),expireTime, Calendar.SECOND);
		DownloadBillRespDto respDto = new DownloadBillRespDto();
		respDto.setFileDownload(url);
		return R.ok(respDto);
	}

	/**
	 * 动态查询核心机构信息记录
	 * @param bizContent
	 * @return
	 */
	public List<CoreOrganInfo> queryOrganInfoList(OrganInfoReqDto bizContent) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.like("organ_id",bizContent.getInput());
		queryWrapper.like("name",bizContent.getInput());
		queryWrapper.eq(StringUtils.isNotEmpty(bizContent.getType()),"type",bizContent.getType());
		queryWrapper.eq("status","00");
		queryWrapper.orderByDesc("created_time");
		return coreOrganInfoMapper.selectList(queryWrapper);
	}

	/**
	 * 商户对账单列表查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	public IPage<ReMchBillFileLogRespDto> queryMerchantCheckAcctList(Page page, ReOrganFileLogReqDto bizContent){
		List<ReMchBillFileLogRespDto> targetBillData = new ArrayList<>();
		WoopayUser user = SecurityUtils.getUser();
		if(user == null){
			throw new BoaException("no_user_login","用户登录信息不存在！");
		}
		try {
			String orgType = user.getOrganType();
			String orgId = user.getOrganId();
			if(!OrganTypeEnum.PLATFORM.getType().equals(orgType)){
				bizContent.setOrganId(orgId);
			}
			// 查询商户对账单数据
			IPage<ReMchBillFileLogRespDto> respDtoIPage = reOrganBillFileLogMapper.selectReOrganBillFileLogRespDtoList(page,bizContent);
			// 日历模式下
			if(StringUtils.equals(bizContent.getQueryFlag(),"01")){
				// 日账单
				if(StringUtils.equals(bizContent.getFileType(), "01")){
					// 拆分账单日期查询范围
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
					Calendar cal = Calendar.getInstance();
					cal.setTime(sdf.parse(bizContent.getBillStartDate()));
					int count = 0;
					for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getDay(cal)) {
						String billDate = sdf.format(d);
						boolean isHandler = false;
						for(ReMchBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
							if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
								// 已生成
								billFileLog.setBillFlag("01");
								targetBillData.add(billFileLog);
								isHandler = true;
								break;
							}
						}
						// 没有找到对账单生成记录，需要判断是未生成还是当日无收支
						if(!isHandler){
							ReMchBillFileLogRespDto billFileLog = new ReMchBillFileLogRespDto();
							billFileLog.setBillDate(billDate);
							// 查询对账总流程进度
							QueryWrapper queryWrapper = new QueryWrapper();
							queryWrapper.eq("bill_date", billDate);
							ReProcessLog reProcessLog = reProcessLogMapper.selectOne(queryWrapper);
							if(null==reProcessLog || !(reProcessLog.getProcessNode().equals("50") && reProcessLog.getProcessStatus().equals("02"))){
								billFileLog.setBillFlag("02");
								targetBillData.add(billFileLog);
								continue;
							}
							// 查询订单对账明细结果，判断是否为无收支
							queryWrapper.eq("merchant_id", orgId);
							queryWrapper.notIn("order_type", "03");
							Integer total = reOrderDtlLogMapper.selectCount(queryWrapper);
							if(total==0){
								billFileLog.setBillFlag("03");
							} else {
								billFileLog.setBillFlag("02");
							}
							targetBillData.add(billFileLog);
						}
						count ++;
					}
					respDtoIPage.setTotal(count);
					respDtoIPage.setRecords(targetBillData);
				} else {
					// 月度账单
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
					Calendar cal = Calendar.getInstance();
					cal.setTime(sdf.parse(bizContent.getBillStartDate()));
					int count = 0;
					for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getMonth(cal)) {
						String billDate = sdf.format(d);
						boolean isHandler = false;
						for(ReMchBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
							if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
								// 已生成
								billFileLog.setBillFlag("01");
								targetBillData.add(billFileLog);
								isHandler = true;
								break;
							}
						}
						// 没有找到对账单生成记录，需要判断是未生成还是当日无收支
						if(!isHandler){
							ReMchBillFileLogRespDto billFileLog = new ReMchBillFileLogRespDto();
							billFileLog.setBillDate(billDate);

							QueryWrapper queryWrapper1 = new QueryWrapper();
							queryWrapper1.eq("organ_id",orgId);
							queryWrapper1.eq("bill_date",billDate);
							Integer total1 = reBillRecordLogService.count(queryWrapper1);

							// 查询订单对账明细结果，判断是否为无收支
							QueryWrapper queryWrapper = new QueryWrapper();
							queryWrapper.like("bill_date", billDate);
							queryWrapper.eq("merchant_id", orgId);
							Integer total = reOrderDtlLogMapper.selectCount(queryWrapper);
							if(total1>0 && total==0){
								billFileLog.setBillFlag("03");
							} else {
								billFileLog.setBillFlag("02");
							}
							targetBillData.add(billFileLog);
						}
						count ++;
					}
					respDtoIPage.setTotal(count);
					respDtoIPage.setRecords(targetBillData);
				}
			}
			return respDtoIPage;

		} catch (Exception e) {
			log.error("商户对账单列表查询失败！！！", e);
			throw new BoaException("query_unknow_error","查询处理失败！");
		}
	}

	/**
	 * 资方对账单列表查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	public IPage<ReFundBillFileLogRespDto> queryFundCheckAcctList(Page page, ReOrganFileLogReqDto bizContent){
		List<ReFundBillFileLogRespDto> targetBillData = new ArrayList<>();
		WoopayUser user = SecurityUtils.getUser();
		if(user == null){
			throw new BoaException("no_user_login","用户登录信息不存在！");
		}
		try {
			String orgType = user.getOrganType();
			String orgId = user.getOrganId();
			if(!OrganTypeEnum.PLATFORM.getType().equals(orgType)){
				bizContent.setOrganId(orgId);
			}
			IPage<ReFundBillFileLogRespDto> respDtoIPage = reStatisticsFundMapper.selectBillFileLogRespDtoList(page,bizContent);
			// 判断列表查询，还是日历查询
			if(StringUtils.equals(bizContent.getQueryFlag(),"01")){
				if(StringUtils.equals(bizContent.getFileType(), "01")){
					// 拆分账单日期查询范围
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
					Calendar cal = Calendar.getInstance();
					cal.setTime(sdf.parse(bizContent.getBillStartDate()));
					int count = 0;
					for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getDay(cal)) {
						String billDate = sdf.format(d);
						boolean isHandler = false;
						for(ReFundBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
							if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
								// 已生成
								billFileLog.setBillFlag("01");
								targetBillData.add(billFileLog);
								isHandler = true;
								break;
							}
						}
						// 没有找到对账单生成记录，需要判断是未生成还是当日无收支
						if(!isHandler){
							ReFundBillFileLogRespDto billFileLog = new ReFundBillFileLogRespDto();
							billFileLog.setBillDate(billDate);
							// 查询对账总流程进度
							QueryWrapper queryWrapper = new QueryWrapper();
							queryWrapper.eq("bill_date", billDate);
							ReProcessLog reProcessLog = reProcessLogMapper.selectOne(queryWrapper);
							if(null==reProcessLog || !(reProcessLog.getProcessNode().equals("50") && reProcessLog.getProcessStatus().equals("02"))){
								billFileLog.setBillFlag("02");
								targetBillData.add(billFileLog);
								continue;
							}
							queryWrapper.eq("organ_id", orgId);
							ReStatisticsFund reStatisticsFund = reStatisticsFundMapper.selectOne(queryWrapper);
							if(reStatisticsFund!=null
									&& Integer.valueOf(reStatisticsFund.getPayCnt())==0
									&& Integer.valueOf(reStatisticsFund.getRefundCnt())==0
									&& Integer.valueOf(reStatisticsFund.getRepayCnt())==0 ){
								billFileLog.setBillFlag("03");
							} else {
								billFileLog.setBillFlag("02");
							}
							targetBillData.add(billFileLog);
						}
						count ++;
					}
					// 封装
					respDtoIPage.setTotal(count);
					respDtoIPage.setRecords(targetBillData);
				} else {
					// 月度账单
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
					Calendar cal = Calendar.getInstance();
					cal.setTime(sdf.parse(bizContent.getBillStartDate()));
					int count = 0;
					for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getMonth(cal)) {
						String billDate = sdf.format(d);
						boolean isHandler = false;
						for(ReFundBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
							if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
								// 已生成
								billFileLog.setBillFlag("01");
								targetBillData.add(billFileLog);
								isHandler = true;
								break;
							}
						}
						// 没有找到对账单生成记录，需要判断是未生成还是当日无收支
						if(!isHandler){
							ReFundBillFileLogRespDto billFileLog = new ReFundBillFileLogRespDto();
							billFileLog.setBillDate(billDate);

							QueryWrapper queryWrapper1 = new QueryWrapper();
							queryWrapper1.eq("organ_id",orgId);
							queryWrapper1.eq("bill_date",billDate);
							Integer total1 = reBillRecordLogService.count(queryWrapper1);

							// 查询订单对账明细结果，判断是否为无收支
							/*QueryWrapper queryWrapper = new QueryWrapper();
							queryWrapper.like("bill_date", billDate);
							queryWrapper.eq("funder_id", orgId);
							Integer total = reOrderDtlLogMapper.selectCount(queryWrapper);
							if(total1>0 && total==0){
								billFileLog.setBillFlag("03");
							} else {
								billFileLog.setBillFlag("02");
							}*/
							ReStatisticsFund reStatisticsFund = reStatisticsFundMapper.selectOne(queryWrapper1);
							if(total1>0 && reStatisticsFund!=null
									&& Integer.valueOf(reStatisticsFund.getPayCnt())==0
									&& Integer.valueOf(reStatisticsFund.getRefundCnt())==0
									&& Integer.valueOf(reStatisticsFund.getRepayCnt())==0 ){
								billFileLog.setBillFlag("03");
							} else {
								billFileLog.setBillFlag("02");
							}
							targetBillData.add(billFileLog);
						}
						count ++;
					}
					respDtoIPage.setTotal(count);
					respDtoIPage.setRecords(targetBillData);
				}
			}
			return respDtoIPage;

		} catch (Exception e) {
			log.error("资方对账单列表查询失败！！！", e);
			throw new BoaException("query_unknow_error","查询处理失败！");
		}
	}

	/**
	 * 平台对账单列表查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	public IPage<RePlatBillFileLogRespDto> queryPlatCheckAcctList(Page page, ReOrganFileLogReqDto bizContent){
		WoopayUser user = SecurityUtils.getUser();
		if(user == null){
			throw new BoaException("no_user_login","用户登录信息不存在！");
		}
		try {
			// 查询平台对账单数据
			IPage<RePlatBillFileLogRespDto> respDtoIPage = reStatisticsPlatMapper.selectBillFileLogRespDtoList(page,bizContent);
			if(StringUtils.equals(bizContent.getQueryFlag(),"01")){
				List<RePlatBillFileLogRespDto> targetBillData = new ArrayList<>();
				if(StringUtils.equals(bizContent.getFileType(), "01")){
					// 拆分账单日期查询范围
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
					Calendar cal = Calendar.getInstance();
					cal.setTime(sdf.parse(bizContent.getBillStartDate()));
					int count = 0;
					for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getDay(cal)) {
						String billDate = sdf.format(d);
						boolean isHandler = false;
						for(RePlatBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
							if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
								// 已生成
								billFileLog.setBillFlag("01");
								targetBillData.add(billFileLog);
								isHandler = true;
								break;
							}
						}
						// 没有找到对账单生成记录，需要判断是未生成还是当日无收支
						if(!isHandler){
							RePlatBillFileLogRespDto billFileLog = new RePlatBillFileLogRespDto();
							billFileLog.setBillDate(billDate);
							// 查询对账总流程进度
							QueryWrapper queryWrapper = new QueryWrapper();
							queryWrapper.eq("bill_date", billDate);
							ReProcessLog reProcessLog = reProcessLogMapper.selectOne(queryWrapper);
							if(null==reProcessLog || !(reProcessLog.getProcessNode().equals("50") && reProcessLog.getProcessStatus().equals("02"))){
								billFileLog.setBillFlag("02");
								targetBillData.add(billFileLog);
								continue;
							}
							queryWrapper.eq("organ_id", user.getOrganId());
							ReStatisticsPlat reStatisticsPlat = reStatisticsPlatMapper.selectOne(queryWrapper);
							if(reStatisticsPlat!=null){
								billFileLog.setBillFlag("03");
							} else {
								billFileLog.setBillFlag("02");
							}
							targetBillData.add(billFileLog);
						}
						count ++;
					}
					respDtoIPage.setTotal(count);
					respDtoIPage.setRecords(targetBillData);
				} else {
					// 拆分账单日期查询范围
					SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
					Calendar cal = Calendar.getInstance();
					cal.setTime(sdf.parse(bizContent.getBillStartDate()));
					int count = 0;
					for (long d = cal.getTimeInMillis(); d <= sdf.parse(bizContent.getBillEndDate()).getTime(); d = getMonth(cal)) {
						String billDate = sdf.format(d);
						boolean isHandler = false;
						for(RePlatBillFileLogRespDto billFileLog : respDtoIPage.getRecords()){
							if(StringUtils.equals(billFileLog.getBillDate(), billDate)){
								// 已生成
								billFileLog.setBillFlag("01");
								targetBillData.add(billFileLog);
								isHandler = true;
								break;
							}
						}
						// 没有找到对账单生成记录，需要判断是未生成还是当日无收支
						if(!isHandler){
							RePlatBillFileLogRespDto billFileLog = new RePlatBillFileLogRespDto();
							billFileLog.setBillDate(billDate);
							QueryWrapper queryWrapper1 = new QueryWrapper();
							queryWrapper1.eq("organ_id",user.getOrganId());
							queryWrapper1.eq("bill_date",billDate);
							Integer total1 = reBillRecordLogService.count(queryWrapper1);

							// 查询订单对账明细结果，判断是否为无收支
							QueryWrapper queryWrapper = new QueryWrapper();
							queryWrapper.like("bill_date", billDate);
							Integer total = reOrderDtlLogMapper.selectCount(queryWrapper);
							if(total1>0 && total==0){
								billFileLog.setBillFlag("03");
							} else {
								billFileLog.setBillFlag("02");
							}
							targetBillData.add(billFileLog);
						}
						count ++;
					}
					respDtoIPage.setTotal(count);
					respDtoIPage.setRecords(targetBillData);
				}
			}
			return respDtoIPage;

		} catch (Exception e) {
			log.error("平台对账单列表查询失败！！！", e);
			throw new BoaException("query_unknow_error","查询处理失败！");
		}
	}

}
