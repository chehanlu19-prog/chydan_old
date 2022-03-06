package com.sunyard.woopay.service.recon.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.service.recon.dto.req.ReOrderDtlLogReqDto;
import com.sunyard.woopay.service.recon.dto.req.ReOrganFileLogReqDto;
import com.sunyard.woopay.service.recon.dto.req.ReProcessReqDto;
import com.sunyard.woopay.service.recon.dto.resp.ReProcessRespDto;
import com.sunyard.woopay.service.recon.entity.*;
import com.sunyard.woopay.service.recon.mapper.ReGalleryRsltDtlErrorMapper;
import com.sunyard.woopay.service.recon.mapper.ReOrderDtlLogMapper;
import com.sunyard.woopay.service.recon.mapper.ReOrganFileLogMapper;
import com.sunyard.woopay.service.recon.mapper.ReProcessDtlLogMapper;
import com.sunyard.woopay.service.recon.service.ReHandlerErrorLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;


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
	private ReProcessDtlLogMapper reProcessDtlLogMapper;

	@Autowired
	private ReGalleryRsltDtlErrorMapper reGalleryRsltDtlErrorMapper;

	@Autowired
	private ReOrderDtlLogMapper reOrderDtlLogMapper;

	@Autowired
	private ReOrganFileLogMapper reOrganFileLogMapper;

	@Autowired
	private ReHandlerErrorLogService reHandlerErrorLogService;

	@Autowired
	private OssService ossService;

	@Value("${fileBucket.acctStatement.url}")
	private String fileBucket;

	/**
	 * 对账流程查询
	 * @param page
	 * @param reProcessReqDto
	 * @return
	 */
	public IPage<ReProcessRespDto> queryReprocessList(Page page, ReProcessReqDto reProcessReqDto) {
		IPage<ReProcessRespDto> iPage = reProcessDtlLogMapper.queryReprocessList(page,reProcessReqDto);
		return iPage;
	}

	/**
	 * 通道对账异常结果明细查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	public IPage<ReGalleryRsltDtlError> queryChnCheckAcctErrResultDetailList(Page page, ReGalleryRsltDtlError bizContent) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(bizContent.getGalleryDtlErrId()!=null,"gallery_dtl_err_id",bizContent.getGalleryDtlErrId())
				.eq(bizContent.getProcessId()!=null,"process_id",bizContent.getProcessId())
				.eq(bizContent.getOrderId()!=null,"order_id",bizContent.getOrderId())
				.eq(bizContent.getOrderType()!=null,"order_type",bizContent.getOrderType())
				.orderByDesc("created_time");
		return reGalleryRsltDtlErrorMapper.selectPage(page,queryWrapper);
	}

	/**
	 * 通道对账异常结果明细处理
	 * @param id
	 * @param handlerStatus
	 * @return
	 */
	public int dealChnCheckAcctErrResultDetail(String id, String handlerStatus) {
		ReGalleryRsltDtlError reGalleryRsltDtlError = reGalleryRsltDtlErrorMapper.selectById(id);
		reGalleryRsltDtlError.setHandlerStatus(handlerStatus);
		//获取登录的用户信息
		String userId = SecurityUtils.getUser().getId().toString();
		ReHandlerErrorLog reHandlerErrorLog = packageReHandlerErrorLogByChn(reGalleryRsltDtlError,userId);
		saveReHandlerErrorLog(reHandlerErrorLog);
		return reGalleryRsltDtlErrorMapper.updateById(reGalleryRsltDtlError);
	}

	private ReHandlerErrorLog packageReHandlerErrorLogByChn(ReGalleryRsltDtlError reGalleryRsltDtlError, String userId) {
		ReHandlerErrorLog reHandlerErrorLog = new ReHandlerErrorLog();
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
	public IPage<ReOrderDtlLog> queryOrderCheckAcctErrResultDetailList(Page page, ReOrderDtlLogReqDto bizContent) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(bizContent.getProcessId()!=null,"gallery_dtl_err_id",bizContent.getProcessId())
				.ge(bizContent.getBillStartDate()!=null,"bill_date",bizContent.getBillStartDate())
				.le(bizContent.getBillEndDate()!=null,"bill_date",bizContent.getBillEndDate())
				.eq(bizContent.getHandlerStatus()!=null,"process_id",bizContent.getHandlerStatus())
				.eq(bizContent.getOrderId()!=null,"order_id",bizContent.getOrderId())
				.eq(bizContent.getOrderType()!=null,"order_type",bizContent.getOrderType())
				.orderByDesc("created_time");
		return reOrderDtlLogMapper.selectPage(page,queryWrapper);
	}

	/**
	 * 订单对账异常结果明细处理
	 * @param id
	 * @param handlerStatus
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public int dealOrderCheckAcctErrResultDetail(String id, String handlerStatus){
		//获取登录的用户信息
		String userId = SecurityUtils.getUser().getId().toString();
		ReOrderDtlLog reOrderDtlLog = reOrderDtlLogMapper.selectById(id);
		reOrderDtlLog.setHandlerStatus(handlerStatus);
		ReHandlerErrorLog reHandlerErrorLog = packageReHandlerErrorLogByOrder(reOrderDtlLog,userId);
		saveReHandlerErrorLog(reHandlerErrorLog);
		return reOrderDtlLogMapper.updateById(reOrderDtlLog);
	}

	/**
	 * 组装异常差错处理记录信息
	 * @param reOrderDtlLog
	 * @param userId
	 * @return
	 */
	private ReHandlerErrorLog packageReHandlerErrorLogByOrder(ReOrderDtlLog reOrderDtlLog, String userId) {
		ReHandlerErrorLog reHandlerErrorLog = new ReHandlerErrorLog();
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

	/**
	 * 商户对账单列表查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	public IPage<ReOrganFileLog> queryMerchantCheckAcctList(Page page, ReOrganFileLogReqDto bizContent) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(bizContent.getFileType()!=null,"file_type",bizContent.getFileType())
				.ge(bizContent.getBillStartDate()!=null,"bill_date",bizContent.getBillStartDate())
				.le(bizContent.getBillEndDate()!=null,"bill_date",bizContent.getBillEndDate())
				.orderByDesc("created_time");
		return reOrganFileLogMapper.selectPage(page,queryWrapper);
	}

	/**
	 * 商户对账单文件下载
	 * @param billFileName
	 * @return
	 */
	public InputStream downLoadMerchantCheckAcctFile(String billFileName) {

//		ReDownloadBillLog reDownloadBillLog = packageReDownloadBillLog();
//		InputStream inputStream = ossService.loadStream(fileBucket,billFileId);
		return null;
	}


	/**
	 * 保存异常差错处理记录信息
	 * @param reHandlerErrorLog
	 * @return
	 */
	private boolean saveReHandlerErrorLog(ReHandlerErrorLog reHandlerErrorLog){
		return reHandlerErrorLogService.save(reHandlerErrorLog);
	}

}
