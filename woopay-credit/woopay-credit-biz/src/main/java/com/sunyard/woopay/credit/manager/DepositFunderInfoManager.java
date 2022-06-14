package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.dto.req.DepositPageReqDto;
import com.sunyard.woopay.credit.dto.resp.DepositDownLoadRespDto;
import com.sunyard.woopay.credit.dto.resp.DepostTotalRespDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.event.CreditConstants;
import com.sunyard.woopay.credit.mapper.CrDepositFunderFlowMapper;
import com.sunyard.woopay.credit.sendFunder.enums.DepositNotifyEnum;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganExpendInfoQueryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.sql.Wrapper;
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
 * @desc 保证金资方
 * @date 2022/5/9 14:41
 */
@Service
@Slf4j
public class DepositFunderInfoManager {

	@Autowired
	private CrDepositFunderInfoService crDepositFunderInfoService;

	@Autowired
	private CrDepositFunderFlowService crDepositFunderFlowService;

	@Autowired
	private CrDepositFunderFlowMapper depositFunderFlowMapper;

	@Autowired
	private DepositChangeNotifyManager depositChangeNotifyManager;

	@Autowired(required = false)
	private CoreFeign coreFeign;


	public DepostTotalRespDto queryTotalDeposit() {
		DepostTotalRespDto depostTotalRespDto = new DepostTotalRespDto();

		List<CrDepositFunderInfo> infos = crDepositFunderInfoService.queryAll();
		BigDecimal totalAmount = new BigDecimal(0);
		BigDecimal usableAmount = new BigDecimal(0);
		BigDecimal frozenAmount = new BigDecimal(0);
		LocalDateTime updateTime = LocalDateTime.now();

		for (int i = 0; i < infos.size(); i++) {
			CrDepositFunderInfo crDepositFunderInfo = infos.get(i);
			totalAmount = totalAmount.add(crDepositFunderInfo.getTotalAmt());
			usableAmount = usableAmount.add(crDepositFunderInfo.getUsableAmt());
			frozenAmount = frozenAmount.add(crDepositFunderInfo.getFrozenAmt());
			//获取最新的更新时间
			if (i == 0) {
				//默认给第一个
				updateTime = crDepositFunderInfo.getUpdatedTime();
			} else if (updateTime.isBefore(crDepositFunderInfo.getUpdatedTime())) {
				//后面的就要判断大小
				updateTime = crDepositFunderInfo.getUpdatedTime();
			}
		}
		depostTotalRespDto.setTotalAmt(totalAmount);
		depostTotalRespDto.setUsableAmt(usableAmount);
		depostTotalRespDto.setFrozenAmt(frozenAmount);
		depostTotalRespDto.setUpdatedTime(updateTime);
		log.info("保证金看板汇总查询结果,{}", depostTotalRespDto);
		return depostTotalRespDto;
	}


	public void depositDownload(DepositPageReqDto dto, HttpServletResponse response) {
		// 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");
			// 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "保证金流水" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");


			LocalDate startDate = dto.getStartDate();
			LocalDate endDate = dto.getEndDate();
			if (startDate != null) {
				LocalDateTime startTime = LocalDateTime.of(startDate, LocalTime.MIN);//当天零点
				dto.setStartTime(startTime);
				if (endDate != null) {
					LocalDateTime endTime = LocalDateTime.of(endDate, LocalTime.MAX); //当天最后一秒
					dto.setEndTime(endTime);
				}

			}
			List<DepositDownLoadRespDto> depositDownLoadRespDtos = depositFunderFlowMapper.queryList(dto);

			log.info("保证金流水下载查询结果,共{}条记录,流程结束", depositDownLoadRespDtos.size());

			EasyExcel.write(response.getOutputStream(), DepositDownLoadRespDto.class).autoCloseStream(Boolean.TRUE).sheet("保证金流水")
					.doWrite(depositDownLoadRespDtos);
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


	public Rresult addDepositFlow(CrDepositFunderFlow crDepositFunderFlow) {
		//CrDepositFunderInfo funderInfo = crDepositFunderInfoService.queryOne(crDepositFunderFlow.getFunderId());

		CrDepositFunderInfo funderInfo = crDepositFunderInfoService.queryOne(crDepositFunderFlow.getFunderId(), crDepositFunderFlow.getFunderName());

		log.info("查询资方信息为:{}", funderInfo);
		WoopayUser woopayUser = SecurityUtils.getUser();

		if (funderInfo != null) {

			BigDecimal usableAmt = funderInfo.getUsableAmt().add(crDepositFunderFlow.getChangeUsableAmt());
			BigDecimal frozenAmt = funderInfo.getFrozenAmt().add(crDepositFunderFlow.getChangeFrozenAmt());
			crDepositFunderFlow.setUsableAmt(usableAmt);
			crDepositFunderFlow.setFrozenAmt(frozenAmt);
			crDepositFunderFlow.setFunderId(funderInfo.getFunderId());
			crDepositFunderFlow.setNoticeType(crDepositFunderFlow.getNoticeType());
			crDepositFunderFlow.setRemark(crDepositFunderFlow.getRemark());
			crDepositFunderFlow.setUpdatedTime(LocalDateTime.now());
			crDepositFunderFlow.setFunderName(funderInfo.getFunderName());
			crDepositFunderFlow.setChangedTime(LocalDateTime.now());
			if (woopayUser != null) {
				if (woopayUser.getUsername() != null) {

					crDepositFunderFlow.setOperator(woopayUser.getUsername());
				}
			} else {
				//本地用下面这行
				//crDepositFunderFlow.setOperator("t");
				// 上线用下面这行
				return Rresult.failed(ResultCode.FAIL.getCode(),"无操作人信息,无法添加");
			}
			//出资比例,没有就设置为1
			BigDecimal rate = new BigDecimal("1");
			OrganExpendInfoQueryDto dto = new OrganExpendInfoQueryDto();
			dto.setOrganId(funderInfo.getFunderId());
			dto.setParamName(CreditConstants.DEPOSITRULE);
			R<CoreOrganExpandInfo> r = coreFeign.getOrganExpandParamByName(dto, SecurityConstants.FROM_IN);
			if (r != null) {
				if (r.isSuccess()) {
					CoreOrganExpandInfo data = r.getData();
					if (data != null) {
						log.info("根据资方id:{}获取到的出资信息：{}", dto.getOrganId(), JSONUtil.toJsonStr(r.getData().getParamValue()));
						CrFunderCntFeeRuleDto ruleDto = JSONUtil.toBean(JSONUtil.toJsonStr(r.getData().getParamValue()), CrFunderCntFeeRuleDto.class);
						rate = ruleDto.getDepositRatio();
					}
				}
			}
			crDepositFunderFlow.setDepositRatio(rate);
			log.info("新增保证金流水信息为:{}", crDepositFunderFlow);
			boolean save = crDepositFunderFlowService.save(crDepositFunderFlow);
			if (save) {
				funderInfo.setUsableAmt(usableAmt);
				funderInfo.setFrozenAmt(frozenAmt);
				funderInfo.setTotalAmt(usableAmt.add(frozenAmt));
				funderInfo.setUpdatedTime(LocalDateTime.now());
				boolean b = crDepositFunderInfoService.updateById(funderInfo);
				if (b) {
					log.info("管理端保证金流水新增成功");
					//如果通知类型为5:充值,发充值到账的邮件
					if(DepositNotifyEnum.RECHARGE.getCode().equals(crDepositFunderFlow.getNoticeType())){
						depositChangeNotifyManager.sendEmail(crDepositFunderFlow);
					}
					return Rresult.ok();
				}
			}
			return Rresult.failed(ResultCode.FAIL.getCode(), "数据库添加失败");
		}
		return Rresult.failed(ResultCode.FAIL.getCode(), "没有查到该资方信息,无法添加");

	}

	public ApiRespContentDto loginDelete(Long id) {
		QueryWrapper<CrDepositFunderFlow> wrapper = new QueryWrapper<>();
		wrapper.eq("id", id);

		CrDepositFunderFlow depositFunderFlow = crDepositFunderFlowService.getOne(wrapper);
		int i = crDepositFunderFlowService.loginDelete(id);
		if (i > 0) {
			List<CrDepositFunderInfo> infos = crDepositFunderInfoService.queryAll();
			for (CrDepositFunderInfo info : infos) {
				if (info.getFunderId().equals(depositFunderFlow.getFunderId())) {
					//对于可用金额，冻结金额现在要逆向操作,做减法
					info.setFrozenAmt(info.getFrozenAmt().subtract(depositFunderFlow.getChangeFrozenAmt()));
					info.setUsableAmt(info.getUsableAmt().subtract(depositFunderFlow.getChangeUsableAmt()));
					info.setTotalAmt(info.getUsableAmt().add(info.getFrozenAmt()));
					info.setUpdatedTime(LocalDateTime.now());
					boolean b = crDepositFunderInfoService.updateById(info);
					if (b) {
						return new ApiRespContentDto(ResultCode.SUCCESS.getCode(), "删除成功");
					}
				}
			}

		}
		return new ApiRespContentDto(ResultCode.FAIL.getCode(), "删除失败");
	}

}
