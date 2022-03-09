package com.sunyard.woopay.service.recon.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.dto.req.ReCheckAcctDealReqDto;
import com.sunyard.woopay.data.dto.req.ReOrderDtlLogReqDto;
import com.sunyard.woopay.data.dto.req.ReOrganFileLogReqDto;
import com.sunyard.woopay.data.dto.req.ReProcessReqDto;
import com.sunyard.woopay.data.dto.resp.ReProcessRespDto;
import com.sunyard.woopay.data.dto.resp.TransReportRespDto;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.data.mapper.*;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.ReGalleryRsltDtlErrorService;
import com.sunyard.woopay.service.recon.service.ReHandlerErrorLogService;
import com.sunyard.woopay.service.recon.service.ReconFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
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

	@Value("${oss.bucketName}")
	private String fileBucket;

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
	public Page<ReGalleryRsltDtlError> queryChnCheckAcctErrResultDetailList(Page page, ReGalleryRsltDtlError bizContent) {
		//查询对账异常状态的记录
		bizContent.setHandlerStatus("03");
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
//		userId = SecurityUtils.getUser().getId().toString();
		//组装对账错误记录表信息
		ReHandlerErrorLog reHandlerErrorLog = packageReHandlerErrorLogByChn(reGalleryRsltDtlError,userId);
		saveReHandlerErrorLog(reHandlerErrorLog);
		return reGalleryRsltDtlErrorService.updateById(reGalleryRsltDtlError);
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
	public IPage<ReOrderDtlLog> queryOrderCheckAcctErrResultDetailList(Page page, ReOrderDtlLogReqDto bizContent) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(bizContent.getProcessId()!=null,"process_id",bizContent.getProcessId())
				.ge(bizContent.getBillStartDate()!=null,"bill_date",bizContent.getBillStartDate())
				.lt(bizContent.getBillEndDate()!=null,"bill_date",bizContent.getBillEndDate())
				.eq(bizContent.getHandlerStatus()!=null,"handler_status",bizContent.getHandlerStatus())
				.eq(bizContent.getOrderId()!=null,"order_id",bizContent.getOrderId())
				.eq(bizContent.getOrderType()!=null,"order_type",bizContent.getOrderType())
				.orderByDesc("created_time");
		return reOrderDtlLogMapper.selectPage(page,queryWrapper);
	}

	/**
	 * 订单对账异常结果明细处理
	 * @param reCheckAcctDealReqDto
	 * @return
	 */
	public int dealOrderCheckAcctErrResultDetail(ReCheckAcctDealReqDto reCheckAcctDealReqDto){
		//获取登录的用户信息
		String userId = "";
//		userId = SecurityUtils.getUser().getId().toString();
		ReOrderDtlLog reOrderDtlLog = reOrderDtlLogMapper.selectById(reCheckAcctDealReqDto.getOrderDtlId());
		reOrderDtlLog.setHandlerStatus(reCheckAcctDealReqDto.getHandlerStatus());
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

	/**
	 * 商户对账单列表查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	public IPage<ReOrganBillFileLog> queryMerchantCheckAcctList(Page page, ReOrganFileLogReqDto bizContent) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(StringUtils.isNotEmpty(bizContent.getFileType()),"file_type",bizContent.getFileType())
				.ge(StringUtils.isNotEmpty(bizContent.getBillStartDate()),"bill_date",bizContent.getBillStartDate())
				.lt(StringUtils.isNotEmpty(bizContent.getBillEndDate()),"bill_date",bizContent.getBillEndDate())
				.orderByDesc("created_time");
		return reOrganBillFileLogMapper.selectPage(page,queryWrapper);
	}

	/**
	 * 商户对账单文件下载
	 * @param billFileName
	 * @return
	 */
	public void downLoadMerchantCheckAcctFile(String billFileName,HttpServletResponse response) {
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
	 * 交易统计及趋势列表查询接口
	 * @param bizContent
	 * @return
	 */
	public List<TransReportRespDto> transReportTrendqQueryList(ReOrganFileLogReqDto bizContent) {
		return reOrganBillFileLogMapper.transReportTrendqQueryList(bizContent);
	}
}
