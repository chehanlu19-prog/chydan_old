package com.sunyard.woopay.credit.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.req.DepositAmtChgInfo;
import com.sunyard.woopay.credit.dto.req.DepositAmtInfo;
import com.sunyard.woopay.credit.dto.req.DepositNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.RepayPlanList;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CoreOrganQueryDto;
import com.sunyard.woopay.service.core.dto.resp.CoreOrganResultDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * @author taoye
 * @version 1.0
 * @desc 资方保证金变动通知
 * @date 2022/5/5 11:03
 */
@Service
@Slf4j
public class DepositChangeNotifyMangager {

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Autowired
	private CrDepositFunderFlowService crDepositFunderFlowService;

	@Autowired
	private CrDepositFunderInfoService crDepositFunderInfoService;


	public ApiRespDto<ResultRespDto> depositChange(DepositNotifyReqDto depositNotifyReqDto, String sourceId) {
		//定义返回类型
		ApiRespDto<ResultRespDto> respDto = new ApiRespDto<>();
		ResultRespDto resultRespDto = new ResultRespDto();


		// 通知类型
		String noticeType = depositNotifyReqDto.getNoticeType();
		//保证金信息
		DepositAmtInfo depositAmtInfo = depositNotifyReqDto.getDepositAmtInfo();
		//可用余额
		String usableAmt = depositAmtInfo.getUsableAmt();
		//冻结金额
		String frozenAmt = depositAmtInfo.getFrozenAmt();
		//保证金变动信息
		DepositAmtChgInfo depositAmtChgInfo = depositNotifyReqDto.getDepositAmtChgInfo();
		//当前保证金的比例
		String depositRatio = depositAmtChgInfo.getDepositRatio();
		//冻结金额变的金额
		String changeFrozenAmt = depositAmtChgInfo.getChangeFrozenAmt();
		//可用余额变动金额
		String changeUsableAmt = depositAmtChgInfo.getChangeUsableAmt();
		//订单号
		String orderId = depositNotifyReqDto.getOrderId();
		//还款计划列表
		RepayPlanList repayPlanList = depositNotifyReqDto.getRepayPlanList();
		String repayPlanId = repayPlanList.getRepayPlanId();
		//变动时间
		String changedTime = depositNotifyReqDto.getChangedTime();

		LocalDateTime changeTime = LocalDateTime.parse(changedTime, DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		//通知内容
		String content = depositNotifyReqDto.getContent();
		//保留字段
		Object reserved = depositNotifyReqDto.getReserved();


		Map map = new HashMap<String, String>();
		map.put("usableAmt", usableAmt);
		map.put("frozenAmt", frozenAmt);
		map.put("changedTime", changedTime);
		//可用余额变动金额
		map.put("changeUsableAmt", changeUsableAmt);
		//根据通知类型判断是否字段必填
		switch (noticeType) {
			case "1":
				//冻结金额变的金额
				map.put("changeFrozenAmt", changeFrozenAmt);
				//当前保证金的比例
				map.put("depositRatio", depositRatio);
				break;
			case "2":
			case "3":
			case "4":
			case "6":
				//冻结金额变的金额
				map.put("changeFrozenAmt", changeFrozenAmt);
				//当前保证金的比例
				map.put("depositRatio", depositRatio);
				//订单号
				map.put("orderId", orderId);
				//还款计划列表
				map.put("repayPlanId", repayPlanId);
				break;
			case "5":
				break;
			default:
				log.error("通知类型:{}不在字典值内", noticeType);
				break;
		}
		String judgeRes = judgeByNotifyType(noticeType, map);
		if (judgeRes != null) {
			resultRespDto.setResult("F");
			resultRespDto.setResultMsg(judgeRes);
			return ApiRespDto.fail(RespCode.MISS_REQUIRED_PARAM.getCode(), RespCode.MISS_REQUIRED_PARAM.getMsg()).build(resultRespDto);
		}
		//根据sourceId拿到资方名称

		CoreOrganQueryDto coreOrganQueryDto = new CoreOrganQueryDto();
		coreOrganQueryDto.setUserType("F");
		coreOrganQueryDto.setUserId(sourceId);
		R<CoreOrganResultDto> coreOrganResultDtoR = coreFeign.queryOrganInfo(coreOrganQueryDto, SecurityConstants.FROM_IN);
		if (coreOrganResultDtoR == null || coreOrganResultDtoR.isFail()) {
			resultRespDto.setResult("F");
			resultRespDto.setResultMsg("查无该sourceId对应的资方信息,请联系拆蛋平台");
			if (coreOrganResultDtoR.isFail()) {
				resultRespDto.setResultMsg("查无该sourceId对应的资方信息,错误信息:" + coreOrganResultDtoR.getMsg() + "请联系拆蛋平台");
			}
			return ApiRespDto.fail(RespCode.FAIL.getCode(), RespCode.FAIL.getMsg()).build(resultRespDto);
		}
		//保存到数据库
		String funderName = coreOrganResultDtoR.getData().getUserName();
		CrDepositFunderFlow crDepositFunderFlow = new CrDepositFunderFlow();
		crDepositFunderFlow.setFunderId(sourceId);
		crDepositFunderFlow.setFunderName(funderName);
		crDepositFunderFlow.setChangedTime(changeTime);
		crDepositFunderFlow.setNoticeType(noticeType);
		crDepositFunderFlow.setDepositRatio(new BigDecimal(depositRatio));
		crDepositFunderFlow.setUsableAmt(new BigDecimal(usableAmt));
		crDepositFunderFlow.setFrozenAmt(new BigDecimal(frozenAmt));
		crDepositFunderFlow.setChangeFrozenAmt(new BigDecimal(changeFrozenAmt));
		crDepositFunderFlow.setChangeUsableAmt(new BigDecimal(changeUsableAmt));
		crDepositFunderFlow.setOrderId(orderId);
		crDepositFunderFlow.setRepayPlanList(repayPlanId);
		crDepositFunderFlow.setReserve1(sourceId);
		crDepositFunderFlow.setReserve4(depositNotifyReqDto);

		boolean save = crDepositFunderFlowService.save(crDepositFunderFlow);
		if (save) {
			log.info("保证金通知,保存保证金资方流水表成功,{}", crDepositFunderFlow);
			CrDepositFunderInfo crDepositFunderInfo = new CrDepositFunderInfo();
			crDepositFunderInfo.setFunderId(sourceId);
			crDepositFunderInfo.setFunderName(funderName);
			crDepositFunderInfo.setUsableAmt(new BigDecimal(usableAmt));
			crDepositFunderInfo.setFrozenAmt(new BigDecimal(frozenAmt));
			crDepositFunderInfo.setTotalAmt(new BigDecimal(Double.parseDouble(usableAmt) + Double.parseDouble(frozenAmt)));
			int i = crDepositFunderInfoService.updateByFunderId(crDepositFunderInfo);
			if (i > 0) {
				log.info("保证金通知,修改保证金资方统计信息表成功,{}", crDepositFunderFlow);
				resultRespDto.setResult("S");
				resultRespDto.setResultMsg("保证金通知成功");
				return ApiRespDto.success().build(resultRespDto);
			}
		}
		respDto.setCode(RespCode.FAIL.getCode());
		respDto.setMsg(RespCode.FAIL.getMsg());
		resultRespDto.setResult("F");
		resultRespDto.setResultMsg("保证金通知失败");
		respDto.build(resultRespDto);
		return respDto;


	}

	/**
	 * 根据通知类型判断必填字段是否填了
	 *
	 * @param notifyType
	 * @param map
	 * @return
	 */
	private String judgeByNotifyType(String notifyType, Map<String, String> map) {
		StringBuilder resMsg = new StringBuilder();
		boolean flag = true;
		resMsg.append("通知类型为:" + notifyType + "时");
		for (String key : map.keySet()) {
			//System.out.println("key= "+key + " and value= " + map.get(key));
			if (StringUtils.isEmpty(map.get(key))) {
				resMsg.append("," + "参数:" + key + "必填");
				flag = false;
			}
		}
		if (!flag) {
			return String.valueOf(resMsg);
		}
		return null;
	}
}
