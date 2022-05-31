package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.controller.CrRepaymentPlanController;
import com.sunyard.woopay.credit.dto.req.DepositAmtChgInfo;
import com.sunyard.woopay.credit.dto.req.DepositAmtInfo;
import com.sunyard.woopay.credit.dto.req.DepositCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.DepositNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.LoanNotifyRespDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.CrCustomerOperateLog;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.entity.CrLoanCancelNotify;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.sendFunder.enums.DepositNotifyEnum;
import com.sunyard.woopay.credit.service.CrCustomerOperateLogService;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.credit.service.CrLoanCancelNotifyService;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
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

	@Autowired(required = false)
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired
	private Environment env;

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

	@Autowired
	private DepositPlatManager depositPlatManager;

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired
	private CrRepaymentPlanController crRepaymentPlanController;

	@Autowired
	private CrLoanCancelNotifyService crLoanCancelNotifyService;

	public R<ResultRespDto> depositChange(ApiReqDto<DepositNotifyReqDto> reqDto) {
		//定义返回类型
		ResultRespDto resultRespDto = new ResultRespDto();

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
			addLogInfo(reqDto, null, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.WRONG_PARAM.getCode(), RespCode.WRONG_PARAM.getMsg());
			log.info("保证金通知失败,错误原因为:{},流程结束", resultRespDto.getResultMsg());
			return R.failed(resultRespDto);
		}
		//根据通知类型判断是否字段必填
		switch (noticeType) {
			case "1":
			case "4":
			case "6":
				//冻结金额变的金额
				map.put("changeFrozenAmt", changeFrozenAmt);
				//当前保证金的比例
				map.put("depositRatio", depositRatio);
				//订单号
				map.put("orderId", orderId);
				break;
			case "2":
			case "3":
				//冻结金额变的金额
				map.put("changeFrozenAmt", changeFrozenAmt);
				//当前保证金的比例
				map.put("depositRatio", depositRatio);
				//订单号
				map.put("orderId", orderId);
				//还款计划列表
				map.put("repayPlanList", String.valueOf(repayPlanList.size()));
				break;
			case "5":
				break;
			default:
				log.error("通知类型:{}不在字典值内", noticeType);
				break;

		}
		String judgeRes = judgeByNotifyType(noticeType, map);
		if (judgeRes != null) {
			resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
			resultRespDto.setResultMsg(judgeRes);
			addLogInfo(reqDto, null, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.MISS_REQUIRED_PARAM.getCode(), RespCode.MISS_REQUIRED_PARAM.getMsg());
			log.info("保证金通知失败,错误原因为:{},流程结束", resultRespDto.getResultMsg());
			return R.failed(resultRespDto);
		}
		//根据sourceId拿到资方名称

		R<CoreOrganInfo> coreOrganResultDtoR = queryFunderInfo(sourceId);
		if (coreOrganResultDtoR == null) {
			resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
			resultRespDto.setResultMsg("查无该sourceId对应的资方信息,请联系拆蛋平台");
			//添加日志
			addLogInfo(reqDto, null, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
			return R.failed(resultRespDto);
		} else if (coreOrganResultDtoR.isFail()) {
			resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
			resultRespDto.setResultMsg("查无该sourceId对应的资方信息,错误信息:" + coreOrganResultDtoR.getMsg() + "请联系拆蛋平台");
			//添加日志
			addLogInfo(reqDto, null, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
			log.info("保证金通知失败,错误原因为:{},流程结束", resultRespDto.getResultMsg());
			return R.failed(resultRespDto);
		}
		//保存到数据库
		String funderName = coreOrganResultDtoR.getData().getName();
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
		if (repayPlanList.size() > 0) {
			crDepositFunderFlow.setRepayPlanList(repayPlanList);
		}

		//资方通知统一设置为F
		crDepositFunderFlow.setOperator("F");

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
				//判断是否需要通知平台记账  3收买撤销抵扣 ，5充值 通知平台记账
				if (DepositNotifyEnum.BUY_OFF_DEDUCTION.getCode().equals(noticeType)
						|| DepositNotifyEnum.RECHARGE.getCode().equals(noticeType)
				) {

					//资方调用，则设置funderId,noticeType,usableAmt,frozenAmt,changeUsableAmt,changeFrozenAmt属性
					DepositDTO dto = new DepositDTO();
					dto.setFunderId(crDepositFunderFlow.getFunderId());
					dto.setFunderName(crDepositFunderFlow.getFunderName());
					dto.setNoticeType(crDepositFunderFlow.getNoticeType());
					dto.setUsableAmt(crDepositFunderFlow.getUsableAmt());
					dto.setFrozenAmt(crDepositFunderFlow.getFrozenAmt());
					dto.setChangeFrozenAmt(crDepositFunderFlow.getChangeFrozenAmt());
					dto.setChangeUsableAmt(crDepositFunderFlow.getChangeUsableAmt());
					dto.setChangedTime(crDepositFunderFlow.getChangedTime());
					dto.setOrderId(crDepositFunderFlow.getOrderId());
					if (repayPlanList.size() > 0) {
						dto.setRepaymentPlan(repayPlanList);
					}

					//通知平台记账
					depositPlatManager.saveDepositPlat(dto);
				}
				//充值发送保证金充值邮件
				if (DepositNotifyEnum.RECHARGE.getCode().equals(noticeType)) {
					sendEmail(crDepositFunderFlow);
				}
				log.info("保证金通知,修改保证金资方统计信息表成功,{}", crDepositFunderFlow);
				resultRespDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
				resultRespDto.setResultMsg("保证金通知成功");
				//添加日志
				addLogInfo(reqDto, null, resultRespDto, InvokeTypeEnum.INVOKE_SUCC.getCode(), RespCode.SUCCESS.getCode(), RespCode.SUCCESS.getMsg());
				log.info("保证金通知成功,流程结束");
				return R.ok(resultRespDto);
			}
		}
		resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
		resultRespDto.setResultMsg("保证金通知失败");
		//添加日志
		addLogInfo(reqDto, null, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
		log.info("保证金通知失败,流程结束");
		return R.failed(resultRespDto);
	}

	/**
	 * 根据通知类型判断必填字段是否填了
	 *
	 * @param notifyType 通知类型
	 * @param map        必填参数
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
					resMsg.append(",参数:" + key + "非空");
					flag = false;
				}
			} else if (StringUtils.isEmpty(map.get(key))) {
				resMsg.append(",参数:" + key + "必填");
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
	private R<CoreOrganInfo> queryFunderInfo(String sourceId) {
		OrganInfoQueryDto organInfoQueryDto = new OrganInfoQueryDto();
		organInfoQueryDto.setOrganId(sourceId);
		organInfoQueryDto.setType("F");
		return coreFeign.queryOrgInfoByCondition(organInfoQueryDto);
	}

	/**
	 * 添加日志
	 *
	 * @param reqDto
	 * @return
	 */
	private boolean addLogInfo(ApiReqDto<DepositNotifyReqDto> reqDto, ApiReqDto<DepositCancelNotifyReqDto> dto
			, ResultRespDto respInfo, String invokeStatus, String respCode, String respMsg) {
		//添加资方接口对接日志
		CrCustomerOperateLog crCustomerOperateLog = new CrCustomerOperateLog();
		if (reqDto != null){

			crCustomerOperateLog.setCustomerId(reqDto.getSourceId());
		}else if (dto!= null){
			crCustomerOperateLog.setCustomerId(dto.getSourceId());
		}
		crCustomerOperateLog.setOperateId(sequence.nextNo());
		crCustomerOperateLog.setInvokeType(InvokeTypeEnum.DEPOSIT_NOTIFY.getCode());
		if (reqDto!= null) {
			if (StringUtils.isNotEmpty(reqDto.getContent().getOrderId())) {
				crCustomerOperateLog.setOrderId(reqDto.getContent().getOrderId());
			} else {
				crCustomerOperateLog.setOrderId("null");
			}
		} else if (dto != null){
			if (StringUtils.isNotEmpty(dto.getContent().getOrderId())) {
				crCustomerOperateLog.setOrderId(dto.getContent().getOrderId());
			} else {
				crCustomerOperateLog.setOrderId("null");
			}
		}
		if (reqDto!= null){

			crCustomerOperateLog.setHeadInfo(reqDto.getSourceId());
		}else if (dto!= null){
			crCustomerOperateLog.setHeadInfo(dto.getSourceId());
		}
		if (reqDto != null){

			R<CoreOrganInfo> coreOrganResultDtoR = queryFunderInfo(reqDto.getSourceId());
		}
		//这里暂时可以先写固定值,资方一旦多了，这里就可能有bug
		crCustomerOperateLog.setInvokeDrctn(InvokeTypeEnum.FUSHEN_TO_CHYDAN.getCode());
		if (reqDto != null){

			DepositNotifyReqDto content = reqDto.getContent();
			JSONObject reqInfo = (JSONObject) JSON.toJSON(content);
			crCustomerOperateLog.setReqInfo(reqInfo);
		}else if (dto != null){
			DepositCancelNotifyReqDto content = dto.getContent();
			JSONObject reqInfo = (JSONObject) JSON.toJSON(content);
			crCustomerOperateLog.setReqInfo(reqInfo);
		}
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

	public void sendEmail(CrDepositFunderFlow flow) {
		/**
		 *         - 邮件模板：
		 *           - 标题：【保证金通知】充值到账提醒
		 *           - 收件人：jieyu.shen@chydan.com；xiepeng@chydan.com；warning@chydan.com
		 *           - 正文：你好，【资方名称】已收到一笔保证金充值，并计入保证金总额，充值金额为【1,000】元，详情请查看：url
		 */
		//封装消息参数
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		//拿到保证金看板跳转链接地址
		String url = env.getProperty("depositLess.url");
		JSONObject requestJson = new JSONObject();
		EventParam eventParam = new EventParam();
		eventParam.setTemplateParam(requestJson);
		requestJson.put("url", url);
		requestJson.put("funderName", flow.getFunderName());
		requestJson.put("changeAmt", flow.getChangeUsableAmt());
		log.info("保证金充值通知邮件参数:{}", requestJson);
		messageNotifyRequestDto.setEventId("EventId_00020");
		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventParam);
		messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
	}


	/**
	 * 该接口主要是4014的核心业务逻辑代码
	 * 资方收买车撤销通知接口
	 *
	 * @param reqDto
	 * @return
	 */
	public R<ResultRespDto> depositCancelLoan(ApiReqDto<DepositCancelNotifyReqDto> reqDto) {
		/**
		 * 1.查询资方信息
		 * 2.根据订单号修改order_log_pay的deposit_loan_status为01-放款取消
		 * 3.修改还款计划表的deposit_loan_status为01-放款取消
		 * 4.封装cr_loan_cancel_notify对象存表
		 * 5.保存流水日志，cr_customer_operate_log
		 */

		ResultRespDto resultRespDto = new ResultRespDto();
		if (null != reqDto.getSourceId()) {

			R<CoreOrganInfo> coreOrganInfoR = queryFunderInfo(reqDto.getSourceId());
			if (coreOrganInfoR == null || coreOrganInfoR.isFail()) {

				resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
				resultRespDto.setResultMsg("无资方信息,请联系拆蛋检查sourceId");
				addLogInfo(null, reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
				return R.failed(resultRespDto);
			}
			//成功拿到了资方信息
			DepositCancelNotifyReqDto content = reqDto.getContent();
			if (content.getOrderId() != null) {
				try {
					R r = woopayOrderFeign.updateDepositStatusById(PayOrderQueryReqDto.build(content.getOrderId(),null), SecurityConstants.FROM_IN);
					if (r != null) {
						if (r.isFail()) {
							resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
							resultRespDto.setResultMsg("修改订单表放款状态失败");
							addLogInfo(null, reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
							return R.failed(resultRespDto);
						}
						//修改订单表成功
						if (content.getRepayPlanList() != null) {

							R r1 = crRepaymentPlanController.updDepositStatusById(content.getRepayPlanList());
							if (r1 != null) {
								if (r1.isFail()) {
									resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
									resultRespDto.setResultMsg("修改还款计划列表收买撤销状态失败");
									addLogInfo(null, reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
									return R.failed(resultRespDto);
								}
							}
							//修改还款计划成功

							//准备存表
							CrLoanCancelNotify crLoanCancelNotify = new CrLoanCancelNotify();
							BeanUtils.copyProperties(content, crLoanCancelNotify);
							//还款计划列表
							crLoanCancelNotify.setRepayPlanList(content.getRepayPlanList());
							//原因
							crLoanCancelNotify.setReason(content.getContent());
							crLoanCancelNotify.setFunderId(coreOrganInfoR.getData().getOrganId());
							crLoanCancelNotify.setFunderName(coreOrganInfoR.getData().getName());
							LocalDateTime changeTime = LocalDateTime.parse(content.getChangedTime(), DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
							crLoanCancelNotify.setChangedTime(changeTime);
							crLoanCancelNotify.setRefundAmt(new BigDecimal(content.getRefundAmt()));
							boolean save = crLoanCancelNotifyService.save(crLoanCancelNotify);
							if (save) {
								resultRespDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
								resultRespDto.setResultMsg("收买撤销通知成功");
								//发送邮件
								ResultRespDto resultRespDto1 = sendDepositLoanCancelMsg(crLoanCancelNotify.getOrderId(), content.getRefundAmt());
								if (resultRespDto1 != null){
									if (TradeStatus.TRADE_STATU_SUCCESS.value().equals(resultRespDto1.getResult())){

									//添加日志
									addLogInfo(null, reqDto, resultRespDto, InvokeTypeEnum.INVOKE_SUCC.getCode(), RespCode.SUCCESS.getCode(), RespCode.SUCCESS.getMsg());
									return R.ok(resultRespDto);
									}
								}
							}
						}
					}
				} catch (Exception e) {
					log.error("修改订单表放款状态异常,{}", e.getMessage());
				}
			}
		}
		resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
		resultRespDto.setResultMsg("收买撤销通知失败");
		return R.failed(resultRespDto);
	}

	/**
	 * 收买撤销发送邮件预警
	 *
	 * @param orderId   订单号
	 * @param refundAmt 退款金额
	 */
	public ResultRespDto sendDepositLoanCancelMsg(String orderId, String refundAmt) {
		ResultRespDto resultRespDto = new ResultRespDto();
		try {
			R<OrderLogPay> orderLogPayR = woopayOrderFeign.queryTotalAmtById(PayOrderQueryReqDto.build(orderId,null),  SecurityConstants.FROM_IN);
			if (orderLogPayR != null) {
				if (orderLogPayR.isSuccess()) {
					OrderLogPay orderLogPay = orderLogPayR.getData();
					if (orderLogPay != null) {
						String totalAmt = String.valueOf(orderLogPay.getOrderSumAmt());
						//封装参数,准备发送邮件

						//封装消息参数
						MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
						JSONObject requestJson = new JSONObject();
						EventParam eventParam = new EventParam();

						requestJson.put("orderId", orderId);
						requestJson.put("totalAmt", totalAmt);
						requestJson.put("refundAmt", refundAmt);

						messageNotifyRequestDto.setEventId("EventId_00022");
						eventParam.setTemplateParam(requestJson);
						messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
						messageNotifyRequestDto.setEventParam(eventParam);
						//发送消息
						messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
						resultRespDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
						resultRespDto.setResultMsg("资方收买撤销通知,已发邮件预警，参数信息:orderId:" + orderId + ",totalAmt:" + totalAmt + ",refundAmt:" + refundAmt);
						log.info("资方收买撤销通知,已发邮件预警");
						return resultRespDto;
					}

				}
				//
				resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
				resultRespDto.setResultMsg("获取订单总金额异常,无法发邮件预警");
				return resultRespDto;
			}
		} catch (Exception e) {
			log.error("保证金获取订单总金额，发送邮件预警异常,{}", e.getMessage());

		}

		resultRespDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
		resultRespDto.setResultMsg("资方收买撤销通知,发邮件预警异常");
		return resultRespDto;

	}

}