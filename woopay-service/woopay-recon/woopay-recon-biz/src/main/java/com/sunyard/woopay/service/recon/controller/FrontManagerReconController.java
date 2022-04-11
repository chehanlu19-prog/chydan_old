package com.sunyard.woopay.service.recon.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.dto.req.*;
import com.sunyard.woopay.service.recon.dto.DownloadBillReqDto;
import com.sunyard.woopay.service.recon.dto.DownloadBillRespDto;
import com.sunyard.woopay.service.recon.manager.FrontManagerReconManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;


/**
 * @author wd
 * @program: woopay
 * @description: 前端对账管理部分功能接口
 * @date 2022-03-04 15:38:30
 * @Version 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/reconciliation" )
@Api(value = "reconciliation", tags = "对账管理端服务")
public class FrontManagerReconController {

	@Autowired
	private FrontManagerReconManager frontManagerReconManager;

	/**
	 * 对账流程分页查询
	 * @param page 分页对象
	 * @param bizContent 对账进度请求参数
	 * @return
	 */
	@ApiOperation(value = "分页查询对账进度", notes = "分页查询对账进度")
	@GetMapping("/reprocessList/queryPage" )
	@PreAuthorize("@pms.hasPermission('generator_reprocesslog_view')" )
	public R getReProcessLogPage(Page page, ReProcessReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryReprocessList(page,bizContent));
	}


	/**
	 * 分页查询通道对账异常结果
	 * @param page 分页对象
	 * @param bizContent 通道对账异常结果明细请求参数
	 * @return
	 */
	@ApiOperation(value = "分页查询通道对账异常结果", notes = "分页查询通道对账异常结果")
	@GetMapping("/chnCheckAcctErrResultDetail/queryPage" )
	@PreAuthorize("@pms.hasPermission('generator_regalleryerror_view')" )
	public R getReGalleryRsltDtlErrorPage(Page page, ReGalleryErrReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryChnCheckAcctErrResultDetailList(page,bizContent));
	}


	/**
	 * 通道对账异常结果明细处理接口
	 * @param bizContent 请求参数
	 * @return R
	 */
	@ApiOperation(value = "修改通道对账异常结果明细表", notes = "通道对账异常结果明细处理接口")
	@SysLog("通道对账异常结果明细处理接口" )
	@PutMapping("/chnCheckAcctErrResultDetail/deal")
	@PreAuthorize("@pms.hasPermission('generator_regalleryerror_edit')" )
	public R dealChnCheckAcctErrResultDetail(ReCheckAcctDealReqDto bizContent) {
		return R.ok(frontManagerReconManager.dealChnCheckAcctErrResultDetail(bizContent));
	}

	/**
	 * 订单对账异常结果明细分页查询
	 * @param page 分页对象
	 * @param bizContent 请求参数
	 * @return
	 */
	@ApiOperation(value = "订单对账异常结果明细分页查询", notes = "订单对账异常结果明细分页查询")
	@GetMapping("/orderCheckAcctErrResultDetailList/queryPage" )
	@PreAuthorize("@pms.hasPermission('generator_reorderplatdata_view')" )
	public R getReOrderPlatDataPage(Page page, ReOrderDtlLogReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryOrderCheckAcctErrResultDetailList(page,bizContent));
	}


	/**
	 * 订单对账异常结果明细处理接口
	 * @param bizContent 平台订单数据表
	 * @return R
	 */
	@ApiOperation(value = "订单对账异常结果明细处理", notes = "订单对账异常结果明细处理")
	@SysLog("修改平台订单数据表" )
	@PutMapping("/orderCheckAcctErrResultDetail/deal")
	@PreAuthorize("@pms.hasPermission('generator_reorderplatdata_edit')" )
	public R dealOrderCheckAcctErrResultDetail(@RequestBody ReCheckAcctDealReqDto bizContent) {
		return R.ok(frontManagerReconManager.dealOrderCheckAcctErrResultDetail(bizContent));
	}

	/**
	 * 对账单文件下载链接获取
	 * @param downloadBillReqDto
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/billFile/getDownloadUrl")
	public R<DownloadBillRespDto> getDownloadUrl(@RequestBody DownloadBillReqDto downloadBillReqDto) {
		return frontManagerReconManager.getDownloadUrl(downloadBillReqDto);
	}


	/**
	 * 对账单文件下载
	 * @param billFileName
	 * @return
	 */
	@SysLog("对账单文件下载" )
	@ApiOperation(value = "对账单文件下载", notes = "对账单文件下载")
	@GetMapping("/checkAcctFile/downLoad/{billFileName}")
	@PreAuthorize("@pms.hasPermission('recon_billfilelog_download')" )
	public void downLoadMerchantCheckAcctFile(@PathVariable String billFileName, HttpServletResponse response) {
		frontManagerReconManager.downLoadCheckAcctFile(billFileName,response);
	}

	/**
	 * 交易统计
	 * @param bizContent 请求参数
	 * @return
	 */
	@ApiOperation(value = "交易统计", notes = "交易统计")
	@GetMapping("/transReportTrend/sum" )
	@PreAuthorize("@pms.hasPermission('recon_transReportTrend_view')" )
	public R transReportTrendqSum(ReOrganFileLogReqDto bizContent) {
		return R.ok(frontManagerReconManager.transReportTrendqSum(bizContent));
	}

	/**
	 * 交易趋势列表查询接口
	 * @param bizContent 请求参数
	 * @return
	 */
	@ApiOperation(value = "交易统计查询", notes = "交易统计查询列表")
	@GetMapping("/transReportTrend/queryList" )
	@PreAuthorize("@pms.hasPermission('recon_transReportTrend_view')" )
	public R transReportTrendqQueryList(ReOrganFileLogReqDto bizContent) {
		return R.ok(frontManagerReconManager.transReportTrendqQueryList(bizContent));
	}

	/**
	 * 动态模糊查询机构信息
	 * @param bizContent 请求参数
	 * @return
	 */
	@ApiOperation(value = "动态模糊查询机构信息", notes = "动态模糊查询机构信息")
	@GetMapping("/organInfos/queryList" )
	public R queryOrganInfoList(OrganInfoReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryOrganInfoList(bizContent));
	}

	/**
	 * 分页查询商户对账单列表
	 * @param page 分页对象
	 * @param bizContent 请求参数
	 * @return
	 */
//	@Inner(value = false)
	@ApiOperation(value = "分页查询商户对账单列表", notes = "分页查询商户对账单列表")
	@GetMapping("/merchantCheckAcctList/queryPage" )
	@PreAuthorize("@pms.hasPermission('recon_reorganbillfilelog_view')" )
	public R getReOrganFileLogPage(Page page, ReOrganFileLogReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryMerchantCheckAcctList(page,bizContent));
	}

	/**
	 * 分页查询资方对账单列表
	 * @param page 分页对象
	 * @param bizContent 请求参数
	 * @return
	 */
//	@Inner(value = false)
	@ApiOperation(value = "分页查询资方对账单列表", notes = "分页查询资方对账单列表")
	@GetMapping("/fundCheckAcctList/queryPage" )
	@PreAuthorize("@pms.hasPermission('recon_reorganbillfilelog_view')" )
	public R getFundBillFilePage(Page page, ReOrganFileLogReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryFundCheckAcctList(page,bizContent));
	}

	/**
	 * 分页查询平台对账单列表
	 * @param page 分页对象
	 * @param bizContent 请求参数
	 * @return
	 */
//	@Inner(value = false)
	@ApiOperation(value = "分页查询平台对账单列表", notes = "分页查询平台对账单列表")
	@GetMapping("/platCheckAcctList/queryPage" )
	@PreAuthorize("@pms.hasPermission('recon_reorganbillfilelog_view')" )
	public R getPlatBillFilePage(Page page, ReOrganFileLogReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryPlatCheckAcctList(page,bizContent));
	}

}
