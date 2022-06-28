package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.constant.enums.DepositNotifyEnum;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.dto.req.DepositPageReqDto;
import com.sunyard.woopay.credit.dto.req.LoanCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.DepositDownLoadRespDto;
import com.sunyard.woopay.credit.dto.resp.DepostTotalRespDto;
import com.sunyard.woopay.credit.dto.resp.LoanCancelDownloadRespDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.event.CreditConstants;
import com.sunyard.woopay.credit.mapper.CrDepositFunderFlowMapper;
import com.sunyard.woopay.credit.mapper.CrLoanCancelNotifyMapper;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganExpendInfoQueryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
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

	@Autowired
	private CrLoanCancelNotifyMapper loanCancelNotifyMapper;

	@Autowired
	private DepositPlatManager depositPlatManager;


	public DepostTotalRespDto queryTotalDeposit(String operator) {
		DepostTotalRespDto depostTotalRespDto = new DepostTotalRespDto();

		List<CrDepositFunderInfo> infos = crDepositFunderInfoService.queryAll(operator);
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

	@Transactional(rollbackFor = Exception.class)
	public Rresult addDepositFlow(CrDepositFunderFlow crDepositFunderFlow) {
		//CrDepositFunderInfo funderInfo = crDepositFunderInfoService.queryOne(crDepositFunderFlow.getFunderId());

		//根据通知类型进行逻辑校验
		Rresult loginJudgeRes = addLoginJudge(crDepositFunderFlow);
		if (!(loginJudgeRes.isSuccess())){
			//填写有误,返回管理端报错信息
			return loginJudgeRes;
		}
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

	@Transactional(rollbackFor = Exception.class)
	public Rresult<ApiRespContentDto> loginDelete(Long id) {
		QueryWrapper<CrDepositFunderFlow> wrapper = new QueryWrapper<>();
		wrapper.eq("id", id);

		CrDepositFunderFlow depositFunderFlow = crDepositFunderFlowService.getOne(wrapper);
		int i = crDepositFunderFlowService.loginDelete(id);
		if (i > 0) {
			//查询平台的
			List<CrDepositFunderInfo> infos = crDepositFunderInfoService.queryAll(BlngSrcTpEnum.PLATFORM.getCode());
			for (CrDepositFunderInfo info : infos) {
				if (info.getFunderId().equals(depositFunderFlow.getFunderId())) {
					//对于可用金额，冻结金额现在要逆向操作,做减法
					info.setFrozenAmt(info.getFrozenAmt().subtract(depositFunderFlow.getChangeFrozenAmt()));
					info.setUsableAmt(info.getUsableAmt().subtract(depositFunderFlow.getChangeUsableAmt()));
					info.setTotalAmt(info.getUsableAmt().add(info.getFrozenAmt()));
					info.setUpdatedTime(LocalDateTime.now());
					boolean b = crDepositFunderInfoService.updateById(info);
					if (b) {
						return Rresult.ok();
					}
				}
			}
		}
		return Rresult.failed("删除失败,权限不足");
	}
	 /**
	 * 根据通知类型对新增的保证金流水进行逻辑校验
	 * @param flow
	 * @return
	 */
	private Rresult addLoginJudge(CrDepositFunderFlow flow){
		//判断结果的标识
		boolean flag = true;
		String noticeType = flow.getNoticeType();
		StringBuilder errMsg = new StringBuilder("记账类型为" + DepositNotifyEnum.getInstance(noticeType).getMsg() + "时");
		switch (noticeType){
			case "1":
				//冻结类型，变动的可用金额小于0，变动的冻结金额大于0
				if (flow.getChangeUsableAmt().compareTo(BigDecimal.ZERO) >= 0){
					flag = false;
					errMsg.append(",可用金额调整小于0");
				}
				if (flow.getChangeFrozenAmt().compareTo(BigDecimal.ZERO) <= 0){
					flag = false;
					errMsg.append(",冻结金额调整大于0");
				}
				break;
			case "2":
			case "3":
				//撤销放款（收买撤销抵扣）,变动的可用金额小于等于0，变动的冻结金额小于0
				//回购（逾期抵扣）,变动的可用金额小于等于0，变动的冻结金额小于0
				if (flow.getChangeUsableAmt().compareTo(BigDecimal.ZERO) >= 1){
					flag = false;
					errMsg.append(",可用金额调整小于等于0");
				}
				if (flow.getChangeFrozenAmt().compareTo(BigDecimal.ZERO) >= 0){
					flag = false;
					errMsg.append(",冻结金额调整小于0");
				}
				break;
			case "4":
			case "6":
				//解冻 变动的可用金额大于0，变动的冻结金额小于0
				//6撤销放款退回（收买撤销解冻）变动的可用金额大于0，变动的冻结金额小于0
				if (flow.getChangeUsableAmt().compareTo(BigDecimal.ZERO) <= 0){
					flag = false;
					errMsg.append(",可用金额调整大于0");
				}
				if (flow.getChangeFrozenAmt().compareTo(BigDecimal.ZERO) >= 0){
					flag = false;
					errMsg.append(",冻结金额调整小于0");
				}
				break;
			case "5":
				//5充值 变动的可用金额大于0,变动的冻结金额为0
				if (flow.getChangeUsableAmt().compareTo(BigDecimal.ZERO) <= 0){
					flag = false;
					errMsg.append(",可用金额调整大于0");
				}
				if (flow.getChangeFrozenAmt().compareTo(BigDecimal.ZERO) != 0){
					flag = false;
					errMsg.append(",冻结金额调整为0");
				}
				break;
		}
		if (flag){
			return Rresult.ok();
		}else {
			return  Rresult.failed(ResultCode.FAIL.getCode(),errMsg.toString());
		}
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
				if (endDate != null) {
					LocalDateTime endTime = LocalDateTime.of(endDate, LocalTime.MAX); //当天最后一秒
					dto.setEndTime(endTime);
				}

			}
			/**
			 * todo 这里加个查询的sql
			 */
			List<LoanCancelDownloadRespDto> loanCancelDownloadRespDtos = loanCancelNotifyMapper.queryList(dto);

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

	public List<CrDepositFunderInfo> depositDataBoard(String operator){
		if (BlngSrcTpEnum.FUNDER.getCode().equals(operator)){
			//查询资方保证金信息
			depositPlatManager.queryFunderDeposit();
		}
		return crDepositFunderInfoService.queryAll(operator);
	}
}
