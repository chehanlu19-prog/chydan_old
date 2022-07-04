package com.sunyard.woopay.service.order.manager;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.data.po.CusumQueryReqDto;
import com.sunyard.woopay.data.po.CusumQueryRespPo;
import com.sunyard.woopay.data.po.TrxQueryReqDto;
import com.sunyard.woopay.data.po.TrxQueryRespPo;
import com.sunyard.woopay.service.order.dto.CusumExportRespDto;
import com.sunyard.woopay.service.order.dto.TrxExportRespDto;
import com.sunyard.woopay.service.order.dto.resp.CusumQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.TrxQueryRespDto;
import com.sunyard.woopay.service.order.service.DataboardCusumService;
import com.sunyard.woopay.service.order.service.DataboardTrxService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @description:更新看板
 * @author: ali.lv
 * @create: 2022/4/28 1:50 下午
 **/
@Slf4j
@Service
public class DataboardManager {

	@Autowired
	private DataboardCusumService databoardCusumService;
	@Autowired
	private DataboardTrxService databoardTrxService;

	/**
	 * 交易看板导出
	 * @param trxQueryReqDto
	 * @param response
	 */
	public void trxExport(TrxQueryReqDto trxQueryReqDto, HttpServletResponse response) {
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "交易看板" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			//查询逾期明细信息
			Page page = new Page();
			page.setCurrent(1L);
			page.setSize(1000L);
			TrxQueryRespDto trxQueryRespDto = databoardTrxService.trxQuery(page, trxQueryReqDto);
			log.info("交易看板导出结果,共{}条记录！", trxQueryRespDto.getTotal());

			List<TrxExportRespDto> respDtos = new ArrayList<>();
			if (trxQueryRespDto.getTotal() > 0) {
				for (TrxQueryRespPo trxQueryRespPo : trxQueryRespDto.getList()) {
					TrxExportRespDto trxExportRespDto = new TrxExportRespDto();
					BeanUtils.copyProperties(trxQueryRespPo, trxExportRespDto);
					trxExportRespDto.setTrxDate(trxQueryRespPo.getTrxDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
					trxExportRespDto.setBalpmtRefundAmt(String.valueOf(trxQueryRespPo.getBalpmtRefundAmt()));
					trxExportRespDto.setPayRefundAmt(String.valueOf(trxQueryRespPo.getPayRefundAmt()));
					trxExportRespDto.setRefundTotalAmt(String.valueOf(trxQueryRespPo.getRefundTotalAmt()));
					trxExportRespDto.setTrxTotalAmt(String.valueOf(trxQueryRespPo.getTrxTotalAmt()));
					trxExportRespDto.setUnitPrice(String.valueOf(trxQueryRespPo.getUnitPrice()));
					trxExportRespDto.setCustUnitPrice(String.valueOf(trxQueryRespPo.getCustUnitPrice()));
					if(null != trxQueryRespPo.getNewCustOrderRate()){
						trxExportRespDto.setNewCustOrderRate(new BigDecimal(trxQueryRespPo.getNewCustOrderRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					}else{
						trxExportRespDto.setNewCustOrderRate("0.00%");
					}
					respDtos.add(trxExportRespDto);
				}
			}
			EasyExcel.write(response.getOutputStream(), TrxExportRespDto.class).autoCloseStream(Boolean.TRUE).sheet("交易看板")
					.doWrite(respDtos);
		} catch (Exception e) {
			// 重置response
			log.error("交易看板导出异常报错！", e);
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
	 * 累计看板导出
	 */
	public void cusumExport(CusumQueryReqDto reqDto, HttpServletResponse response){
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "累计看板" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			//查询逾期明细信息
			Page page = new Page();
			page.setCurrent(1L);
			page.setSize(10000L);
			CusumQueryRespDto cusumQueryRespDto = databoardCusumService.cusumQuery(page, reqDto);
			log.info("累计看板导出结果,共{}条记录！", cusumQueryRespDto.getTotal());

			List<CusumExportRespDto> respDtos = new ArrayList<>();
			if(cusumQueryRespDto.getTotal()>0){
				for (CusumQueryRespPo cusumQueryRespPo :cusumQueryRespDto.getList()){
					CusumExportRespDto cusumExportRespDto = new CusumExportRespDto();
					BeanUtils.copyProperties(cusumQueryRespPo,cusumExportRespDto);
					cusumExportRespDto.setCusumDate(cusumQueryRespPo.getCusumDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
					cusumExportRespDto.setCusumGmv(String.valueOf(cusumQueryRespPo.getCusumGmv()));
					cusumExportRespDto.setCusumTotalGmv(String.valueOf(cusumQueryRespPo.getCusumTotalGmv()));
					cusumExportRespDto.setCusumServiceFee(String.valueOf(cusumQueryRespPo.getCusumServiceFee()));
					cusumExportRespDto.setCusumDefaultRate(new BigDecimal(cusumQueryRespPo.getCusumDefaultRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					cusumExportRespDto.setFeeAverageRate(new BigDecimal(cusumQueryRespPo.getFeeAverageRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					cusumExportRespDto.setOverdueOrderRate(new BigDecimal(cusumQueryRespPo.getOverdueOrderRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					respDtos.add(cusumExportRespDto);
				}
			}
			log.info("respDtos"+respDtos);
			EasyExcel.write(response.getOutputStream(), CusumExportRespDto.class).autoCloseStream(Boolean.TRUE).sheet("交易看板")
					.doWrite(respDtos);
		} catch (Exception e) {
			// 重置response
			log.error("累计看板导出异常报错！",e);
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