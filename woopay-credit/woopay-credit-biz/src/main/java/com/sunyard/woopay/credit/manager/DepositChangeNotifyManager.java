package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.DepositAmtChgInfo;
import com.sunyard.woopay.credit.dto.req.DepositAmtInfo;
import com.sunyard.woopay.credit.dto.req.DepositNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.CrCustomerOperateLog;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.sendFunder.enums.DepositNotifyEnum;
import com.sunyard.woopay.credit.service.CrCustomerOperateLogService;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.CoreOrganQueryDto;
import com.sunyard.woopay.service.core.dto.resp.CoreOrganResultDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author taoye
 * @version 1.0
 * @desc 资方保证金变动通知
 * @date 2022/5/5 11:03
 */
@Service
@Slf4j
public class DepositChangeNotifyManager {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Autowired
	private CrDepositFunderFlowService crDepositFunderFlowService;

	@Autowired
	private CrDepositFunderInfoService crDepositFunderInfoService;

	@Autowired
	private CrCustomerOperateLogService crCustomerOperateLogService;


	public ApiRespDto<ResultRespDto> depositChange(ApiReqDto<DepositNotifyReqDto> reqDto) {
		//定义返回类型
		ApiRespDto<ResultRespDto> respDto = new ApiRespDto<>();
		ResultRespDto resultRespDto = new ResultRespDto();

		//添加资方接口对接日志
		//CrCustomerOperateLog crCustomerOperateLog = new CrCustomerOperateLog();

		//先拿到请求体
		DepositNotifyReqDto depositNotifyReqDto = reqDto.getContent();
		//再拿到sourceId
		String sourceId = reqDto.getSourceId();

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
		List<String> repayPlanList = depositNotifyReqDto.getRepayPlanList();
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
		//先判断通知类型是否在枚举中
		DepositNotifyEnum depositNotifyEnum = DepositNotifyEnum.getInstance(noticeType);
		if (depositNotifyEnum == null) {
			//通知类型不在枚举中
			resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
			resultRespDto.setResultMsg("通知类型不在枚举值中,请核对或者联系拆蛋");

			addLogInfo(reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.WRONG_PARAM.getCode(), RespCode.WRONG_PARAM.getMsg());

			log.info("保证金通知失败,错误原因为:{},流程结束",resultRespDto.getResultMsg());
			ResponseDto<Object> responseDto = new ResponseDto<>();
			responseDto.setCode(RespCode.WRONG_PARAM.getCode());
			responseDto.setMsg(RespCode.WRONG_PARAM.getMsg());
			responseDto.setSubCode(resultRespDto.getResult());
			responseDto.setSubMsg(resultRespDto.getResultMsg());
			return ApiRespDto.fail(responseDto).build(resultRespDto);
		}
		//根据通知类型判断是否字段必填
		switch (noticeType) {
			case "1":
				//冻结金额变的金额
				map.put("changeFrozenAmt", changeFrozenAmt);
				//当前保证金的比例
				map.put("depositRatio", depositRatio);
				break;
			case "2":
			case "4":
				//冻结金额变的金额
				map.put("changeFrozenAmt", changeFrozenAmt);
				//当前保证金的比例
				map.put("depositRatio", depositRatio);
				//订单号
				map.put("orderId", orderId);
				//还款计划列表
				map.put("repayPlanList", String.valueOf(repayPlanList.size()));
				break;
			case "3":
			case "6":
				//冻结金额变的金额
				map.put("changeFrozenAmt", changeFrozenAmt);
				//当前保证金的比例
				map.put("depositRatio", depositRatio);
				//订单号
				map.put("orderId", orderId);
				break;
			case "5":
				break;
			default:
				log.error("通知类型:{}不在字典值内", noticeType);
				resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
				resultRespDto.setResultMsg("通知类型不在字典值内");
				addLogInfo(reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.WRONG_PARAM.getCode(), RespCode.WRONG_PARAM.getMsg());
				ResponseDto<Object> responseDto = new ResponseDto<>();
				responseDto.setCode(RespCode.WRONG_PARAM.getCode());
				responseDto.setMsg(RespCode.WRONG_PARAM.getMsg());
				responseDto.setSubCode(resultRespDto.getResult());
				responseDto.setSubMsg(resultRespDto.getResultMsg());
				return ApiRespDto.fail(responseDto).build(resultRespDto);
		}
		String judgeRes = judgeByNotifyType(noticeType, map);
		if (judgeRes != null) {
			resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
			resultRespDto.setResultMsg(judgeRes);

			addLogInfo(reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.MISS_REQUIRED_PARAM.getCode(), RespCode.MISS_REQUIRED_PARAM.getMsg());
			log.info("保证金通知失败,错误原因为:{},流程结束",resultRespDto.getResultMsg());
			ResponseDto<Object> responseDto = new ResponseDto<>();
			responseDto.setCode(RespCode.MISS_REQUIRED_PARAM.getCode());
			responseDto.setMsg(RespCode.MISS_REQUIRED_PARAM.getMsg());
			responseDto.setSubCode(resultRespDto.getResult());
			responseDto.setSubMsg(resultRespDto.getResultMsg());
			return ApiRespDto.fail(responseDto).build(resultRespDto);
		}
		//根据sourceId拿到资方名称

		R<CoreOrganResultDto> coreOrganResultDtoR = queryFunderInfo(sourceId);
		if (coreOrganResultDtoR == null) {
			resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
			resultRespDto.setResultMsg("查无该sourceId对应的资方信息,请联系拆蛋平台");
			//添加日志
			boolean b = addLogInfo(reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());

			ResponseDto<Object> responseDto = new ResponseDto<>();
			responseDto.setCode(RespCode.FAIL.getCode());
			responseDto.setMsg(RespCode.FAIL.getMsg());
			responseDto.setSubCode(resultRespDto.getResult());
			responseDto.setSubMsg(resultRespDto.getResultMsg());
			return ApiRespDto.fail(responseDto).build(resultRespDto);
		} else if (coreOrganResultDtoR.isFail()) {
			resultRespDto.setResultMsg("查无该sourceId对应的资方信息,错误信息:" + coreOrganResultDtoR.getMsg() + "请联系拆蛋平台");
			//添加日志
			boolean b = addLogInfo(reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
			log.info("保证金通知失败,错误原因为:{},流程结束",resultRespDto.getResultMsg());
			ResponseDto<Object> responseDto = new ResponseDto<>();
			responseDto.setCode(RespCode.FAIL.getCode());
			responseDto.setMsg(RespCode.FAIL.getMsg());
			responseDto.setSubCode(resultRespDto.getResult());
			responseDto.setSubMsg(resultRespDto.getResultMsg());
			return ApiRespDto.fail(responseDto).build(resultRespDto);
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
		if (repayPlanList.size() > 0){
			crDepositFunderFlow.setRepayPlanList(repayPlanList);
		}

		//操作人默认为系统
		crDepositFunderFlow.setOperator("系统");

		boolean save = crDepositFunderFlowService.save(crDepositFunderFlow);
		if (save) {
			log.info("保证金通知,保存保证金资方流水表成功,{}", crDepositFunderFlow);
			CrDepositFunderInfo crDepositFunderInfo = new CrDepositFunderInfo();
			crDepositFunderInfo.setFunderId(sourceId);
			crDepositFunderInfo.setFunderName(funderName);
			crDepositFunderInfo.setUsableAmt(new BigDecimal(usableAmt));
			crDepositFunderInfo.setFrozenAmt(new BigDecimal(frozenAmt));
			crDepositFunderInfo.setTotalAmt(BigDecimal.valueOf(Double.parseDouble(usableAmt) + Double.parseDouble(frozenAmt)));
			int i = crDepositFunderInfoService.updateByFunderId(crDepositFunderInfo);
			if (i > 0) {
				log.info("保证金通知,修改保证金资方统计信息表成功,{}", crDepositFunderFlow);
				resultRespDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
				resultRespDto.setResultMsg("保证金通知成功");
				//添加日志
				boolean b = addLogInfo(reqDto, resultRespDto, InvokeTypeEnum.INVOKE_SUCC.getCode(), RespCode.SUCCESS.getCode(), RespCode.SUCCESS.getMsg());
				log.info("保证金通知成功,流程结束");
				ResponseDto<Object> responseDto = new ResponseDto<>();
				responseDto.setCode(RespCode.SUCCESS.getCode());
				responseDto.setMsg(RespCode.SUCCESS.getMsg());
				responseDto.setSubCode(resultRespDto.getResult());
				responseDto.setSubMsg(resultRespDto.getResultMsg());
				return ApiRespDto.ok(responseDto).build(resultRespDto);
			}
		}
		respDto.setCode(RespCode.FAIL.getCode());
		respDto.setMsg(RespCode.FAIL.getMsg());
		respDto.setSubCode(TradeStatus.TRADE_STATU_FAIL.value());
		respDto.setSubMsg("保证金通知失败");
		resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
		resultRespDto.setResultMsg("保证金通知失败");
		respDto.build(resultRespDto);
		//添加日志
		boolean b = addLogInfo(reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
		log.info("保证金通知失败,流程结束");
		return respDto;


	}

	/**
	 * 根据通知类型判断必填字段是否填了
	 *
	 * @param notifyType 通知类型
	 * @param map 必填参数
	 * @return
	 */
	private String judgeByNotifyType(String notifyType, Map<String, String> map) {
		StringBuilder resMsg = new StringBuilder();
		boolean flag = true;
		resMsg.append("通知类型为:" + notifyType + "时");
		for (String key : map.keySet()) {
			//System.out.println("key= "+key + " and value= " + map.get(key));
			//还款计划判断list的长度是否为0
			if ("repayPlanList".equals(key)) {
				if ("0".equals(map.get(key))) {
					resMsg.append("," + "参数:" + key + "必填");
					flag = false;
				}
			} else if (StringUtils.isEmpty(map.get(key))) {
				resMsg.append("," + "参数:" + key + "必填");
				flag = false;
			}
		}
		if (!flag) {
			return String.valueOf(resMsg);
		}
		return null;
	}

	/**
	 * 根据sourceId拿到资方名称
	 *
	 * @param sourceId
	 * @return
	 */

	private R<CoreOrganResultDto> queryFunderInfo(String sourceId) {
		CoreOrganQueryDto coreOrganQueryDto = new CoreOrganQueryDto();
		coreOrganQueryDto.setUserType(TradeStatus.TRADE_STATU_FAIL.value());
		coreOrganQueryDto.setUserId(sourceId);
		return coreFeign.queryOrganInfo(coreOrganQueryDto, SecurityConstants.FROM_IN);
	}

	/**
	 * 添加日志
	 *
	 * @param reqDto
	 * @return
	 */
	private boolean addLogInfo(ApiReqDto<DepositNotifyReqDto> reqDto
			, ResultRespDto respInfo, String invokeStatus, String respCode, String respMsg) {

		//添加资方接口对接日志
		CrCustomerOperateLog crCustomerOperateLog = new CrCustomerOperateLog();
		crCustomerOperateLog.setCustomerId(reqDto.getSourceId());
		crCustomerOperateLog.setOperateId(sequence.nextNo());
		crCustomerOperateLog.setInvokeType(InvokeTypeEnum.DEPOSIT_NOTIFY.getCode());
		if (reqDto.getContent() != null) {
			if (StringUtils.isNotEmpty(reqDto.getContent().getOrderId())) {
				crCustomerOperateLog.setOrderId(reqDto.getContent().getOrderId());
			} else {
				crCustomerOperateLog.setOrderId("null");
			}
		}
		crCustomerOperateLog.setHeadInfo(reqDto.getSourceId());
		R<CoreOrganResultDto> coreOrganResultDtoR = queryFunderInfo(reqDto.getSourceId());
		//这里暂时可以先写固定值,资方一旦多了，这里就可能有bug
		crCustomerOperateLog.setInvokeDrctn(InvokeTypeEnum.FUSHEN_TO_CHYDAN.getCode());

		DepositNotifyReqDto content = reqDto.getContent();
		JSONObject reqInfo = (JSONObject) JSON.toJSON(content);
		crCustomerOperateLog.setReqInfo(reqInfo);
		JSONObject respInfoJson = (JSONObject) JSONObject.toJSON(respInfo);
		crCustomerOperateLog.setRespInfo(respInfoJson);
		crCustomerOperateLog.setInvokeStatus(invokeStatus);
		crCustomerOperateLog.setRespCode(respCode);
		crCustomerOperateLog.setRespMsg(respMsg);
		boolean save = crCustomerOperateLogService.save(crCustomerOperateLog);
		if (save) {
			log.info("保证金通知,保存crCustomerOperateLog日志成功,{}", crCustomerOperateLog);
		} else {
			log.info("保证金通知,保存crCustomerOperateLog日志失败,{}", crCustomerOperateLog);
		}
		return save;
	}
}
