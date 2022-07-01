package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.codingapi.tx.annotation.TxTransaction;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.DepositCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.DepositNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.MarkDepositStatusReqDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import com.sunyard.woopay.credit.entity.*;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.service.*;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.dto.req.DepositLoanCancelReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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
	private CrLoanCancelNotifyService crLoanCancelNotifyService;

	@Autowired
	private CrRepaymentPlanService planService;


	/**
	 * 4012接口-业务流程如下
	 * 1. 根据4012接口校验通知类型是否在枚举值中。如果不在返回通知类型有误，否则进入2
	 * 2. 字段判断和业务判断
	 * 2.1  进行字段非空判断
	 * 2.2 通知类型为2，3,进行业务判断，如果是2：回购，判断还款计划id是否逾期六天；如果是3：取消放款，判断4014是否有该订单的通知，判断订单号，还款计划，变动金额是否正确, 正确进入3
	 * 3. 根据sourceId查询到资方信息，如果没有，返回错误信息查无该资方信息，否则进入4
	 * 4. 通知类型为3，到cr_loan_cancel_notify根据orderId拿到撤销放款的原因
	 * 5. 通知类型为3，5通知平台记账
	 * 6. 通知类型为5，发送充值邮件
	 * 7. 封装保证金流水对象，准备存表cr_deposit_funder_flow
	 * 8. 修改保证金资方统计表cr_deposit_funder_info的资方统计的数据
	 * 9. 保存日志，流程结束
	 *
	 * @param reqDto
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public R<ResultRespDto> funderNotifyDepositChng(ApiReqDto<DepositNotifyReqDto> reqDto) {
		//定义返回dto
		ResultRespDto respDto = new ResultRespDto();
		//参数校验
		reqDto.validateParam();
		reqDto.getContent().validateParam();
		try {
			//先判断通知类型为3,有没有发4014通知
			//如果是撤销放款，通知类型为3，到cr_loan_cancel_notify表中查对应orderId的原因
			String remark = "";
			if (DepositNotifyEnum.BUY_OFF_DEDUCTION.getCode().equals(reqDto.getContent().getNoticeType())) {
				QueryWrapper<CrLoanCancelNotify> queryWrapper = new QueryWrapper<>();
				queryWrapper.eq("order_id", reqDto.getContent().getOrderId());
				CrLoanCancelNotify cancelNotify = crLoanCancelNotifyService.getOne(queryWrapper);
				if (cancelNotify == null) {
					respDto.setResult(BizDealError.CR_LACK_4014_NOTIFY.getCode());
					respDto.setResultMsg(BizDealError.CR_LACK_4014_NOTIFY.getMsg());
					addLogInfo(reqDto, null, respDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
					log.info("保证金通知失败,错误原因为:{},流程结束", respDto.getResultMsg());
					return R.failed(respDto);
				}
				remark = cancelNotify.getReason();
			}
			//进行业务逻辑校验
			ResultRespDto resultRespDto = loginJudge(reqDto.getContent());
			if (!TradeStatus.TRADE_STATU_SUCCESS.value().equals(resultRespDto.getResult())) {
				respDto.setResult(resultRespDto.getResult());
				respDto.setResultMsg(resultRespDto.getResultMsg());
				addLogInfo(reqDto, null, respDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.WRONG_PARAM.getCode(), RespCode.WRONG_PARAM.getMsg());
				log.info("保证金通知失败,错误原因为:{},流程结束", respDto.getResultMsg());
				return R.failed(respDto);
			}
			//拿到资方信息
			R<CoreOrganInfo> organInfoR = queryFunderInfo(reqDto.getSourceId());
			if (organInfoR == null || organInfoR.isFail()) {
				respDto.setResult(BizDealError.CR_NO_FUNDER_INFO.getCode());
				respDto.setResultMsg(BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg());
				addLogInfo(reqDto, null, respDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
				log.info("保证金通知失败,错误原因为:{},流程结束", respDto.getResultMsg());
				return R.failed(respDto);
			}
			if (DepositNotifyEnum.BUY_OFF_DEDUCTION.getCode().equals(reqDto.getContent().getNoticeType())){
				//通知类型为：撤销放款对订单表和还款计划表进行打标
				MarkDepositStatusReqDto markDepositStatusReqDto = new MarkDepositStatusReqDto();
				markDepositStatusReqDto.setOrderId(reqDto.getContent().getOrderId());
				markDepositStatusReqDto.setRepayPlanList(reqDto.getContent().getRepayPlanList());
				ResultRespDto resultRespDto1 = markDepositStatus(markDepositStatusReqDto, DepositLoanStatusEnum.LOAN_IS_DENY.getCode());
				//返回不是成功，就返回资方报错
				if (!(TradeStatus.TRADE_STATU_SUCCESS.value().equals(resultRespDto1.getResult()))) {
					resultRespDto.setResult(resultRespDto1.getResult());
					resultRespDto.setResultMsg(resultRespDto1.getResultMsg());
					addLogInfo(reqDto, null, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
					log.info("保证金通知失败,响应结果:{}", resultRespDto);
					return R.failed(resultRespDto);
				}
			}
			// 如果通知类型为3，5通知平台记账
			if (DepositNotifyEnum.notifyPlat(reqDto.getContent().getNoticeType())) {
				notifyPlatDeposit(reqDto.getContent(), organInfoR.getData().getOrganId(), organInfoR.getData().getName());
			}
			//封装对象
			CrDepositFunderFlow crDepositFunderFlow = new CrDepositFunderFlow();
			crDepositFunderFlow.setFunderId(reqDto.getSourceId());
			crDepositFunderFlow.setFunderName(organInfoR.getData().getName());
			crDepositFunderFlow.setChangedTime(LocalDateTime.parse(reqDto.getContent().getChangedTime(), DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
			crDepositFunderFlow.setNoticeType(reqDto.getContent().getNoticeType());
			crDepositFunderFlow.setDepositRatio(new BigDecimal(reqDto.getContent().getDepositAmtChgInfo().getDepositRatio()));
			crDepositFunderFlow.setUsableAmt(new BigDecimal(reqDto.getContent().getDepositAmtInfo().getUsableAmt()));
			crDepositFunderFlow.setFrozenAmt(new BigDecimal(reqDto.getContent().getDepositAmtInfo().getFrozenAmt()));
			crDepositFunderFlow.setChangeFrozenAmt(new BigDecimal(reqDto.getContent().getDepositAmtChgInfo().getChangeFrozenAmt()));
			crDepositFunderFlow.setChangeUsableAmt(new BigDecimal(reqDto.getContent().getDepositAmtChgInfo().getChangeUsableAmt()));
			crDepositFunderFlow.setOrderId(reqDto.getContent().getOrderId());
			crDepositFunderFlow.setRemark(remark);
			if (reqDto.getContent().getRepayPlanList().size() > 0) {
				crDepositFunderFlow.setRepayPlanList(reqDto.getContent().getRepayPlanList());
			}
			//资方通知统一设置为F
			crDepositFunderFlow.setOperator(BlngSrcTpEnum.FUNDER.getCode());
			//通知类型为5 发送充值到账邮件
			if (DepositNotifyEnum.RECHARGE.getCode().equals(reqDto.getContent().getNoticeType())) {
				sendEmail(crDepositFunderFlow);
			}
			//保存到流水表中
			boolean save = crDepositFunderFlowService.save(crDepositFunderFlow);
			if (save) {
				//更新crDepositFunderInfo
				CrDepositFunderInfo crDepositFunderInfo = new CrDepositFunderInfo();
				crDepositFunderInfo.setFunderId(reqDto.getSourceId());
				crDepositFunderInfo.setFunderName(organInfoR.getData().getName());
				crDepositFunderInfo.setUsableAmt(new BigDecimal(reqDto.getContent().getDepositAmtInfo().getUsableAmt()));
				crDepositFunderInfo.setFrozenAmt(new BigDecimal(reqDto.getContent().getDepositAmtInfo().getFrozenAmt()));
				BigDecimal totalAmt = new BigDecimal(reqDto.getContent().getDepositAmtInfo().getUsableAmt()).add(new BigDecimal(reqDto.getContent().getDepositAmtInfo().getFrozenAmt()));
				crDepositFunderInfo.setTotalAmt(totalAmt);
				int i = crDepositFunderInfoService.updateByFunderId(crDepositFunderInfo);
				if (i > 0) {
					//更新crDepositFunderInfo成功
					respDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
					respDto.setResultMsg("保证金通知成功");
					//添加日志
					addLogInfo(reqDto, null, respDto, InvokeTypeEnum.INVOKE_SUCC.getCode(), RespCode.SUCCESS.getCode(), RespCode.SUCCESS.getMsg());
					log.info("保证金通知成功,流程结束");
					return R.ok(respDto);
				}
			}
		} catch (Exception e) {
			log.error("保证金通知异常,{}", e.getMessage());
		}
		respDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
		respDto.setResultMsg("保证金通知失败");
		//添加日志
		addLogInfo(reqDto, null, respDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
		log.info("保证金通知失败,流程结束");
		return R.failed(respDto);
	}

	private void notifyPlatDeposit(DepositNotifyReqDto reqDto, String funderId, String funderName) {
		//资方调用，则设置funderId,noticeType,usableAmt,frozenAmt,changeUsableAmt,changeFrozenAmt属性
		DepositDTO dto = new DepositDTO();
		BeanUtils.copyProperties(reqDto, dto);
		dto.setFunderId(funderId);
		dto.setFunderName(funderName);
		dto.setUsableAmt(new BigDecimal(reqDto.getDepositAmtInfo().getUsableAmt()));
		dto.setFrozenAmt(new BigDecimal(reqDto.getDepositAmtInfo().getFrozenAmt()));
		dto.setChangeFrozenAmt(new BigDecimal(reqDto.getDepositAmtChgInfo().getChangeFrozenAmt()));
		dto.setChangeUsableAmt(new BigDecimal(reqDto.getDepositAmtChgInfo().getChangeUsableAmt()));
		dto.setChangedTime(LocalDateTime.parse(reqDto.getChangedTime(), DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
		if (reqDto.getRepayPlanList().size() > 0) {
			dto.setRepaymentPlan(reqDto.getRepayPlanList());
		}
		//通知平台记账
		depositPlatManager.saveDepositPlat(dto);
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
		crCustomerOperateLog.setOperateId(sequence.nextNo());

		//这里暂时可以先写固定值,资方一旦多了，这里就可能有bug
		crCustomerOperateLog.setInvokeDrctn(InvokeTypeEnum.FUSHEN_TO_CHYDAN.getCode());
		JSONObject respInfoJson = (JSONObject) JSONObject.toJSON(respInfo);
		crCustomerOperateLog.setRespInfo(respInfoJson);
		crCustomerOperateLog.setInvokeStatus(invokeStatus);
		crCustomerOperateLog.setRespCode(respCode);
		crCustomerOperateLog.setRespMsg(respMsg);
		if (reqDto != null) {
			//保证金通知
			crCustomerOperateLog.setInvokeType(InvokeTypeEnum.DEPOSIT_NOTIFY.getCode());
			DepositNotifyReqDto content = reqDto.getContent();
			JSONObject reqJson = (JSONObject) JSON.toJSON(content);
			crCustomerOperateLog.setReqInfo(reqJson);
			crCustomerOperateLog.setHeadInfo(reqDto.getSourceId());
			crCustomerOperateLog.setCustomerId(reqDto.getSourceId());
			if (StringUtils.isNotEmpty(reqDto.getContent().getOrderId())) {
				crCustomerOperateLog.setOrderId(reqDto.getContent().getOrderId());
			}
		} else if (dto != null) {
			crCustomerOperateLog.setInvokeType(InvokeTypeEnum.LOAN_DENY.getCode());
			DepositCancelNotifyReqDto content = dto.getContent();
			JSONObject reqInfo = (JSONObject) JSON.toJSON(content);
			crCustomerOperateLog.setReqInfo(reqInfo);
			crCustomerOperateLog.setHeadInfo(dto.getSourceId());
			crCustomerOperateLog.setCustomerId(dto.getSourceId());
			if (StringUtils.isNotEmpty(dto.getContent().getOrderId())) {
				crCustomerOperateLog.setOrderId(dto.getContent().getOrderId());
			}
		}

		boolean save = crCustomerOperateLogService.save(crCustomerOperateLog);
		if (save) {
			log.info("保存日志成功,{}", crCustomerOperateLog);
		} else {
			log.info("保存日志失败,{}", crCustomerOperateLog);
		}
		return save;
	}

	/**
	 * 资方充值到账邮件通知
	 *
	 * @param flow
	 */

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
	 * 资方通知收买撤销通知接口
	 *
	 * @param reqDto
	 * @return
	 */
	@TxTransaction(isStart = true)
	@Transactional(rollbackFor = Exception.class)
	public R<ResultRespDto> depositCancelLoan(ApiReqDto<DepositCancelNotifyReqDto> reqDto) {
		/**
		 * 1.查询资方信息
		 * 2.逻辑校验
		 * 2.根据订单号修改order_log_pay的deposit_loan_status为01-放款取消
		 * 3.修改还款计划表的deposit_loan_status为01-放款取消
		 * 4.封装cr_loan_cancel_notify对象存表
		 * 5.保存流水日志，cr_customer_operate_log
		 */

		ResultRespDto resultRespDto = new ResultRespDto();
		if (null != reqDto.getSourceId()) {
			//查询资方基本信息
			R<CoreOrganInfo> coreOrganInfoR = queryFunderInfo(reqDto.getSourceId());
			if (coreOrganInfoR == null || coreOrganInfoR.isFail()) {
				resultRespDto.setResult(BizDealError.CR_NO_FUNDER_INFO.getCode());
				resultRespDto.setResultMsg(BizDealError.CR_NO_FUNDER_INFO.getMsg());
				addLogInfo(null, reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
				log.info("收买撤销通知接口,响应结果:{}", resultRespDto);
				return R.failed(resultRespDto);
			}
			//成功拿到了资方信息
			DepositCancelNotifyReqDto content = reqDto.getContent();
			//逻辑校验
			ResultRespDto respDto = loginCheckLoanCancelNotify(content);
			if (!(TradeStatus.TRADE_STATU_SUCCESS.value().equals(respDto.getResult()))) {
				resultRespDto.setResult(respDto.getResult());
				resultRespDto.setResultMsg(respDto.getResultMsg());
				addLogInfo(null, reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
				log.info("收买撤销通知接口,逻辑校验失败,响应结果:{}", resultRespDto);
				return R.failed(resultRespDto);
			}
			if (content.getOrderId() != null) {
				try {
					//修改订单表撤销放款状态为：通知收买撤销,还款计划表撤销放款状态为：通知收买撤销
					MarkDepositStatusReqDto markDepositStatusReqDto = new MarkDepositStatusReqDto();
					markDepositStatusReqDto.setRepayPlanList(content.getRepayPlanList());
					markDepositStatusReqDto.setOrderId(content.getOrderId());
					ResultRespDto resultRespDto2 = markDepositStatus(markDepositStatusReqDto, DepositLoanStatusEnum.LOAN_DENY_NOTIFY.getCode());
					//返回不是成功，就返回资方报错
					if (!(TradeStatus.TRADE_STATU_SUCCESS.value().equals(resultRespDto2.getResult()))) {
							resultRespDto.setResult(resultRespDto2.getResult());
							resultRespDto.setResultMsg(resultRespDto2.getResultMsg());
							addLogInfo(null, reqDto, resultRespDto, InvokeTypeEnum.INVOKE_FAILD.getCode(), RespCode.FAIL.getCode(), RespCode.FAIL.getMsg());
							log.info("收买撤销通知接口,响应结果:{}", resultRespDto);
							return R.failed(resultRespDto);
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
						//发送邮件
						ResultRespDto resultRespDto1 = sendDepositLoanCancelMsg(crLoanCancelNotify.getOrderId(), content.getRefundAmt());
						if (resultRespDto1 != null) {
							if (TradeStatus.TRADE_STATU_SUCCESS.value().equals(resultRespDto1.getResult())) {
								//添加日志
								resultRespDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
								resultRespDto.setResultMsg("收买撤销通知成功");
								addLogInfo(null, reqDto, resultRespDto, InvokeTypeEnum.INVOKE_SUCC.getCode(), RespCode.SUCCESS.getCode(), RespCode.SUCCESS.getMsg());
								log.info("收买撤销通知接口,响应结果:{}", resultRespDto);
								return R.ok(resultRespDto);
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
		log.info("收买撤销通知接口,响应结果:{}", resultRespDto);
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
			R<OrderLogPay> orderLogPayR = woopayOrderFeign.queryTotalAmtById(PayOrderQueryReqDto.build(orderId, null), SecurityConstants.FROM_IN);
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
						//拿到管理端跳转的链接地址
						requestJson.put("url",env.getProperty("loanCancel.url"));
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

	/**
	 * 4012接口-进行业务判断
	 *
	 * @param reqDto
	 */
	public ResultRespDto loginJudge(DepositNotifyReqDto reqDto) {
		//定义返回结果
		ResultRespDto respDto = new ResultRespDto();
		//5 充值 不做校验
		if (DepositNotifyEnum.RECHARGE.getCode().equals(reqDto.getNoticeType())) {
			log.info("保证金通知校验,充值不做校验");
			respDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
			return respDto;
		}
		try {
			//通知类型只可能是2，3
			//根据订单号和通知类型,资方通知F是否已经发过4012
			LambdaQueryWrapper<CrDepositFunderFlow> lambdaQueryWrapper = new LambdaQueryWrapper<>();
			lambdaQueryWrapper.eq(CrDepositFunderFlow::getOrderId, reqDto.getOrderId())
					.eq(CrDepositFunderFlow::getOperator, OrganTypeEnum.FUNDER.getType())
					.eq(CrDepositFunderFlow::getNoticeType, reqDto.getNoticeType());
			int count = crDepositFunderFlowService.count(lambdaQueryWrapper);
			//如果有送过，那就返回已推送
			if (count > 0) {
				//已经通知过了
				log.info("保证金通知校验,根据订单号:{},通知类型:{}查到之前通知{}次,校验失败",reqDto.getOrderId(),reqDto.getNoticeType(),count);
				respDto.setResult(BizDealError.CR_IS_NOTIFIED.getCode());
				respDto.setResultMsg(BizDealError.CR_IS_NOTIFIED.getMsg());
				return respDto;
			}
			//根据资方送的订单id，查询订单信息
			PayOrderQueryReqDto dto = new PayOrderQueryReqDto();
			dto.setOrderId(reqDto.getOrderId());
			R<OrderLogPay> r = woopayOrderFeign.queryTotalAmtById(dto, SecurityConstants.FROM_IN);
			//判断送过来的订单号在我们系统里面是否存在
			if (r == null || r.isFail()) {
				log.info("保证金通知校验,查询订单信息失败,校验失败");
				respDto.setResult(BizDealError.CR_CHECK_ORDER_ID.getCode());
				respDto.setResultMsg(BizDealError.CR_CHECK_ORDER_ID.getMsg());
				return respDto;
			}else {
				/**
				 * 到此就说明拿到了订单信息
				 * 拿资方送的还款计划查我们的表
				 */
				List<String> repayPlanList = reqDto.getRepayPlanList();
				LambdaQueryWrapper<CrRepaymentPlan> wrapper = new LambdaQueryWrapper<>();
				wrapper.eq(CrRepaymentPlan::getPayOrderId, reqDto.getOrderId())
						.in(CrRepaymentPlan::getRepayPlanId, repayPlanList)
						.last(" order by CURRENT_DAY ");
				List<CrRepaymentPlan> plans = planService.list(wrapper);

				if (CollectionUtils.isNotEmpty(plans)) {
					//我们库里面还款计划id
					ArrayList<String> repayList = new ArrayList<>();
					for (CrRepaymentPlan plan : plans) {
						repayList.add(plan.getRepayPlanId());
					}
					if (repayPlanList.size() != plans.size() || !repayList.containsAll(repayPlanList)) {
						log.info("保证金校验,资方送的还款计划:{},平台查到的还款计划:{},校验未通过",reqDto.getRepayPlanList(),plans);
						respDto.setResult(BizDealError.CR_CHECK_REPAY_ID.getCode());
						respDto.setResultMsg(BizDealError.CR_CHECK_REPAY_ID.getMsg());
						return respDto;
					}
					if (DepositNotifyEnum.OVERDUE_DEDUCTION.getCode().equals(reqDto.getNoticeType())) {
						//逾期回购的情况，判断送的最小的期数是否逾期小于6天
						if (plans.get(0).getOverdueDay().compareTo(6) < 0) {
							//逾期未超过6天
							log.info("保证金校验,回购(逾期抵扣)逾期,平台查到的逾期{}天",plans.get(0).getOverdueDay());
							respDto.setResult(BizDealError.CR_OVERDUE_LESS_SIX.getCode());
							respDto.setResultMsg(BizDealError.CR_OVERDUE_LESS_SIX.getMsg());
							return respDto;
						}
						log.info("保证金校验成功");
						respDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
						return respDto;
					} else if (DepositNotifyEnum.BUY_OFF_DEDUCTION.getCode().equals(reqDto.getNoticeType())) {
							/*
								3,撤销放款
								如果4014收买撤销通知1号发，此时必须3号才接受，这个必须在4014后两天，这个判断天的逻辑
								先判断还款计划是否已经退款，已退款就返回报错，否则进入下面的三步
								判断订单表是否已打标
								判断还款计划是否已经打标
								判断4014有没有存表
							 */
						//f标记还款计划是否打标
						int f = 0;
						for (int i = 0; i < plans.size(); i++) {
							if (CreditRepayStatusEnum.REFUND_SUCCESS.getCode().equals(plans.get(i).getRepayStatus())) {
								//退款成功
								log.info("保证金校验通知,撤销放款(收买撤销),查到当前订单:{}中有退款成功,校验失败",reqDto.getOrderId());
								respDto.setResult(BizDealError.CR_ORDER_IS_REFUND.getCode());
								respDto.setResultMsg(BizDealError.CR_ORDER_IS_REFUND.getMsg());
								return respDto;
							} else if (DepositLoanStatusEnum.LOAN_DENY_NOTIFY.getCode().equals(plans.get(i).getDepositLoanStatus())) {
								//还款计划已经打标
								f++;
							}
						}
						 if (DepositLoanStatusEnum.LOAN_DENY_NOTIFY.getCode().equals(r.getData().getDepositLoanStatus()) && f == reqDto.getRepayPlanList().size()) {
							//还款计划和订单都打标了，判断是否两天后通知的
							LambdaQueryWrapper<CrLoanCancelNotify> wrapper1 = new LambdaQueryWrapper<>();
							wrapper1.eq(CrLoanCancelNotify::getOrderId, reqDto.getOrderId());
							CrLoanCancelNotify cancelNotify = crLoanCancelNotifyService.getOne(wrapper1);
							//资方送4012保证金撤销放款的变动时间
							LocalDate depositChange = LocalDate.parse(reqDto.getChangedTime(), DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
							//资方送的4014收买撤销通知的变动时间
							LocalDate cancelNoticeDate = LocalDate.of(cancelNotify.getChangedTime().getYear(), cancelNotify.getChangedTime().getMonth(), cancelNotify.getChangedTime().getDayOfMonth());
							Long days = depositChange.toEpochDay() - cancelNoticeDate.toEpochDay();
							if (days < 2L) {
								//不等于两天
								log.info("保证金校验,撤销放款(收买撤销),通知间隔{}天,校验失败",days);
								respDto.setResult(BizDealError.CR_NOT_TWO_DAY.getCode());
								respDto.setResultMsg(BizDealError.CR_NOT_TWO_DAY.getMsg());
								return respDto;
							}
							respDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
							respDto.setResultMsg("逻辑校验成功");
							log.info("保证金校验成功");
							return respDto;
						}
					}
				}else {
					respDto.setResult(BizDealError.CR_CHECK_REPAY_ID.getCode());
					respDto.setResultMsg(BizDealError.CR_CHECK_REPAY_ID.getMsg());
					return respDto;
				}

			}
		} catch (Exception e) {
			log.error("保证金通知,逻辑校验异常,{}", e.getMessage());
		}
		respDto.setResult(BizDealError.CR_LOGIN_CHECK_EXPT.getCode());
		respDto.setResultMsg(BizDealError.CR_LOGIN_CHECK_EXPT.getMsg());
		return respDto;
	}

	/**
	 * 4014接口做逻辑校验
	 * 1.根据订单号检查是否发过收买撤销通知
	 * 2.检查订单号是否存在
	 * 3.检查还款计划个数是否正确
	 * 3.1检查还款计划状态是否未还款和未退款
	 * 4.检查退资方金额是否相等
	 *
	 * @return
	 */
	public ResultRespDto loginCheckLoanCancelNotify(DepositCancelNotifyReqDto reqDto) {
		//定义返回结果
		ResultRespDto respDto = new ResultRespDto();
		//优先判断订单号是否之前有通知过取消放款
		LambdaQueryWrapper<CrLoanCancelNotify> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		lambdaQueryWrapper.eq(CrLoanCancelNotify::getOrderId, reqDto.getOrderId());
		int count = crLoanCancelNotifyService.count(lambdaQueryWrapper);
		if (count > 0) {
			//已经通知过了
			log.info("收买撤销通知逻辑校验,资方送的{}已经通知过,校验失败",reqDto);
			respDto.setResult(BizDealError.CR_IS_NOTIFIED.getCode());
			respDto.setResultMsg(BizDealError.CR_IS_NOTIFIED.getMsg());
			return respDto;
		}
		//1.根据订单信息查询
		//根据资方送的订单id，查询订单信息
		PayOrderQueryReqDto dto = new PayOrderQueryReqDto();
		dto.setOrderId(reqDto.getOrderId());
		try {
			R<OrderLogPay> r = woopayOrderFeign.queryTotalAmtById(dto, SecurityConstants.FROM_IN);
			if (r == null) {
				log.info("收买撤销通知逻辑校验,根据资方送的orderId:{}查询订单信息失败,校验失败",reqDto.getOrderId());
				respDto.setResult(BizDealError.CR_CHECK_ORDER_ID.getCode());
				respDto.setResultMsg(BizDealError.CR_CHECK_ORDER_ID.getMsg());
				return respDto;
			} else if (r.isFail()) {
				log.info("收买撤销通知逻辑校验,根据资方送的orderId:{}查询订单信息失败,校验失败",reqDto.getOrderId());
				respDto.setResult(BizDealError.CR_CHECK_ORDER_ID.getCode());
				respDto.setResultMsg(BizDealError.CR_CHECK_ORDER_ID.getMsg());
				return respDto;
			} else {
				//订单信息查询成功
				//查询还款计划信息
				List<String> repayPlanList = reqDto.getRepayPlanList();
				LambdaQueryWrapper<CrRepaymentPlan> wrapper = new LambdaQueryWrapper<>();
				wrapper.eq(CrRepaymentPlan::getPayOrderId, reqDto.getOrderId())
						.in(CrRepaymentPlan::getRepayPlanId, repayPlanList)
						.last(" order by CURRENT_DAY ");
				List<CrRepaymentPlan> plans = planService.list(wrapper);
				//计算我们该还给资方的钱
				BigDecimal loanAmt = BigDecimal.ZERO;
				//校验资方送的和我们查的还款计划是否一致
				if (CollectionUtils.isNotEmpty(repayPlanList)) {
					if (repayPlanList.size() == plans.size()) {
						//个数一样说明对应的还款计划送的没有问题
						//再校验这些还款计划是否已还款，如果没有还款那么
						for (CrRepaymentPlan plan : plans) {
							//如果我们还款计划查出来资方送的，并没有还款和退款,计算我们该还资方的金额
							if (!(CreditRepayStatusEnum.REFUND_SUCCESS.getCode().equals(plan.getRepayStatus())||
									CreditRepayStatusEnum.REPAY_SUCCESS.getCode().equals(plan.getRepayStatus()))) {
								loanAmt = loanAmt.add(plan.getPlanRepayAmt());
							} else {
								//还款计划已还款
								log.info("收买撤销通知逻辑校验,资方过来的还款计划列表{}有已还款或已退款,校验失败",reqDto.getRepayPlanList());
								respDto.setResult(BizDealError.CR_IS_REFUND.getCode());
								respDto.setResultMsg(BizDealError.CR_IS_REFUND.getMsg());
								return respDto;
							}
						}
						//校验资方送的退还金额和我算的金额不相等
						if (!(loanAmt.compareTo(new BigDecimal(reqDto.getRefundAmt())) == 0)) {
							log.info("收买撤销通知逻辑校验,资方送过来的退款金额:{},平台算的退资方金额:{},校验失败",reqDto.getRefundAmt(),loanAmt);
							respDto.setResult(BizDealError.CR_MIS_MATCH_MONEY.getCode());
							respDto.setResultMsg(BizDealError.CR_MIS_MATCH_MONEY.getMsg());
							return respDto;
						} else {
							log.info("收买撤销通知逻辑校验成功");
							respDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
							respDto.setResultMsg("逻辑校验成功");
							return respDto;
						}
					} else {
						log.info("收买撤销通知逻辑校验,资方送过来的还款计划个数:{},平台查到的还款计划个数:{},校验失败",reqDto.getRepayPlanList().size(),plans.size());
						respDto.setResult(BizDealError.CR_CHECK_REPAY_ID.getCode());
						respDto.setResultMsg(BizDealError.CR_CHECK_REPAY_ID.getMsg());
						return respDto;
					}
				}
			}
		} catch (Exception e) {
			log.error("收买撤销通知,逻辑校验异常,{}", e.getMessage());
		}
		respDto.setResult(BizDealError.CR_LOGIN_CHECK_EXPT.getCode());
		respDto.setResultMsg(BizDealError.CR_LOGIN_CHECK_EXPT.getMsg());
		return respDto;
	}

	/**
	 * 收买撤销通知和保证金抵扣收买撤销标记订单和还款计划状态
	 *
	 * @return
	 */
	@TxTransaction
	@Transactional(rollbackFor = Exception.class)
	public ResultRespDto markDepositStatus(MarkDepositStatusReqDto dto,String depositStatus){

		ResultRespDto resultRespDto = new ResultRespDto();
		//修改订单表撤销放款状态
		DepositLoanCancelReqDto loanCancelReqDto = new DepositLoanCancelReqDto();
		loanCancelReqDto.setOrderId(dto.getOrderId());
		//修改状态为通知收买撤销
		loanCancelReqDto.setDepositLoanCancel(depositStatus);
		R r = woopayOrderFeign.updateDepositStatusById(loanCancelReqDto, SecurityConstants.FROM_IN);
		R r1 = planService.updDepositStatusById(dto.getRepayPlanList(), depositStatus);
		if (r == null || r.isFail()){
			//订单为Null
			resultRespDto.setResult(BizDealError.CR_FAIL_UPDATE_ORDER_STATUS.getCode());
			resultRespDto.setResultMsg(BizDealError.CR_FAIL_UPDATE_ORDER_STATUS.getMsg());
			return resultRespDto;
		}
		if (r1 == null || r1.isFail()){
			//还款计划为null
			resultRespDto.setResult(BizDealError.CR_FAIL_UPDATE_REPAN_STATUS.getCode());
			resultRespDto.setResultMsg(BizDealError.CR_FAIL_UPDATE_REPAN_STATUS.getMsg());
			return resultRespDto;
		}
		//两个都打标成功,返回成功
		resultRespDto.setResult(TradeStatus.TRADE_STATU_SUCCESS.value());
		return resultRespDto;

	}
}