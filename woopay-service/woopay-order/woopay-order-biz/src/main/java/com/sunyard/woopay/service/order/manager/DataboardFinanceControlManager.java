package com.sunyard.woopay.service.order.manager;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.credit.dto.req.OverdueDetailQueryReqDto;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryExportRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryListRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryRespDto;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardFinanceReqDto;
import com.sunyard.woopay.service.order.service.DataboardFinanceControlService;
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
 * @version 1.0
 * @Description 查询金融监控看板
 * @Author: lvzhen
 * @Date: 2022/5/9 11:21
 */

@Slf4j
@Service
public class DataboardFinanceControlManager {


	@Autowired
	private DataboardFinanceControlService financeControlService;


	public FinanceControlQueryRespDto queryFinanceControl(Page page, QueryDataBoardFinanceReqDto reqDto) {
		return financeControlService.queryFinanceControl(page, reqDto);
	}

	/**
	 * 金融监控看板导出功能
	 * @param reqDto
	 */
	public void queryFinanceControlExport(QueryDataBoardFinanceReqDto reqDto, HttpServletResponse response){
		// 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "金融监控看板" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			//查询逾期明细信息
			OverdueDetailQueryReqDto queryReqDto = new OverdueDetailQueryReqDto();
			BeanUtils.copyProperties(reqDto,queryReqDto);
			Page page = new Page();
			page.setCurrent(1L);
			page.setSize(10000L);
			FinanceControlQueryRespDto financeControlQueryRespDto = financeControlService.queryFinanceControl(page, reqDto);
			log.info("金融监控看板结果,共{}条记录！", financeControlQueryRespDto.getTotal());
			List<FinanceControlQueryExportRespDto> respDtos = new ArrayList<>();
			if(financeControlQueryRespDto.getTotal()>0){
				for (FinanceControlQueryListRespDto financeResp :financeControlQueryRespDto.getList()){
					FinanceControlQueryExportRespDto exportRespDto = new FinanceControlQueryExportRespDto();
					BeanUtils.copyProperties(financeResp,exportRespDto);
					exportRespDto.setLoanTotalAmt(String.valueOf(financeResp.getLoanTotalAmt()));
					exportRespDto.setReturnTotalAmt(String.valueOf(financeResp.getReturnTotalAmt()));
					exportRespDto.setOnLoanAmt(String.valueOf(financeResp.getOnLoanAmt()));
					exportRespDto.setOvdTotalAmt(String.valueOf(financeResp.getOvdTotalAmt()));
					exportRespDto.setCusumOverdueAmt(String.valueOf(financeResp.getCusumOverdueAmt()));
					exportRespDto.setOvdRepayAmt(String.valueOf(financeResp.getOvdRepayAmt()));
					exportRespDto.setTodayBuybackAmt(String.valueOf(financeResp.getTodayBuybackAmt()));
					exportRespDto.setCusumBuybackAmt(String.valueOf(financeResp.getCusumBuybackAmt()));
					exportRespDto.setCusumEarlyclearRate(new BigDecimal(financeResp.getCusumEarlyclearRate()).multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					exportRespDto.setRiskInvestmentRate(financeResp.getRiskInvestmentRate().multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					exportRespDto.setOverdueRate(financeResp.getOverdueRate().multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					exportRespDto.setOverdueGmvRate(financeResp.getOverdueGmvRate().multiply(BigDecimal.valueOf(100)).setScale(2,BigDecimal.ROUND_CEILING)+"%");
					exportRespDto.setFinanceControlDate(financeResp.getFinanceControlDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
					respDtos.add(exportRespDto);
				}
			}
			EasyExcel.write(response.getOutputStream(), FinanceControlQueryExportRespDto.class).autoCloseStream(Boolean.TRUE).sheet("金融监控看板")
					.doWrite(respDtos);
		} catch (Exception e) {
			// 重置response
			log.error("金融监控看板导出异常报错！",e);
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
