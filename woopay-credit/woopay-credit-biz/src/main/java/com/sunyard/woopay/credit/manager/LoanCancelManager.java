package com.sunyard.woopay.credit.manager;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.credit.dto.req.LoanCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.LoanCancelDownloadRespDto;
import com.sunyard.woopay.credit.dto.resp.LoanCancelListRespDto;
import com.sunyard.woopay.credit.mapper.CrLoanCancelNotifyMapper;
import com.sunyard.woopay.credit.service.CrLoanCancelNotifyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author taoye
 * @version 1.0
 * @desc 资方取消放款
 * @date 2022/6/29 10:53
 */
@Service
@Slf4j
public class LoanCancelManager {

	@Autowired
	private CrLoanCancelNotifyMapper loanCancelNotifyMapper;

	@Autowired
	private CrLoanCancelNotifyService loanCancelNotifyService;

	/**
	 * 管理端查询收买撤销的分页查询
	 * @param reqDto
	 * @return
	 */
	public Rresult<Page<LoanCancelListRespDto>>getLoanCancelInfo(LoanCancelNotifyReqDto reqDto){
		LocalDate startDate = reqDto.getStartDate();
		LocalDate endDate = reqDto.getEndDate();
		if (startDate != null) {
			LocalDateTime startTime = LocalDateTime.of(startDate, LocalTime.MIN);//当天零点
			reqDto.setStartTime(startTime);
		}
		if (endDate != null) {
			LocalDateTime endTime = LocalDateTime.of(endDate, LocalTime.MAX); //当天最后一秒
			reqDto.setEndTime(endTime);
		}
		Page<LoanCancelListRespDto> page = new Page<>();
		page.setSize(Long.parseLong(reqDto.getSize()));
		page.setCurrent(Long.parseLong(reqDto.getCurrent()));
		Page<LoanCancelListRespDto> page1 = loanCancelNotifyMapper.queryList(page, reqDto);
		return Rresult.ok(page1);
	}

	/**
	 * 撤销放款导出excel
	 * @param response
	 */
	public void loanCancelDownload(LoanCancelNotifyReqDto dto, HttpServletResponse response) {
		// 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");
			// 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "撤销放款" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");


			LocalDate startDate = dto.getStartDate();
			LocalDate endDate = dto.getEndDate();
			if (startDate != null) {
				LocalDateTime startTime = LocalDateTime.of(startDate, LocalTime.MIN);//当天零点
				dto.setStartTime(startTime);
			}
			if (endDate != null) {
				LocalDateTime endTime = LocalDateTime.of(endDate, LocalTime.MAX); //当天最后一秒
				dto.setEndTime(endTime);
			}

			List<LoanCancelDownloadRespDto> loanCancelDownloadRespDtos = loanCancelNotifyMapper.queryListDownload(dto);

			log.info("撤销放款下载查询结果,共{}条记录,流程结束", loanCancelDownloadRespDtos.size());

			EasyExcel.write(response.getOutputStream(), LoanCancelDownloadRespDto.class).autoCloseStream(Boolean.TRUE).sheet("Sheet1")
					.doWrite(loanCancelDownloadRespDtos);
		} catch (Exception e) {
			// 重置response
			response.reset();
			response.setContentType("application/json");
			response.setCharacterEncoding("utf-8");
			Map<String, String> map = new HashMap<>();
			map.put("code", "FAIL");
			map.put("msg", "下载文件失败" + e.getMessage());
			map.put("data", "");
			try {
				response.getWriter().println(JSON.toJSONString(map));
			} catch (IOException ioException) {
				log.error("发生异常,{}", ioException.getMessage());
			}
		}

	}
}
