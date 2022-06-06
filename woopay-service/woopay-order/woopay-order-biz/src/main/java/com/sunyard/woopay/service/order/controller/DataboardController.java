package com.sunyard.woopay.service.order.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.po.CusumQueryReqDto;
import com.sunyard.woopay.data.po.TrxQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.DataboradUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayResultnNotifyReqDto;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardFinanceReqDto;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardMchDetailReqDto;
import com.sunyard.woopay.service.order.manager.DataboardFinanceControlManager;
import com.sunyard.woopay.service.order.manager.DataboardManager;
import com.sunyard.woopay.service.order.manager.DataboardMchDetailManager;
import com.sunyard.woopay.service.order.service.DataboardCusumService;
import com.sunyard.woopay.service.order.service.DataboardTrxService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

/**
 * @description:数据看板管理
 * @author: ali.lv
 * @create: 2022/5/6 5:48 下午
 **/
@RestController
@AllArgsConstructor
@RequestMapping("/databoard")
@Api(value = "databoard", tags = "数据看板管理")
@Slf4j
public class DataboardController {

	@Autowired
	private DataboardManager databoardManager;
	@Autowired
	private DataboardMchDetailManager databoardMchDetailManager;
	@Autowired
	private DataboardFinanceControlManager financeControlManager;

	@Autowired
	private DataboardCusumService databoardCusumService;

	@Autowired
	private DataboardTrxService databoardTrxService;

	/**
	 * 保存或更新看板数据
	 */
	@Inner(value = false)
	@ApiOperation(value = "保存或更新看板数据", notes = "保存或更新看板数据")
	@PostMapping(value = "/saveOrUpdate")
	public R saveOrUpdateDataBoard(@RequestBody DataboradUpdateReqDto req) {
		log.info("保存或更新看板数据请求参数:{}", JSON.toJSON(req));
		return databoardManager.saveOrUpdateDataBoard(req);
	}

	/**
	 * 累计看板查询
	 */
	@ApiOperation(value = "累计看板查询", notes = "累计看板查询")
	@GetMapping(value = "/cusum/query")
	@PreAuthorize("@pms.hasPermission('cusum_query_view')" )
	public Rresult cusumQuery(Page page, CusumQueryReqDto req) {
		log.info("累计看板查询请求参数:{}", JSON.toJSON(req));
		return Rresult.ok(databoardCusumService.cusumQuery(page, req));
	}

	/**
	 * 累计看板导出
	 */
//	@Inner(value = false)
	@ApiOperation(value = "累计看板导出", notes = "累计看板导出")
	@GetMapping(value = "/cusum/export")
	@PreAuthorize("@pms.hasPermission('cusum_query_export')" )
	public void cusumExport(CusumQueryReqDto req,HttpServletResponse httpServletResponse) {
		log.info("累计看板导出请求参数:{}", JSON.toJSON(req));
		databoardManager.cusumExport(req,httpServletResponse);
	}

	/**
	 * 累计看板环比数据查询
	 */
//	@Inner(value = false)
	@ApiOperation(value = "累计看板环比数据查询", notes = "累计看板环比数据查询")
	@GetMapping(value = "/cusum/compare")
	@PreAuthorize("@pms.hasPermission('cusum_compare_view')" )
	public Rresult cusumCompare(CusumQueryReqDto req) {
		log.info("累计看板环比数据查询请求参数:{}", JSON.toJSON(req));
		if(null == req.getCusumStartDate()){
			return Rresult.failed("查询日期为空");
		}
		return Rresult.ok(databoardCusumService.cusumCompare(req));
	}

	/**
	 * 交易看板查询
	 */
	@ApiOperation(value = "交易看板查询", notes = "交易看板查询")
	@GetMapping(value = "/trx/query")
	@PreAuthorize("@pms.hasPermission('trx_query_view')" )
	public Rresult cusumQuery(Page page, TrxQueryReqDto req) {
		log.info("交易看板查询请求参数:{}", JSON.toJSON(req));
		return Rresult.ok(databoardTrxService.trxQuery(page, req));
	}

	/**
	 * 交易看板导出
	 */
	@Inner(value = false)
	@ApiOperation(value = "交易看板导出", notes = "交易看板导出")
	@GetMapping(value = "/trx/export")
	@PreAuthorize("@pms.hasPermission('trx_query_export')" )
	public void cusumExport(TrxQueryReqDto req, HttpServletResponse response) {
		log.info("交易看板导出请求参数:{}", JSON.toJSON(req));
		databoardManager.trxExport(req,response);
	}

	/**
	 * 商户明细看板列表查询
	 */
	@ApiOperation(value = "商户明细看板列表查询", notes = "商户明细看板列表查询")
	@GetMapping("/mchDetail/query")
	@PreAuthorize("@pms.hasPermission('mchDetail_query_view')")
	public Rresult queryMchDetail(Page page, QueryDataBoardMchDetailReqDto req) {
		log.info("金融监控看板列表查询:{}", JSON.toJSON(req));
		return Rresult.ok(databoardMchDetailManager.queryMchDetail(page, req));
	}

	/**
	 * 商户明细看板列表导出
	 */
//	@Inner(value = false)
	@ApiOperation(value = "商户明细看板列表导出", notes = "商户明细看板列表导出")
	@GetMapping("/mchDetail/export")
	@PreAuthorize("@pms.hasPermission('mchDetail_query_export')")
	public void mchDetailExport(QueryDataBoardMchDetailReqDto req,HttpServletResponse response) {
		log.info("商户明细看板列表导出:{}", JSON.toJSON(req));
		databoardMchDetailManager.mchDetailExport(req,response);
	}

	/**
	 * 商户资产看板
	 */
	@ApiOperation(value = "商户明细看板列表查询", notes = "商户明细看板列表查询")
	@GetMapping("/mchAssets/query")
	@PreAuthorize("@pms.hasPermission('mchAssets_query_view')")
	public Rresult queryMchAssets(Page page, QueryDataBoardMchDetailReqDto req) {
		log.info("金融监控看板列表查询:{}", JSON.toJSON(req));
		return Rresult.ok(databoardMchDetailManager.queryMchAssets(page, req));
	}
	/**
	 * 商户资产看板导出
	 */
//	@Inner(value = false)
	@ApiOperation(value = "商户资产看板导出", notes = "商户资产看板导出")
	@GetMapping("/mchAssets/export")
	@PreAuthorize("@pms.hasPermission('mchAssets_query_export')")
	public void mchAssetsExport(QueryDataBoardMchDetailReqDto req,HttpServletResponse response) {
		log.info("金融监控看板列表查询:{}", JSON.toJSON(req));
		databoardMchDetailManager.mchAssetsExport(req,response);
	}

	/**
	 * 金融监控看板列表查询
	 */
//	@Inner(value = false)
	@ApiOperation(value = "金融监控看板列表查询", notes = "金融监控看板列表查询")
	@GetMapping("/financeControl/query")
	@PreAuthorize("@pms.hasPermission('financeControl_query_view')")
	public Rresult queryFinanceControl(Page page, QueryDataBoardFinanceReqDto req) {
		log.info("金融监控看板列表查询:{}", JSON.toJSON(req));
		return Rresult.ok(financeControlManager.queryFinanceControl(page, req));
	}

	/**
	 * 金融监控看板列表导出
	 */
//	@Inner(value = false)
	@ApiOperation(value = "金融监控看板列表导出", notes = "金融监控看板列表导出")
	@GetMapping("/financeControl/export")
	@PreAuthorize("@pms.hasPermission('financeControl_query_export')")
	public void queryFinanceControlExport(QueryDataBoardFinanceReqDto req,HttpServletResponse response) {
		log.info("金融监控看板列表导出:{}", JSON.toJSON(req));
		financeControlManager.queryFinanceControlExport(req,response);
	}

	@Inner(value = false)
	@PostMapping("/test")
	public void test(@RequestBody PayResultnNotifyReqDto reqDto) {
		databoardManager.repayUpdate(reqDto);
	}
}
