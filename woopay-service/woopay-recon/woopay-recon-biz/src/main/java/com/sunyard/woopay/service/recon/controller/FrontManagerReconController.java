package com.sunyard.woopay.service.recon.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.recon.dto.req.ReOrderDtlLogReqDto;
import com.sunyard.woopay.service.recon.dto.req.ReOrganFileLogReqDto;
import com.sunyard.woopay.service.recon.dto.req.ReProcessReqDto;
import com.sunyard.woopay.service.recon.entity.ReGalleryRsltDtlError;
import com.sunyard.woopay.service.recon.manager.FrontManagerReconManager;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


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

	private FrontManagerReconManager frontManagerReconManager;

	/**
	 * 对账流程查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	@Inner(false)
	@RequestMapping("/reprocessList/queryPage")
	public R queryReprocessList(Page page, ReProcessReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryReprocessList(page,bizContent));
	}

	/**
	 * 通道对账异常结果明细查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	@Inner(false)
	@RequestMapping("/chnCheckAcctErrResultDetail/queryPage")
	public R queryChnCheckAcctErrResultDetailList(Page page, ReGalleryRsltDtlError bizContent) {
		return R.ok(frontManagerReconManager.queryChnCheckAcctErrResultDetailList(page,bizContent));
	}

	/**
	 * 通道对账异常结果明细处理接口
	 * @param id
	 * @param handlerStatus
	 * @return
	 */
	@Inner(false)
	@RequestMapping("chnCheckAcctErrResultDetail/deal")
	public R dealChnCheckAcctErrResultDetail(String id,String handlerStatus) {
		return R.ok(frontManagerReconManager.dealChnCheckAcctErrResultDetail(id,handlerStatus));
	}

	/**
	 * 订单对账异常结果明细查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	@Inner(false)
	@RequestMapping("/orderCheckAcctErrResultDetailList/queryPage")
	public R queryOrderCheckAcctErrResultDetailList(Page page, ReOrderDtlLogReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryOrderCheckAcctErrResultDetailList(page,bizContent));
	}

	/**
	 * 订单对账异常结果明细处理接口
	 * @param id
	 * @param handlerStatus
	 * @return
	 */
	@Inner(false)
	@RequestMapping("/orderCheckAcctErrResultDetail/deal")
	public R dealOrderCheckAcctErrResultDetail(String id,String handlerStatus) {
		return R.ok(frontManagerReconManager.dealOrderCheckAcctErrResultDetail(id,handlerStatus));
	}

	/**
	 * 商户对账单列表查询
	 * @param page
	 * @param bizContent
	 * @return
	 */
	@Inner(false)
	@RequestMapping("/merchantCheckAcctList/queryPage")
	public R queryMerchantCheckAcctList(Page page, ReOrganFileLogReqDto bizContent) {
		return R.ok(frontManagerReconManager.queryMerchantCheckAcctList(page,bizContent));
	}


	/**
	 * 商户对账单文件下载
	 * @param billFileName
	 * @return
	 */
	@Inner(false)
	@RequestMapping("/merchantCheckAcctFile/downLoad")
	public R downLoadMerchantCheckAcctFile(String billFileName) {
		return R.ok(frontManagerReconManager.downLoadMerchantCheckAcctFile(billFileName));
	}


}
