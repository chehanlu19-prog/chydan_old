package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.risk.dto.CommonDateDto;
import com.sunyard.woopay.common.risk.dto.req.RiskInterfaceReqDto;
import com.sunyard.woopay.common.risk.dto.resp.RiskInterfaceRespDto;
import com.sunyard.woopay.common.risk.service.RiskService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.AntifraudDataDto;
import com.sunyard.woopay.credit.dto.req.CustBorrowApplyReqDto;
import com.sunyard.woopay.credit.dto.req.OrderInfoDto;
import com.sunyard.woopay.credit.dto.req.RiskSpendReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.RiskSpendRespDto;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CrCustomerOperateLog;
import com.sunyard.woopay.data.entity.CrUserCreditInfo;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.service.core.dto.DevcInfo;
import com.sunyard.woopay.service.core.dto.RiskControlDto;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;
import com.sunyard.woopay.service.core.dto.req.*;
import com.sunyard.woopay.service.core.dto.resp.*;
import com.sunyard.woopay.service.core.manager.CustomerOperateManager;
import com.sunyard.woopay.service.core.manager.FunderManager;
import com.sunyard.woopay.service.core.sendFunder.dto.CustInComeRespDto;
import com.sunyard.woopay.service.core.sendFunder.dto.CustomerInCome;
import com.sunyard.woopay.service.core.service.CrCustomerOperateLogService;
import com.sunyard.woopay.service.core.service.CrUserCreditInfoService;
import com.sunyard.woopay.service.core.service.UserQuotaService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.ScenesInfoDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @description: 用户授信ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:33
 **/
@Slf4j
@Service
public class CoreUserQuotaServiceImpl implements UserQuotaService {

	@Resource
	private IntoFeign intoFeign;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;
	@Value("${riskPass.merchantId}")
	private String riskPassMchId;
	@Value("${riskPass.amount}")
	private String riskPassAmount;

    @Autowired
    private CoreCustomerInfMapper coreCustomerInfMapper;
	@Autowired
	private CrCustomerOperateLogService crCustomerOperateLogService;
	@Autowired
	private CrUserCreditInfoService crUserCreditInfoService;
	@Autowired
	private RiskService riskService;
	@Autowired
	private FunderManager funderManager;
	@Autowired
	private CustomerOperateManager customerOperateManager;

	@Resource
	private WoopayOrderFeign woopayOrderFeign;

	/**
	 * 用户授信入口（客户授信，单独授信，不做支用）
	 * @param apiReqDto
	 * @return
	 */
    @Override
    public ApiRespDto<UserQuotaResultDto> userApply(ApiReqDto<UserQuotaDto> apiReqDto) {
		log.info("用户授信 请求参数 {}", JSONObject.toJSONString(apiReqDto));
		//校验参数
		apiReqDto.validateParam();
		UserQuotaDto quotaDto = apiReqDto.getContent();
		DevcInfo devcInfo = quotaDto.getDevcInfo();
		if (devcInfo != null) {
			devcInfo.validateParam();
		}
		CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(quotaDto.getUserId());
		if (customerInf == null) {
			saveCustOperateLog(null,quotaDto,"00",BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg())));
		}
		//根据订单号查询订单信息
		PayOrderQueryInfoRespDto orderLogPay = new PayOrderQueryInfoRespDto();
		if(StringUtils.isNotEmpty(quotaDto.getOrderId())){
			PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(quotaDto.getOrderId());
			R r = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
			if(r.isFail()){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ORDER_NO_ERROR.getCode(),BizDealError.ORDER_NO_ERROR.getMsg())));
			}
			orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
		}
		//证件信息
		JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());
		if (idCardJson == null) {
			saveCustOperateLog(null,quotaDto,"00",BizDealError.CORE_IDINFO_NULL.getCode(),BizDealError.CORE_IDINFO_NULL.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_IDINFO_NULL.getCode(), BizDealError.CORE_IDINFO_NULL.getMsg())));
		}
		if ("01".equals(customerInf.getRealNameStatus())) {
			saveCustOperateLog(null,quotaDto,"00",BizDealError.CORE_IDINFO_CHECK_FAILD.getCode(),BizDealError.CORE_IDINFO_CHECK_FAILD.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_IDINFO_CHECK_FAILD.getCode(), BizDealError.CORE_IDINFO_CHECK_FAILD.getMsg())));
		}
		if ("01".equals(customerInf.getFaceRecognition())) {
			saveCustOperateLog(null,quotaDto,"00",BizDealError.CORE_FACE_CHECK_FAILD.getCode(),BizDealError.CORE_FACE_CHECK_FAILD.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_FACE_CHECK_FAILD.getCode(), BizDealError.CORE_FACE_CHECK_FAILD.getMsg())));
		}
		CustomerCreditQuotaReqDto reqDto = new CustomerCreditQuotaReqDto();
		reqDto.setCustomerId(quotaDto.getUserId());
		reqDto.setCustomerName(idCardJson.getString("name"));
		reqDto.setIdNo(idCardJson.getString("idNo"));
		reqDto.setPhoneNumber(customerInf.getPhoneNumber());
		reqDto.setMerchantId(quotaDto.getMerchantId());
		if(StringUtils.isNotEmpty(orderLogPay.getBizScenes())){
			reqDto.setPayScenes(orderLogPay.getBizScenes());//支付场景
		}
		log.info("客户额度授信 请求参数{}", JSONUtil.toJsonStr(reqDto));
		R result = customerCreditQuota(reqDto);
		log.info("客户额度授信 返回结果{}", JSONUtil.toJsonStr(result));
		if (result.isSuccess()) {
			UserQuotaResultDto quotaResult = new UserQuotaResultDto();
			String canStage = null;
			CustomerCreditQuotaRespDto customerCreditQuotaRespDto =
					ConvertUtils.convertData(result.getData(), CustomerCreditQuotaRespDto.class);
			quotaResult.setUsableQuota(customerCreditQuotaRespDto.getUsableQuota());
			quotaResult.setDefaultQuota(customerCreditQuotaRespDto.getDefaultQuota());
			canStage = customerCreditQuotaRespDto.getCanStage();
			String code = "";
			String msg = "";
			if(CanStageEnum.YES.getCode().equals(canStage)){
				code = BizDealError.CR_ACCESS_FAILD.getCode();
				msg = BizDealError.CR_ACCESS_FAILD.getMsg();
				quotaResult.setResult(BizDealError.CR_ACCESS_FAILD.getCode());
				quotaResult.setResultMsg(BizDealError.CR_ACCESS_FAILD.getMsg());
			}else if(CanStageEnum.NO.getCode().equals(canStage)){
				code = BizDealError.CR_SYS_RISK_ERROR.getCode();
				msg = BizDealError.CR_SYS_RISK_ERROR.getMsg();
				quotaResult.setResult(BizDealError.CR_SYS_RISK_ERROR.getCode());
				quotaResult.setResultMsg(BizDealError.CR_SYS_RISK_ERROR.getMsg());
			}else{
				code = "S";
				msg = "usable:"+quotaResult.getUsableQuota()+",default:"+quotaResult.getDefaultQuota();
				quotaResult.setResult("S");
			}
			saveCustOperateLog(null,quotaDto,"00",code,msg);
			return ApiRespDto.success(ResponseDto.successResp(quotaResult));
		}
		saveCustOperateLog(null,quotaDto,"00",BizDealError.CR_ACCESS_FAILD.getCode(), BizDealError.CR_ACCESS_FAILD.getMsg());
		return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_ACCESS_FAILD.getCode(), BizDealError.CR_ACCESS_FAILD.getMsg())));
    }

	/**
	 * 客户额度授信
	 * 1.查询授信信息表
	 * 2.新增授信信息表
	 * 3.调风控接口 准入
	 * 4.更新结果
	 * 5.调资金方客户授信接口
	 * 6.更新结果
	 * 7.返回结果
	 */
	public R customerCreditQuota(CustomerCreditQuotaReqDto req) {
		try{
			log.info("入参校验");
			req.validateParam();
			//返回参数
			CustomerCreditQuotaRespDto respDto = new CustomerCreditQuotaRespDto();
			//判断客户一段时间（30天）内的准入次数 排除系统异常情况
			QueryWrapper operate = new QueryWrapper();
			operate.eq("customer_id",req.getCustomerId());
			operate.eq("invoke_type",InvokeTypeEnum.ADMIN.getCode());
			operate.eq("invoke_drctn",InvokeTypeEnum.PAY_TO_RISK.getCode());
			operate.ne("resp_code","CR_SYS_RISK_ERROR");
			operate.ge("DATE_FORMAT(created_time,'%Y%m%d')",LocalDateTime.now().minus(30, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			List<CrCustomerOperateLog> customerOperateLogs = crCustomerOperateLogService.list(operate);
			if(!customerOperateLogs.isEmpty() && customerOperateLogs.size()>=3){
				log.info("该客户30天内准入次数已达到三次，不可再做准入");
				return R.failed("该客户30天内准入次数已达到三次，不可再做准入！");
			}
			log.info("根据客户号查询授信信息表");
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo(UserTypeEnum.CUST_TYPE.getCode(),req.getCustomerId());
			if(creditInfo==null){
				log.info("客户授信信息不存在则新增一条记录!");
				creditInfo =crUserInfoDto(req,sequence.nextNo(),UserTypeEnum.CUST_TYPE.getCode());
				if(!crUserCreditInfoService.saveInfo(creditInfo)){
					return R.failed("登记授信信息表失败！");
				}
			}else{
				log.info("客户授信信息已存在!");
				if(CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode().equals(creditInfo.getCreditStatus())){
					log.info("该客户已授信!");
					respDto.setDefaultQuota(creditInfo.getDefaultQuota().toString());
					respDto.setUsableQuota(creditInfo.getUsableQuota().toString());
					return R.ok(respDto);
				}
			}
			log.info("更新授信状态为授信中");
			updateCrUserInfo(creditInfo, CreditStatusEnum.CREDITING.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
			//调风控接口授信
			RiskInterfaceReqDto riskInterfaceReqDto =riskInterfaceReqDto(req,"0");
			log.info("调风控接口授信入参：{}",riskInterfaceReqDto);
			CustOperateReqDto custOperateReqDto = new CustOperateReqDto();
			custOperateReqDto.setCustomerId(req.getCustomerId());
			custOperateReqDto.setInvokeType(InvokeTypeEnum.ADMIN.getCode());
			RiskInterfaceRespDto result = riskService.risk(riskInterfaceReqDto);
			//TODO 更新用户操作记录
			CustOperateLogReqDto custOperateLogReqDto = new CustOperateLogReqDto();
			custOperateLogReqDto.setCustomerId(req.getCustomerId());
			custOperateLogReqDto.setOrderId(req.getOrderId());
			custOperateLogReqDto.setInvokeDrctn("01");
			custOperateLogReqDto.setInvokeType(InvokeTypeEnum.ADMIN.getCode());
			custOperateLogReqDto.setReqInfo(JSONObject.toJSONString(riskInterfaceReqDto));
			custOperateLogReqDto.setRespInfo(JSONObject.toJSONString(result));
			if(!result.getRecode().equals("00000000")){
				updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
				respDto.setCanStage("N");
				custOperateLogReqDto.setInvokeStatus("01");
				custOperateLogReqDto.setRespCode("F");
				customerOperateManager.custOperate(custOperateLogReqDto);
				return R.ok(respDto);
			}
			AccessRespDto accessRespDto = ConvertUtils.convertData(result.getData(), AccessRespDto.class);
			log.info("调风控接口授信出参：{}",accessRespDto);
			custOperateLogReqDto.setRespCode("S");
			custOperateLogReqDto.setInvokeStatus("01");
			customerOperateManager.custOperate(custOperateLogReqDto);

			BigDecimal creditAmt = BigDecimal.ZERO;
			if(!accessRespDto.getDecisionResult().equals("1")){//1 通过 2 拒绝 3 人工（暂不输出）
				//判断是否为特定商户，如果为特定商户 为准入成功
				if(!riskPassMchId.equals(req.getMerchantId())){
					updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
					respDto.setCanStage("Y");
					return R.ok(respDto);
				}else{
					creditAmt = new BigDecimal(riskPassAmount);
				}
			}else{
				creditAmt = new BigDecimal(accessRespDto.getAdviseAmount());//授信额度
			}
			log.info("更新授信结果及授信金额");
			updateCrUserInfo(creditInfo,CreditStatusEnum.CREDITED.getCode(),creditAmt,creditAmt);

			//客户进件（资方）
			CustomerInCome customerInCome = new CustomerInCome();
			BeanUtils.copyProperties(req,customerInCome);
			customerInCome.setName(req.getCustomerName());
			customerInCome.setApplyQuota(String.valueOf(creditAmt));
			if(StringUtils.isEmpty(req.getCurrency())){
				customerInCome.setCurrency("CNY");
			}
			customerInCome.setIdType("0");
			log.info("调资方客户进件入参：{}",customerInCome);
			CustInComeRespDto custInComeRespDto = funderManager.customerIncome(customerInCome);
			log.info("调资方客户进件出参：{}",custInComeRespDto);
			if("A".equals(custInComeRespDto.getResult())){
				//todo 资方重复进件是否基于上次进件成功
				respDto.setDefaultQuota(String.valueOf(creditAmt));
				respDto.setUsableQuota(String.valueOf(creditAmt));
				updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
				return R.ok(respDto);
			}
			if(null == custInComeRespDto || "F".equals(custInComeRespDto.getResult()) ){
				updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FUNDER_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
//				return R.failed("风控准入成功，通知资金方失败");
				respDto.setCanStage("Y");
				return R.ok(respDto);
			}
			log.info("更新状态为通知资金方成功");
			if(StringUtils.isNotEmpty(custInComeRespDto.getDefaultQuota())){
				creditAmt = new BigDecimal(custInComeRespDto.getDefaultQuota());
			}
			updateCrUserInfo(creditInfo,CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode(),creditAmt,creditAmt);
			respDto.setDefaultQuota(String.valueOf(creditAmt));
			respDto.setUsableQuota(String.valueOf(creditAmt));
			return R.ok(respDto);
		}catch (Exception e){
			log.error("客户授信额度，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	public RiskInterfaceReqDto riskInterfaceReqDto(CustomerCreditQuotaReqDto req,String type){
		RiskInterfaceReqDto riskInterfaceReqDto = new RiskInterfaceReqDto();
		if("0".equals(type)){//准入
			riskInterfaceReqDto.setProdCode("WoopayAdmit");
			riskInterfaceReqDto.setScene("0");
		}else{//支用
			riskInterfaceReqDto.setProdCode("WoopayDisburse");
			riskInterfaceReqDto.setScene("2");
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
	 * 新增授信信息
	 */
	public CrUserCreditInfo crUserInfoDto(CustomerCreditQuotaReqDto req,String id,String type) {
		CrUserCreditInfo crUserInfo = new CrUserCreditInfo();
		BeanUtils.copyProperties(req,crUserInfo);
		crUserInfo.setUserCreditId(id);
		crUserInfo.setType(type);
		crUserInfo.setCreditStatus(CreditStatusEnum.WAIT_CREDIT.getCode());//待授信
		crUserInfo.setUsableQuota(new BigDecimal(0.00));
		crUserInfo.setDefaultQuota(new BigDecimal(0.00));
		crUserInfo.setSpecifyQuota(new BigDecimal(0.00));
		crUserInfo.setFreezeQuota(new BigDecimal(0.00));
		crUserInfo.setOverQuota(new BigDecimal(0.00));
		return crUserInfo;
	}

	/**
	 * 更新授信信息
	 */
	public boolean updateCrUserInfo(CrUserCreditInfo updateCreditInfo,String status,BigDecimal defaultAmt,BigDecimal usableAmt) {
		//更新授信结果
		CrUserCreditInfo crUserInfo = new CrUserCreditInfo();
		crUserInfo.setUserCreditId(updateCreditInfo.getUserCreditId());
		crUserInfo.setUpdatedTime(LocalDateTime.now());
		crUserInfo.setCreditStatus(status);//已授信
		if(defaultAmt.compareTo(BigDecimal.ZERO)>0){
			crUserInfo.setDefaultQuota(defaultAmt);//由风控或资方给出
		}
		if(usableAmt.compareTo(BigDecimal.ZERO)>0){
			crUserInfo.setUsableQuota(usableAmt);;//由风控或资方给出
		}
		crUserCreditInfoService.updateById(crUserInfo);
		return true;
	}

	/**
	 * 用户授信信息查询
	 * @return
	 */
	public ResponseDto<UserQuotaResultDto> userCreditQuotaQuery(CoreCreditQuotaQueryReqDto quotaDto) {
		//校验参数
		quotaDto.validateParam();
		//UserQuotaResultDto userQuotaResultDto = new UserQuotaResultDto();
		//调信贷用户授信信息查询
		if ("C".equals(quotaDto.getQueryType())) {
			return customerCreditQuota(quotaDto);
		}else if ("M".equals(quotaDto.getQueryType())) {
			return merchantCreditQuota(quotaDto);
		}else{
			return ResponseDto.successResp(new ApiRespContentDto("F", "错误的查询类型！"));
		}

	}

	/**
	 * 用户授信信息查询
	 * 1.查询授信信息表
	 * 3.返回结果
	 */
	public ResponseDto userCreditQuotaQuery(CreditQuotaQueryReqDto req) {
		try{
			DevcInfo devcInfo = req.getDevcInfo();
			if (devcInfo != null) {
				devcInfo.validateParam();
			}
			//根据客户号或者商户号查询授信信息表
			CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(req.getQueryType(),req.getUserId());
			com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto respDto = new com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto();
			if(crUserCreditInfo==null){
				return ResponseDto.successResp(new ApiRespContentDto("NO","未查询到该用户的授信记录"));
			}
			if(!CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode().equals(crUserCreditInfo.getCreditStatus())){
				return ResponseDto.successResp(new ApiRespContentDto("NO","授信状态非最终状态"));
			}
			respDto.setDefaultQuota(String.valueOf(crUserCreditInfo.getDefaultQuota()));
			respDto.setUsableQuota(String.valueOf(crUserCreditInfo.getUsableQuota()));
			respDto.setResult("S");
			respDto.setResultMsg("查询成功");
			return ResponseDto.successResp(respDto);
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 用户授信
	 * @param quotaDto
	 * @return
	 */
	public ResponseDto customerCreditQuota(CoreCreditQuotaQueryReqDto quotaDto){
		UserQuotaResultDto userQuotaResultDto = new UserQuotaResultDto();
		//根据用户号查询客户信息
		CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(quotaDto.getUserId());
		if (customerInf == null) {
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg()));
		}
		//证件信息
		JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());
		if (idCardJson == null) {
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_IDINFO_NULL.getCode(), BizDealError.CORE_IDINFO_NULL.getMsg()));
		}
		if ("01".equals(customerInf.getRealNameStatus())) {
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_IDINFO_CHECK_FAILD.getCode(), BizDealError.CORE_IDINFO_CHECK_FAILD.getMsg()));
		}
		if ("01".equals(customerInf.getFaceRecognition())) {
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_FACE_CHECK_FAILD.getCode(), BizDealError.CORE_FACE_CHECK_FAILD.getMsg()));
		}

		ResponseDto<CreditQuotaQueryRespDto> responseDto = userCreditQuotaQuery(CreditQuotaQueryReqDto.build(quotaDto.getQueryType(), quotaDto.getUserId(), null,null));
		log.info("调信贷中心查询用户授信结果：{}", responseDto);
		// 查询授信失败
		if (responseDto.isFail()) {
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_USER_CREDIT_QUERY_FAILD.getCode(), BizDealError.CR_USER_CREDIT_QUERY_FAILD.getMsg() +responseDto.getMsg()));
		}
		CreditQuotaQueryRespDto creditQuotaQueryRespDto = responseDto.getBizContent();
	/*	// 判断授信状态
		if (StringUtils.equals(creditQuotaQueryRespDto.isResult(), "F")) {
			return ResponseDto.successResp(new ApiRespContentDto("F", responseDto.getMsg()));

		}*/
	/*	if (StringUtils.equals(creditQuotaQueryRespDto.isResult(), "S")) {
			BeanUtils.copyProperties(creditQuotaQueryRespDto,userQuotaResultDto);
			//userQuotaResultDto.setAllowPay("Y");
		}*/
		if (StringUtils.equals(creditQuotaQueryRespDto.isResult(), "S")) {
			BeanUtils.copyProperties(creditQuotaQueryRespDto,userQuotaResultDto);
		}else if(StringUtils.equals(creditQuotaQueryRespDto.isResult(), "NO")) {
			//未授信成功，重新调授信接口进行授信
			CustomerCreditQuotaReqDto reqDto = new CustomerCreditQuotaReqDto();
			reqDto.setCustomerId(quotaDto.getUserId());
			reqDto.setCustomerName(idCardJson.getString("name"));
			reqDto.setIdNo(idCardJson.getString("idNo"));
			reqDto.setPhoneNumber(customerInf.getPhoneNumber());
			log.info("客户额度授信 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
			R result = customerCreditQuota(reqDto);
			log.info("客户额度授信 信贷中心返回结果{}", JSONUtil.toJsonStr(result));
			if (result.isFail()) {
				//return ResponseDto.successResp(new ApiRespContentDto("F", result.getMsg()));
				return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_RISK_ACCESS_FAILD.getCode(), BizDealError.CR_RISK_ACCESS_FAILD.getMsg() +result.getMsg()));

			}
			CustomerCreditQuotaRespDto customerCreditQuotaRespDto =
					ConvertUtils.convertData(result.getData(), CustomerCreditQuotaRespDto.class);
			BeanUtils.copyProperties(customerCreditQuotaRespDto,userQuotaResultDto);
			//userQuotaResultDto.setAllowPay("Y");
		}else{
			return ResponseDto.successResp(new ApiRespContentDto(creditQuotaQueryRespDto.getResult(), creditQuotaQueryRespDto.getResultMsg()));
		}

		userQuotaResultDto.setResult("S");
		userQuotaResultDto.setResultMsg("授信查询成功");
		if (StringUtils.isEmpty(quotaDto.getOrderId())){
			return ResponseDto.successResp(userQuotaResultDto);
		}
		//查询订单信息
		/*R r = woopayOrderFeign.payOrderQuery(PayOrderQueryReqDto.build(quotaDto.getOrderId(),null));
		if(!r.isSuccess()){
			return ResponseDto.successResp(new ApiRespContentDto("F", r.getMsg()));
		}
		PayOrderQueryRespDto payOrderQueryRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryRespDto.class);
		//若订单已为分期支付，则直接返回授信结果
		if(BizTypeEnum.STAGE.getCode().equals(payOrderQueryRespDto.getBizType())){
			return ResponseDto.successResp(userQuotaResultDto);
		}*/
		//更新订单信息
		PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
		payOrderUpdateReqDto.setOrderId(quotaDto.getOrderId());
		payOrderUpdateReqDto.setCustomerId(quotaDto.getUserId());
		payOrderUpdateReqDto.setCustomerName(customerInf.getCustomerName());
		payOrderUpdateReqDto.setDevcInfo(JSONUtil.toJsonStr(quotaDto.getDevcInfo()));
		woopayOrderFeign.updateById(payOrderUpdateReqDto);

		//若订单已为全额支付，则走订单风险控制，判断是否可分期，是否可支付
		RiskControlDto userQuotaDto = new RiskControlDto();
		BeanUtils.copyProperties(quotaDto,userQuotaDto);
//		userQuotaDto.setApplyType(quotaDto.getQueryType());
		userQuotaResultDto.setResult("S");
		userQuotaResultDto.setResultMsg("授信查询成功");
//		return orderRiskControl(userQuotaDto,userQuotaResultDto);
		return ResponseDto.successResp(userQuotaResultDto);
	}

	/**
	 * 客户授信查询--提供给客户信息查询接口
	 * @param req
	 * @return
	 */
	public ResponseDto customerCreditQuery(CreditQuotaQueryReqDto req) {
		try{
			DevcInfo devcInfo = req.getDevcInfo();
			if (devcInfo != null) {
				devcInfo.validateParam();
			}
			//根据客户号或者商户号查询授信信息表
			CrUserCreditInfo crUserCreditInfo =crUserCreditInfoService.queryUserCrInfo(req.getQueryType(),req.getUserId());
			CreditQuotaQueryRespDto respDto = new CreditQuotaQueryRespDto();
			if(crUserCreditInfo==null){
				return ResponseDto.successResp(new ApiRespContentDto("NO","未查询到该用户的授信记录"));
			}
			if(!CreditStatusEnum.CREDIT_FUNDER_SUCC.getCode().equals(crUserCreditInfo.getCreditStatus())){
				return ResponseDto.successResp(new ApiRespContentDto(crUserCreditInfo.getCreditStatus(),"授信状态非最终状态"));
			}
			respDto.setDefaultQuota(String.valueOf(crUserCreditInfo.getDefaultQuota()));
			respDto.setUsableQuota(String.valueOf(crUserCreditInfo.getUsableQuota()));
			respDto.setResult("S");
			respDto.setResultMsg("查询成功");
			return ResponseDto.successResp(respDto);
		}catch (Exception e){
			log.error("用户授信信息查询，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}


	/**
	 * 商户授信
	 * @param quotaDto
	 * @return
	 */
	public ResponseDto merchantCreditQuota(CoreCreditQuotaQueryReqDto quotaDto){
		UserQuotaResultDto userQuotaResultDto = new UserQuotaResultDto();
		ResponseDto<CreditQuotaQueryRespDto> responseDto = userCreditQuotaQuery(CreditQuotaQueryReqDto.build(quotaDto.getQueryType(), quotaDto.getUserId(), null,null));
		log.info("调信贷中心查询用户授信结果：{}", responseDto);
		// 查询授信失败
		if (responseDto.isFail()) {
			return ResponseDto.successResp(new ApiRespContentDto("F", "用户授信查询失败：" + responseDto.getMsg()));
		}
		CreditQuotaQueryRespDto creditQuotaQueryRespDto = responseDto.getBizContent();
		// 判断授信状态
		if (StringUtils.equals(creditQuotaQueryRespDto.isResult(), "F")) {
			return ResponseDto.successResp(new ApiRespContentDto("F", "用户授信查询失败：" + responseDto.getMsg()));
		}
		BeanUtils.copyProperties(creditQuotaQueryRespDto,userQuotaResultDto);
		return  ResponseDto.successResp(userQuotaResultDto);
	}

	/**
	 * 商户额度授信
	 * 1.查询授信信息表
	 * 2.返回结果
	 */
	public R merchantCreditQuota(MerchantCreditQuotaReqDto req) {
		try{
			req.validateParam();
			String MCH_TYPE = UserTypeEnum.MCH_TYPE.getCode();
			MerchantCreditQuotaRespDto respDto = new MerchantCreditQuotaRespDto();
			//根据商户号查询授信信息表
			CrUserCreditInfo creditInfo =crUserCreditInfoService.queryUserCrInfo(MCH_TYPE,req.getMerchantId());
			if(creditInfo==null){
				return R.failed("未查询到商户授信信息！");
			}
			if(creditInfo.getDefaultQuota()==null){
				return R.failed("该商户无授信额度！");
			}
			respDto.setDefaultQuota(creditInfo.getDefaultQuota().toString());
			respDto.setUsableQuota(creditInfo.getUsableQuota().toString());
			if(null != creditInfo.getInvalidTime()){
				respDto.setInvalidTime(creditInfo.getInvalidTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
			}
			respDto.setCanStage("Y");
			return R.ok(respDto);
		}catch (Exception e){
			log.error("商户额度授信，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 支用检查
	 * @param apiReqDto
	 * @return
	 */
	@Override
	public ResponseDto<UserQuotaResultDto> orderRiskControl(ApiReqDto<RiskControlDto> apiReqDto){
		RiskControlDto riskControlDto = apiReqDto.getContent();
		riskControlDto.validateParam();

		//1.根据订单号查询订单信息
		R r = woopayOrderFeign.payOrderQueryInfo(PayOrderQueryReqDto.build(riskControlDto.getOrderId(),null));
		if(!r.isSuccess()){
			saveCustOperateLog(riskControlDto,null,"00",BizDealError.CR_REFUSE_ORDER_QUERY_ERROR.getCode(),BizDealError.CR_REFUSE_ORDER_QUERY_ERROR.getMsg());
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_REFUSE_ORDER_QUERY_ERROR.getCode(),BizDealError.CR_REFUSE_ORDER_QUERY_ERROR.getMsg()));
		}
		PayOrderQueryInfoRespDto orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
//		if(!riskControlDto.getUserId().equals(orderLogPay.getCustomerId())){
//			saveCustOperateLog(riskControlDto,null,"00",BizDealError.CORE_USER_CHECK_FAILD.getCode(),BizDealError.CORE_USER_CHECK_FAILD.getMsg());
//			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_USER_CHECK_FAILD.getCode(), BizDealError.CORE_USER_CHECK_FAILD.getMsg()));
//		}

		//2.根据用户号查询客户信息
		CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(riskControlDto.getUserId());
		if (customerInf == null) {
			saveCustOperateLog(riskControlDto,null,"00",BizDealError.CR_REFUSE_CUST_INFO_NOT_FUNDER.getCode(),BizDealError.CR_REFUSE_CUST_INFO_NOT_FUNDER.getMsg());
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_REFUSE_CUST_INFO_NOT_FUNDER.getCode(), BizDealError.CR_REFUSE_CUST_INFO_NOT_FUNDER.getMsg()));
		}
		//证件信息
		JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());
		if (idCardJson == null) {
			saveCustOperateLog(riskControlDto,null,"00",BizDealError.CR_REFUSE_CORE_IDINFO_NULL.getCode(),BizDealError.CR_REFUSE_CORE_IDINFO_NULL.getMsg());
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_REFUSE_CORE_IDINFO_NULL.getCode(), BizDealError.CR_REFUSE_CORE_IDINFO_NULL.getMsg()));
		}

		//更新订单信息
		PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
		payOrderUpdateReqDto.setOrderId(riskControlDto.getOrderId());
		payOrderUpdateReqDto.setCustomerId(riskControlDto.getUserId());
		payOrderUpdateReqDto.setCustomerName(customerInf.getCustomerName());
		payOrderUpdateReqDto.setDevcInfo(JSONUtil.toJsonStr(riskControlDto.getDevcInfo()));
		payOrderUpdateReqDto.setRiskSpendStatus("01");
		woopayOrderFeign.updateById(payOrderUpdateReqDto);

		//查询商户额度有效期
		MerchantCreditQuotaReqDto reqDto = new MerchantCreditQuotaReqDto();
		reqDto.setMerchantId(orderLogPay.getMerchantId());
		reqDto.setMerchantName(orderLogPay.getMerchantName());
		reqDto.setFunderId(orderLogPay.getFunderId());
		log.info("商户额度授信 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
		R result = merchantCreditQuota(reqDto);
		log.info("商户额度授信 信贷中心返回结果{}", JSONUtil.toJsonStr(result));
		MerchantCreditQuotaRespDto merchantCreditQuotaRespDto =
				ConvertUtils.convertData(result.getData(), MerchantCreditQuotaRespDto.class);
		if(null == merchantCreditQuotaRespDto || StringUtils.isEmpty(merchantCreditQuotaRespDto.getInvalidTime())){
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_REFUSE_MCH_INVALIDTIME_FAILD.getCode(), BizDealError.CR_REFUSE_MCH_INVALIDTIME_FAILD.getMsg()));
		}
		Date invalidTime = DateUtils.toDate(merchantCreditQuotaRespDto.getInvalidTime(),DateUtils.STYLE_YYYYMMDDHHMMSS_24);
		Date nowTime  = DateUtils.toDate(DateUtils.getDateTime(), DateUtils.STYLE_YYYYMMDDHHMMSS_24);
		if(nowTime.after(invalidTime)){
			//当前时间在有效期之后，过期
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_ALL_OVERDUE_PAYMENT.getCode(), BizDealError.CR_ALL_OVERDUE_PAYMENT.getMsg()));
		}

		//调风控全额付
		R<RiskSpendRespDto> allRiskSpend = riskSpendReqDto(CanStageEnum.NO.getCode(),riskControlDto,idCardJson,customerInf,null,orderLogPay.getBizScenes());
		if(allRiskSpend.isFail()){
			saveCustOperateLog(riskControlDto,null,"00",BizDealError.CR_REFUSE_PAYMENT.getCode(),allRiskSpend.getMsg());
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_REFUSE_PAYMENT.getCode(), allRiskSpend.getMsg()));
		}
		if(riskControlDto.getOrderType().equals("00")){
			saveCustOperateLog(riskControlDto,null,"01","S",null);
			return ResponseDto.successResp(new ApiRespContentDto("S","支用成功"));
		}
//		//2.授信成功，且可分期时，调信贷接口，判断额度是否足够
//		//调信贷判断额度是否足够
//		QuatoIsEnoughReqDto reqDto = new QuatoIsEnoughReqDto();
//		reqDto.setOrderId(riskControlDto.getOrderId());
//		log.info("额度是否足够 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
//		ResponseDto resultByEnough = intoFeign.quatoIsEnough(reqDto);
//		log.info("额度是否足够 信贷中心返回结果{}", JSONUtil.toJsonStr(resultByEnough));
//		if(!resultByEnough.isSuccess()){
//			resultDto.setResult(resultByEnough.getSubCode());
//			resultDto.setResultMsg(resultByEnough.getSubMsg());
//			return ResponseDto.successResp(resultDto);
//		}
		//获取订单分期信息，订单实付金额 贷款金额 订单应付金额
		List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = new ArrayList<>();
		if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())) {
			stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
			if (stageInfoDtos.size() <= 0) {
				saveCustOperateLog(riskControlDto,null,"00",BizDealError.CR_ALL_STAGE_IS_NULL.getCode(),BizDealError.CR_ALL_STAGE_IS_NULL.getMsg());
				return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_ALL_STAGE_IS_NULL.getCode(), BizDealError.CR_ALL_STAGE_IS_NULL.getMsg()));
			}
		}
		BigDecimal loanAmount = BigDecimal.ZERO;
		BigDecimal onePayAmount = BigDecimal.ZERO;
		BigDecimal oneOrderPayAmount = BigDecimal.ZERO;
		for(CaclStageRuleRespDto.RepayListDto repayListDto : stageInfoDtos ){
			if("0".equals(repayListDto.getStagePhase())){
				onePayAmount = new BigDecimal(repayListDto.getPlanRepayAmt());
				oneOrderPayAmount = new BigDecimal(repayListDto.getPlanRepayAmt());
			}else{
				loanAmount = loanAmount.add(new BigDecimal(repayListDto.getPlanRepayAmt()));
			}
		}

		//分期付，调分控支用接口
		R<RiskSpendRespDto> stageRiskSpend = riskSpendReqDto(CanStageEnum.YES.getCode(),riskControlDto,idCardJson,customerInf,loanAmount,orderLogPay.getBizScenes());
		if(stageRiskSpend.isFail()){
			saveCustOperateLog(riskControlDto,null,"00",BizDealError.CR_ALL_PAYMENT.getCode(),stageRiskSpend.getMsg());
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_ALL_PAYMENT.getCode(), stageRiskSpend.getMsg()));
		}
		//可分期，调借款申请
		R borrowApplyResult = borrowApply(riskControlDto,orderLogPay,loanAmount);
		if(!borrowApplyResult.isSuccess()){
			saveCustOperateLog(riskControlDto,null,"00",BizDealError.CR_ALL_FUNDER_BORROW_AMT.getCode(),BizDealError.CR_ALL_FUNDER_BORROW_AMT.getMsg());
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_ALL_FUNDER_BORROW_AMT.getCode(), BizDealError.CR_ALL_FUNDER_BORROW_AMT.getMsg() + borrowApplyResult.getMsg()));
		}
		//借款申请成功后，更新订单中心分期信息
		R upResult = woopayOrderFeign.updateById(payOrderUpdateReqDto(orderLogPay,onePayAmount,loanAmount,oneOrderPayAmount));
		if(!upResult.isSuccess()){
			saveCustOperateLog(riskControlDto,null,"00",BizDealError.CR_ALL_UPDATE_ORDER_FAILD.getCode(),BizDealError.CR_ALL_UPDATE_ORDER_FAILD.getMsg());
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_ALL_UPDATE_ORDER_FAILD.getCode(), "更新订单信息失败：" + upResult.getMsg()));
		}
		saveCustOperateLog(riskControlDto,null,"01","S",null);
		return ResponseDto.successResp(new ApiRespContentDto("S","支用成功"));
	}

	/**
	 * 支用记录客户操作日志
	 * @return
	 */
	public R saveCustOperateLog(RiskControlDto riskControlDto,UserQuotaDto quotaDto,String type,String respCode,String respMsg){
		CustOperateLogReqDto custOperateLogReqDto = new CustOperateLogReqDto();
		if(null != riskControlDto){
			custOperateLogReqDto.setOrderId(riskControlDto.getOrderId());
			custOperateLogReqDto.setCustomerId(riskControlDto.getUserId());
			if("00".equals(riskControlDto.getOrderType())){
				custOperateLogReqDto.setInvokeType(InvokeTypeEnum.FULL_PAYMENT.getCode());
			}else{
				custOperateLogReqDto.setInvokeType(InvokeTypeEnum.STAGE_PAYMENT.getCode());
			}
			JSONObject riskControl = (JSONObject) JSONObject.toJSON(riskControlDto);
			custOperateLogReqDto.setReqInfo(String.valueOf(riskControl));
		}
		if(null != quotaDto){
			custOperateLogReqDto.setCustomerId(quotaDto.getUserId());
			custOperateLogReqDto.setInvokeType(InvokeTypeEnum.ADMIN.getCode());
			JSONObject quota = (JSONObject) JSONObject.toJSON(quotaDto);
			custOperateLogReqDto.setReqInfo(String.valueOf(quota));
		}
		custOperateLogReqDto.setInvokeStatus(type);
		custOperateLogReqDto.setRespCode(respCode);
		custOperateLogReqDto.setRespMsg(respMsg);
		log.info("记录客户操作日志入参：{}",custOperateLogReqDto);
		R custOperate = customerOperateManager.custOperate(custOperateLogReqDto);
		log.info("记录客户操作日志出参：{}",custOperate);
		return R.ok();
	}

	/**
	 * 信贷--客户借款申请
	 * @param riskControlDto
	 * @param orderLogPay
	 * @param loanAmount
	 * @return
	 */
	public R borrowApply(RiskControlDto riskControlDto,PayOrderQueryInfoRespDto orderLogPay,BigDecimal loanAmount){
		//可分期，则调信贷客户借款申请
		CustBorrowApplyReqDto custBorrowApplyReqDto = new CustBorrowApplyReqDto();
		BeanUtils.copyProperties(orderLogPay,custBorrowApplyReqDto);
		AntifraudDataDto antifraudDataDto = new AntifraudDataDto();
		BeanUtils.copyProperties(riskControlDto.getDevcInfo(),antifraudDataDto);
		custBorrowApplyReqDto.setCustomerId(riskControlDto.getUserId());
		custBorrowApplyReqDto.setDevcInfo(antifraudDataDto);
		custBorrowApplyReqDto.setBorrowAmt(loanAmount.toString());
		//场景信息
		custBorrowApplyReqDto.setScenesInfo(JSONUtil.toJsonStr(ScenesInfoDto.build(orderLogPay.getStoreId(),orderLogPay.getStoreName())));
		//订单信息
		OrderInfoDto orderInfoDto = new OrderInfoDto();
		BeanUtils.copyProperties(orderLogPay,orderInfoDto);
		orderInfoDto.setSumAmt(orderLogPay.getOrderSumAmt().toString());
		orderInfoDto.setCreatedTime(orderLogPay.getCreatedTime());
		custBorrowApplyReqDto.setOrderInfo(orderInfoDto);
		log.info("客户借款申请入参：{}",custBorrowApplyReqDto);
		R borrowApplyResult = intoFeign.borrowApply(custBorrowApplyReqDto);
		log.info("客户借款申请出参：{}",borrowApplyResult);
		return borrowApplyResult;
	}

	/**
	 * 风控支用接口入参
	 * @param canStage
	 * @param riskControlDto
	 * @param idCardJson
	 * @param customerInf
	 * @param loanAmount
	 * @return
	 */
	public R<RiskSpendRespDto> riskSpendReqDto(String canStage,RiskControlDto riskControlDto,JSONObject idCardJson, CoreCustomerInf customerInf ,BigDecimal loanAmount ,String bizScenes){
		RiskSpendReqDto riskSpendReqDto = new RiskSpendReqDto();
		riskSpendReqDto.setCanStage(canStage);
		riskSpendReqDto.setCustomerId(riskControlDto.getUserId());
		riskSpendReqDto.setCustomerName(idCardJson.getString("name"));
		riskSpendReqDto.setIdNo(idCardJson.getString("idNo"));
		riskSpendReqDto.setOrderId(riskControlDto.getOrderId());
		riskSpendReqDto.setOtherInfo(JSONUtil.toJsonStr(riskControlDto.getDevcInfo()));
		riskSpendReqDto.setPhoneNumber(customerInf.getPhoneNumber());
		if(CanStageEnum.YES.getCode().equals(canStage)){
			riskSpendReqDto.setLoanAmount(loanAmount.toString());
			riskSpendReqDto.setBizScenes(bizScenes);
		}
		log.info("风控支用 请求信贷中心参数{}", JSONUtil.toJsonStr(riskSpendReqDto));
		R<RiskSpendRespDto> resultBySpend = intoFeign.riskSpend(riskSpendReqDto);
		log.info("风控支用 信贷中心返回结果{}", JSONUtil.toJsonStr(resultBySpend));
		return resultBySpend;
	}
	/**
	 * 更新订单信息入参
	 * @param orderLogPay
	 * @param onePayAmount
	 * @return
	 */
	public PayOrderUpdateReqDto payOrderUpdateReqDto(PayOrderQueryInfoRespDto orderLogPay,BigDecimal onePayAmount,BigDecimal loanAmount,BigDecimal oneOrderPayAmount){
		PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
		payOrderUpdateReqDto.setOrderId(orderLogPay.getOrderId());
		payOrderUpdateReqDto.setBizType(BizTypeEnum.STAGE.getCode());
		payOrderUpdateReqDto.setFunderPayAmt(loanAmount);
		payOrderUpdateReqDto.setOrderPayAmt(oneOrderPayAmount);
		payOrderUpdateReqDto.setPayAmt(onePayAmount);
		payOrderUpdateReqDto.setFunderPayStatus(FunderPayStatusEnum.WAIT_FUNDER_PAY.getCode());//待垫资
		return payOrderUpdateReqDto;
	}

}
