package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.CanStageEnum;
import com.sunyard.woopay.common.core.constant.enums.CreditBillStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.CreditRepayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.AccessRespDto;
import com.sunyard.woopay.credit.dto.resp.CustomerOrderRiskRespDto;
import com.sunyard.woopay.credit.dto.resp.RiskInterfaceRespDto;
import com.sunyard.woopay.credit.dto.resp.RiskSpendRespDto;
import com.sunyard.woopay.credit.entity.CrCustomerOperateLog;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.credit.service.CrCustomerOperateLogService;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.credit.service.CrUserCreditInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description:风控相关接口
 * @Auther: li.xiang
 * @create: 2021/11/26
 */
@Slf4j
@Service
public class RiskManager {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${risk.riskUrl}")
	private String riskurl;

	@Autowired
	private CrIouInfoService crIouInfoService;
	@Autowired
	private CrRepaymentPlanService crRepaymentPlanService;
	@Autowired
	private CrUserCreditInfoService crUserCreditInfoService;
	@Autowired
	private CrCustomerOperateLogService crCustomerOperateLogService;
	/**
	 * 风控支用总入口
	 * @param req
	 * @return
	 */
	public R<RiskSpendRespDto> riskSpend(RiskSpendReqDto req) {
		try {
			if(CanStageEnum.NO.getCode().equals(req.getCanStage())){
				R allRiskSpend = riskSpendByBizType(req,"00");
				if(allRiskSpend.isFail()){
					return R.failed(allRiskSpend.getMsg());
				}
				return R.ok();
			}
			R stageRiskSpend = riskSpendByBizType(req,"01");
			if(stageRiskSpend.isFail()){
				return R.failed(stageRiskSpend.getMsg());
			}
			return R.ok();
		}catch (Exception e) {
			log.error("调信贷支用服务失败！", e);
			return R.failed("调信贷支用服务失败！");
		}
	}

	/**
	 * 根据支付类型，调风控支用接口
	 * @param req
	 * @return
	 */
	public R riskSpendByBizType(RiskSpendReqDto req,String type){
		try {
			RiskInterfaceReqDto riskReqDto =riskInterfaceReqDto(req,type);
			if(null == riskReqDto){
				log.info("组装风控请求参数异常");
				return R.failed("组装风控请求参数异常");
			}
			CustOperateReqDto custOperateReqDto = new CustOperateReqDto();
			custOperateReqDto.setCustomerId(req.getCustomerId());
			custOperateReqDto.setOrderId(req.getOrderId());
			if("00".equals(type)){
				custOperateReqDto.setInvokeType(InvokeTypeEnum.FULL_PAYMENT.getCode());
			}else{
				custOperateReqDto.setInvokeType(InvokeTypeEnum.STAGE_PAYMENT.getCode());
			}
			riskReqDto.setCustOperateReqDto(custOperateReqDto);
			RiskInterfaceRespDto result = risk(riskReqDto);
			if(result == null || !result.getRecode().equals("00000000")){
				log.info("风控系统异常");
				return R.failed("风控系统异常，请联系客服处理");
			}
			AccessRespDto accessRespDto = ConvertUtils.convertData(result.getData(),AccessRespDto.class);
			if(!accessRespDto.getDecisionResult().equals("1")){//1 通过 2 拒绝 3 人工（暂不输出）
				log.info("风控拒绝！");
				return R.failed(accessRespDto.getRiskDecisionNote1());
			}
			return R.ok();
		} catch (Exception e) {
			log.error("调风控接口支用失败!", e);
			return R.failed("调风控接口支用失败");
		}
	}

	/**
	 * 根据支付类型组装风控支用接口请求参数
	 * @param req
	 * @param type
	 * @return
	 */
	public RiskInterfaceReqDto riskInterfaceReqDto(RiskSpendReqDto req,String type){
		RiskInterfaceReqDto riskInterfaceReqDto = new RiskInterfaceReqDto();
		if("00".equals(type)){ //全额 支用
			riskInterfaceReqDto.setProdCode("WoopayDisburse");
			riskInterfaceReqDto.setScene("2");
		}else if("01".equals(type)){ //分期主动 支用
			//默认无逾期
			String zrLoanOvd = "0";
			int nowClearOrdNum = 0;//当前清账订单数(所有订单完成笔数还是分期订单完成笔数)
			int nowLoanOrdNum = 0;//在途订单数
			int nowLgtOvdDay = 0;//在途最长逾期天数
			List<HistoryDataDto> list = new ArrayList<>();
			//根据客户号查询借据表
			QueryWrapper queryWrapper = new QueryWrapper();
//			queryWrapper.eq("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
			queryWrapper.eq("customer_id",req.getCustomerId());
//			queryWrapper.notIn("bill_status", CreditBillStatusEnum.REPAID.getCode(),CreditBillStatusEnum.REFUND_SUCCESS.getCode());
			List<CrIouInfo> iouList = crIouInfoService.list(queryWrapper);
			if(!iouList.isEmpty()) {
				for (CrIouInfo crIouInfo : iouList) {
					if(CreditBillStatusEnum.REPAID.getCode().equals(crIouInfo.getBillStatus()) ||
							CreditBillStatusEnum.REFUND_SUCCESS.getCode().equals(crIouInfo.getBillStatus())){
						nowClearOrdNum = nowClearOrdNum+1;
					}else{
						nowLoanOrdNum = nowLoanOrdNum+1;
					}
					if(crIouInfo.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyyMMdd")).equals(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")))){
						HistoryDataDto historyDataDto = new HistoryDataDto();
						historyDataDto.setHisLoanTime(crIouInfo.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd hh24:mm:ss")));
						historyDataDto.setHisLoanAmount(crIouInfo.getBorrowAmt().toString());
						historyDataDto.setHisLoanImei("");
						historyDataDto.setHisLoanIp("");
						list.add(historyDataDto);
					}
//					if (CreditRepayStatusEnum.OVERDUE.getCode().equals(crIouInfo.getBillStatus())) {
//						zrLoanOvd = "1";
//						//查询逾期还款计划
//					}
				}
				//根据用户号查询还款计划
				QueryWrapper repayWrapper = new QueryWrapper();
				repayWrapper.eq("customer_id",req.getCustomerId());
				repayWrapper.in("repay_status", CreditRepayStatusEnum.OVERDUE.getCode());
				List<CrRepaymentPlan> repayList = crRepaymentPlanService.list(repayWrapper);
				if(!repayList.isEmpty()){
					zrLoanOvd = "1";
					int lgtOveDay = 0;
					for (CrRepaymentPlan repaymentPlan : repayList) {
						lgtOveDay = repaymentPlan.getOverdueDay();
						if(lgtOveDay > nowLgtOvdDay){
							nowLgtOvdDay = lgtOveDay;
						}
					}
				}
			}
			CrUserCreditInfo userCreditInfo =crUserCreditInfoService.queryUserCrInfo("C",req.getCustomerId());
			if(null == userCreditInfo){
				return null;
			}
			riskInterfaceReqDto.setHistoryData(list);
			riskInterfaceReqDto.setProdCode("WoopayDisburse4Initiative");
			riskInterfaceReqDto.setScene("2");
			LoanDataDto loanDataDto = new LoanDataDto();
			if(null != userCreditInfo.getDefaultQuota()){
				loanDataDto.setCreditAmount(userCreditInfo.getDefaultQuota().toString());//授信金额
			}
			loanDataDto.setLoanAmount(req.getLoanAmount());//贷款金额
			if(null != userCreditInfo.getUsableQuota()){
				loanDataDto.setUsableAmount(userCreditInfo.getUsableQuota().toString());//可用金额
			}
			riskInterfaceReqDto.setLoanData(loanDataDto);
			StatDataDto statDataDto = new StatDataDto();
			statDataDto.setBizScenes(req.getBizScenes());//支付场景
			statDataDto.setNowClearOrdNum(String.valueOf(nowClearOrdNum));//清账订单数
			statDataDto.setNowLoanOrdNum(String.valueOf(nowLoanOrdNum));//在途订单数
			statDataDto.setNowLgtOvdDay(String.valueOf(nowLgtOvdDay));//在途最长逾期天数
			statDataDto.setZrLoanOvd(zrLoanOvd);//是否有贷款当前逾期0：否 1：是
			riskInterfaceReqDto.setStatData(statDataDto);
//			if("01".equals(type)){//分期主动 支用
//				riskInterfaceReqDto.setProdCode("WoopayDisburse4Initiative");
//				riskInterfaceReqDto.setScene("2");
//				LoanDataDto loanDataDto = new LoanDataDto();
//				loanDataDto.setCreditAmount(req.getDefaultQuota());//授信金额
//				loanDataDto.setLoanAmount(req.getLoanAmount());//贷款金额
//				riskInterfaceReqDto.setLoanData(loanDataDto);
//			}else{//分期被动 支用
//				riskInterfaceReqDto.setProdCode("WoopayDisburse4Passive");
//				riskInterfaceReqDto.setScene("2");
//				StatDataDto statDataDto = new StatDataDto();
//				statDataDto.setZrLoanOvd(zrLoanOvd);//是否有贷款当前逾期0：否 1：是
//			}
		}
		riskInterfaceReqDto.setRequestNo(sequence.nextNo());
		CommonDateDto commonDateDto = new CommonDateDto();
		commonDateDto.setCustomerName(req.getCustomerName());
		commonDateDto.setIdNo(req.getIdNo());
		commonDateDto.setIdType(req.getIdType());//身份证
		commonDateDto.setMobile(req.getPhoneNumber());
		riskInterfaceReqDto.setCommonData(commonDateDto);
		riskInterfaceReqDto.setAntifraudData(req.getOtherInfo());
		return riskInterfaceReqDto;
	}

	/**
	 * 风控
	 * @param riskReqDto
	 * @return
	 * @throws Exception
	 */
	public RiskInterfaceRespDto risk(RiskInterfaceReqDto riskReqDto) throws Exception {
		RiskInterfaceRespDto riskInterfaceRespDto = new RiskInterfaceRespDto();
		try{
			//记录操作流水日志
			CustOperateLogReqDto custOperateReqDto = new CustOperateLogReqDto();
			BeanUtils.copyProperties(riskReqDto.getCustOperateReqDto(),custOperateReqDto);
			custOperateReqDto.setInvokeStatus(InvokeTypeEnum.INVOKE_SUCC.getCode());
			JSONObject request = new JSONObject();
			//报文头
			request.put("globalSerialNo",sequence.nextNo());
			request.put("transTime",DateUtils.format(new Date(),"yyyy-MM-dd HH:mm:ss"));
			//报文体
			JSONObject data = new JSONObject();
			data.put("prodCode",riskReqDto.getProdCode());
			data.put("scene",riskReqDto.getScene());
			data.put("requestNo",riskReqDto.getRequestNo());
			data.put("channelNo",riskReqDto.getChannelNo());
			//通用数据
			if(null == riskReqDto.getCommonData()){
				return riskInterfaceRespDto;
			}
			JSONObject commonData = ( JSONObject )JSON.toJSON(riskReqDto.getCommonData());
			//贷款数据
			JSONObject loanData = ( JSONObject )JSON.toJSON(riskReqDto.getLoanData());
			//当日历史贷款数据
			List historyDataList = new ArrayList();
			List<HistoryDataDto> list = riskReqDto.getHistoryData();
			if(null!=list && list.size() > 0){
				for(int i=0; i<list.size(); i++){
					HistoryDataDto historyDataDto  = new HistoryDataDto();
					BeanUtils.copyProperties(list.get(i),historyDataDto);
					historyDataList.add(historyDataDto);
				}
			}
			JSONArray historyData = ( JSONArray ) JSON.toJSON(historyDataList);
			//反欺诈数据
			JSONObject antifraudData = null;
			String deviceInfo = riskReqDto.getAntifraudData();
			if(null != deviceInfo){
				AntifraudDataDto antifraudDataDto = JSONUtil.toBean(deviceInfo,AntifraudDataDto.class);
				antifraudData = ( JSONObject )JSON.toJSON(antifraudDataDto);
			}
			//统计数据
			JSONObject statData = ( JSONObject )JSON.toJSON(riskReqDto.getStatData());
			//准入数据
			JSONObject accessData = ( JSONObject )JSON.toJSON(riskReqDto.getAccessData());
			//配偶准入数据
			JSONObject spouseAccessData = ( JSONObject )JSON.toJSON(riskReqDto.getSpouseAccessData());
			//各产品私有数据
			JSONObject personalData = ( JSONObject )JSON.toJSON(riskReqDto.getPersonalData());

			data.put("commonData",commonData);
			data.put("loanData",loanData);
			data.put("historyData",historyData);
			data.put("antifraudData",antifraudData);
			data.put("statData",statData);
			data.put("accessData",accessData);
			data.put("spouseAccessData",spouseAccessData);
			data.put("personalData",personalData);

			request.put("data",data);

			log.info("调风控接口入参：{}",request);
			String respMsg = HttpTools.doPost(riskurl, request.toString());
			JSONObject respJson = JSON.parseObject((String) respMsg);
			log.info("调风控接口出参：{}",respJson);
			//返回参数
			riskInterfaceRespDto = respJson.toJavaObject(RiskInterfaceRespDto.class);

			log.info("返回参数{}"+riskInterfaceRespDto);
			if(riskInterfaceRespDto.getRecode().equals("00000000")){
				AccessRespDto accessRespDto = ConvertUtils.convertData(riskInterfaceRespDto.getData(),AccessRespDto.class);
				log.info("调风控接口授信出参：{}",accessRespDto);
				if(!accessRespDto.getDecisionResult().equals("1")) {//1 通过 2 拒绝 3 人工（暂不输出）
					custOperateReqDto.setRespCode(accessRespDto.getRiskDecisionNote3());
					custOperateReqDto.setRespMsg(accessRespDto.getRiskDecisionNote1());
				}
			}else{
				custOperateReqDto.setInvokeStatus(InvokeTypeEnum.INVOKE_FAILD.getCode());
				custOperateReqDto.setRespCode("CR_SYS_RISK_ERROR");
				custOperateReqDto.setRespMsg("风控系统异常");
			}
			custOperateReqDto.setInvokeDrctn(InvokeTypeEnum.PAY_TO_RISK.getCode());
			custOperateReqDto.setReqInfo(request.toString());
			custOperateReqDto.setRespInfo(String.valueOf(respJson));
			custOperate(custOperateReqDto);

			System.out.println("响应结果:" + respJson);
		}catch(Exception e){
			log.error("调风控接口，发送请求失败！！！", e);
		}
		return riskInterfaceRespDto;
	}

	/**
	 * 客户订单风控
	 * 1.查询授信信息表
	 * 2.调风控接口（待定）
	 * 3.返回结果
	 */
	public ResponseDto customerOrderRisk(CustomerOrderRiskReqDto req) {
		try{
			//todo 调风控接口
			return ResponseDto.successResp(new CustomerOrderRiskRespDto());
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 新增客户操作流水日志
	 */
	public R custOperate(CustOperateLogReqDto req) {
		try{
			log.info("新增客户操作流水日志入参{}"+req);
			req.validateParam();
			CrCustomerOperateLog customerOperateLog = new CrCustomerOperateLog();
			BeanUtils.copyProperties(req,customerOperateLog);
			customerOperateLog.setOperateId(sequence.nextNo());
			if(null != req.getHeadInfo()){
				customerOperateLog.setHeadInfo(JSONUtil.toJsonStr(req.getHeadInfo()));
			}
			if(null != req.getReqInfo()){
				customerOperateLog.setReqInfo(JSONUtil.toJsonStr(req.getReqInfo()));
			}
			if(null != req.getRespInfo()){
				customerOperateLog.setRespInfo(JSONUtil.toJsonStr(req.getRespInfo()));
			}
			crCustomerOperateLogService.save(customerOperateLog);
			return R.ok();
		}catch (Exception e){
			log.error("新增客户操作流水异常！！！", e);
			return R.failed("新增客户操作流水异常"+e.getMessage());
		}
	}

	/**
	 * 查询客户操作流水日志
	 */
	public R<List> custOperateSearch(CustOperateLogReqDto req) {
		try{
			log.info("查询客户操作流水日志入参{}"+req);
			req.validateParam();
			QueryWrapper<CrCustomerOperateLog> queryWrapper=new QueryWrapper<>();
			queryWrapper.eq(req.getCustomerId()!=null,"customer_id",req.getCustomerId())
					.eq(req.getInvokeType()!=null,"invoke_type",req.getInvokeType())
					.ge("DATE_FORMAT(created_time,'%Y%m%d')",LocalDateTime.now().minus(30, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			List<CrCustomerOperateLog> list=new ArrayList<>();
			list=crCustomerOperateLogService.list(queryWrapper);
			return R.ok(list);
		}catch (Exception e){
			log.error("查询客户操作流水日志操作异常！！！", e);
			return R.failed("查询客户操作流水日志操作异常"+e.getMessage());
		}
	}
}
