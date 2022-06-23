package com.sunyard.woopay.service.order.manager;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchAssetsListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchAssetsRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchDetailListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchDetailRespDto;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardMchDetailReqDto;
import com.sunyard.woopay.service.order.dto.resp.MchAssetsExportRespDto;
import com.sunyard.woopay.service.order.dto.resp.MchDetailExportRespDto;
import com.sunyard.woopay.service.order.service.DataboardMchDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @version 1.0
 * @Description 商户看板查询
 * @Author: lvzhen
 * @Date: 2022/5/9 16:01
 */
@Slf4j
@Service
public class DataboardMchDetailManager {

	@Autowired
	private DataboardMchDetailService databoardMchDetailService;

	/**
	 * 查询商户明细看板
	 *
	 * @param reqDto
	 * @return
	 */
	public QueryMchDetailRespDto queryMchDetail(Page page, QueryDataBoardMchDetailReqDto reqDto) {
		return databoardMchDetailService.queryMchDetail(page, reqDto);
	}

	/**
	 * 查询商户资产看板
	 *
	 * @param reqDto
	 * @return
	 */
	public QueryMchAssetsRespDto queryMchAssets(Page page, QueryDataBoardMchDetailReqDto reqDto) {
		return databoardMchDetailService.queryMchAssets(page, reqDto);
	}

	/**
	 * 商户明细导出
	 * @param reqDto
	 * @param response
	 */
	public void mchDetailExport(QueryDataBoardMchDetailReqDto reqDto , HttpServletResponse response){
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "商户明细看板" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			Page page = new Page();
			page.setCurrent(1L);
			page.setSize(1000L);
			QueryMchDetailRespDto respDto = databoardMchDetailService.queryMchDetail(page, reqDto);
			log.info("商户明细导出结果,共{}条记录！", respDto.getTotal());
			List<MchDetailExportRespDto> respDtos = new ArrayList<>();
			if(respDto.getTotal()>0){
				for (QueryMchDetailListRespDto mchDetailRespPo :respDto.getList()){
					MchDetailExportRespDto  mchDetailExportRespDto = new MchDetailExportRespDto();
					BeanUtils.copyProperties(mchDetailRespPo,mchDetailExportRespDto);
					if(null != mchDetailRespPo.getRakeBakeFee()){
						mchDetailExportRespDto.setRakeBakeFee(mchDetailRespPo.getRakeBakeFee()+"%");
					}else{
						mchDetailExportRespDto.setRakeBakeFee("-");
					}
					if(null != mchDetailRespPo.getServiceFee()){
						mchDetailExportRespDto.setServiceFee(mchDetailRespPo.getServiceFee()+"%");
					}else{
						mchDetailExportRespDto.setServiceFee("-");
					}
					mchDetailExportRespDto.setMchDetailDate(mchDetailRespPo.getMchDetailDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
					mchDetailExportRespDto.setPayTotalAmt(String.valueOf(mchDetailRespPo.getPayTotalAmt()));
					mchDetailExportRespDto.setRefundTotalAmt(String.valueOf(mchDetailRespPo.getRefundTotalAmt()));
					mchDetailExportRespDto.setServiceFeeIncome(String.valueOf(mchDetailRespPo.getServiceFeeIncome()));
					mchDetailExportRespDto.setCustUnitPrice(String.valueOf(mchDetailRespPo.getCustUnitPrice()));
					respDtos.add(mchDetailExportRespDto);
				}
			}
			EasyExcel.write(response.getOutputStream(), MchDetailExportRespDto.class).autoCloseStream(Boolean.TRUE).sheet("商户资产看板")
					.doWrite(respDtos);
		} catch (Exception e) {
			// 重置response
			log.error("数据导出异常报错！",e);
			response.reset();
			response.setContentType("application/json");
			response.setCharacterEncoding("utf-8");
			Map<String, String> map = new HashMap<>();
			map.put("code", "FAIL");
			map.put("msg", "导出文件失败" + e.getMessage());
			map.put("data", "");
			try {
				response.getWriter().println(JSON.toJSONString(map));
			} catch (IOException ioException) {
				log.error("发生异常,{}", ioException.getMessage());
			}
		}

	}

	/**
	 * 商户资产看板导出
	 * @param reqDto
	 * @param response
	 */
	public void mchAssetsExport(QueryDataBoardMchDetailReqDto reqDto , HttpServletResponse response){
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "商户资产看板" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			Page page = new Page();
			page.setCurrent(1L);
			page.setSize(1000L);
			QueryMchAssetsRespDto respDto = databoardMchDetailService.queryMchAssets(page, reqDto);
			log.info("商户资产看板导出结果,共{}条记录！", respDto.getTotal());
			List<MchAssetsExportRespDto> respDtos = new ArrayList<>();
			if(respDto.getTotal()>0){
				for (QueryMchAssetsListRespDto mchAssetsRespPo :respDto.getList()){
					MchAssetsExportRespDto  mchAssetsExportRespDto = new MchAssetsExportRespDto();
					BeanUtils.copyProperties(mchAssetsRespPo,mchAssetsExportRespDto);
					mchAssetsExportRespDto.setMchDetailDate(mchAssetsRespPo.getMchDetailDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
					mchAssetsExportRespDto.setMchOvdOrderAmt(String.valueOf(mchAssetsRespPo.getMchOvdOrderAmt()));
					if(null == mchAssetsRespPo.getMerchantUsableQuota()){
						mchAssetsExportRespDto.setMerchantUsableQuota("-");
					}else{
						mchAssetsExportRespDto.setMerchantUsableQuota(String.valueOf(mchAssetsRespPo.getMerchantUsableQuota()));
					}
					if(null == mchAssetsRespPo.getMerchantDefaultQuota()){
						mchAssetsExportRespDto.setMerchantDefaultQuota("-");
					}else{
						mchAssetsExportRespDto.setMerchantDefaultQuota(String.valueOf(mchAssetsRespPo.getMerchantDefaultQuota()));
					}
					if(StringUtils.isEmpty(mchAssetsRespPo.getMerchantInvalidTime())){
						mchAssetsExportRespDto.setMerchantInvalidTime("-");
					}else{
						mchAssetsExportRespDto.setMerchantInvalidTime(String.valueOf(mchAssetsRespPo.getMerchantInvalidTime()));
					}

					respDtos.add(mchAssetsExportRespDto);
				}
			}
			EasyExcel.write(response.getOutputStream(), MchAssetsExportRespDto.class).autoCloseStream(Boolean.TRUE).sheet("商户资产看板")
					.doWrite(respDtos);
		} catch (Exception e) {
			// 重置response
			log.error("数据导出异常报错！",e);
			response.reset();
			response.setContentType("application/json");
			response.setCharacterEncoding("utf-8");
			Map<String, String> map = new HashMap<>();
			map.put("code", "FAIL");
			map.put("msg", "导出文件失败" + e.getMessage());
			map.put("data", "");
			try {
				response.getWriter().println(JSON.toJSONString(map));
			} catch (IOException ioException) {
				log.error("发生异常,{}", ioException.getMessage());
			}
		}
	}
}
