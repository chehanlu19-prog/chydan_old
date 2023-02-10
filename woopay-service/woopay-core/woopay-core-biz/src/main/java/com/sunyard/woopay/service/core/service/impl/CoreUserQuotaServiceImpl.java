package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.Response;
import com.kuye.chydan.common.core.util.StringUtils;
import com.kuye.chydan.service.order.dto.common.DeviceInfo;
import com.kuye.chydan.service.order.dto.quota.CustQuotaCmd;
import com.kuye.chydan.service.order.dto.req.CustOperateLogReqDto;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.DevcInfo;
import com.kuye.chydan.service.order.dto.req.orderbizinfo.QueryOrderInfoReqDto;
import com.kuye.chydan.service.order.dto.resp.UserQuotaResp;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.QueryOrderInfoResDto;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.kuye.chydan.service.order.feign.ChydanQuotaFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.CanStageEnum;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.UserTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.credit.CreditStatus;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.risk.dto.CommonDateDto;
import com.sunyard.woopay.common.risk.dto.PersonalDataDto;
import com.sunyard.woopay.common.risk.dto.StatDataDto;
import com.sunyard.woopay.common.risk.dto.req.RiskInterfaceReqDto;
import com.sunyard.woopay.common.risk.dto.resp.AccessRespDto;
import com.sunyard.woopay.common.risk.dto.resp.RiskInterfaceRespDto;
import com.sunyard.woopay.common.risk.service.RiskService;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreProvinceInfo;
import com.sunyard.woopay.data.entity.CrCustomerOperateLog;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.service.core.dto.CustomerCreditQuotaReqDto;
import com.sunyard.woopay.service.core.dto.CustomerCreditQuotaRespDto;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;
import com.sunyard.woopay.service.core.manager.CustomerOperateManager;
import com.sunyard.woopay.service.core.manager.FunderManager;
import com.sunyard.woopay.service.core.sendFunder.dto.CustInComeRespDto;
import com.sunyard.woopay.service.core.sendFunder.dto.CustomerInCome;
import com.sunyard.woopay.service.core.service.CoreProvinceInfoService;
import com.sunyard.woopay.service.core.service.CrCustomerOperateLogService;
import com.sunyard.woopay.service.core.service.CrUserCreditInfoService;
import com.sunyard.woopay.service.core.service.UserQuotaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * @description: 用户授信ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:33
 **/
@Slf4j
@Service
public class CoreUserQuotaServiceImpl implements UserQuotaService {

//	@Resource
//	private IntoFeign intoFeign;
//
//	@Autowired
//	@Qualifier("snowflakeSequence")
//	private Sequence sequence;
//	@Value("${riskPass.merchantId}")
//	private String riskPassMchId;
//	@Value("${riskPass.amount}")
//	private String riskPassAmount;
//
    @Autowired
    private CoreCustomerInfMapper coreCustomerInfMapper;

	@Autowired
	private CoreProvinceInfoService coreProvinceInfoService;

	@Autowired
	private CrCustomerOperateLogService crCustomerOperateLogService;

	@Autowired
	private CrUserCreditInfoService crUserCreditInfoService;

	@Autowired
	private ChydanQuotaFeign quotaFeign;

	@Autowired
	private ChydanOrderFeign chydanOrderFeign;

	@Autowired
	private CustomerOperateManager customerOperateManager;

	@Autowired
	private RiskService riskService;

	@Autowired
	private FunderManager funderManager;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Value("${dashboard.merchantId}")
	private String riskPassMchId;
	@Value("${riskPass.amount}")
	private String riskPassAmount;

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
		DeviceInfo devcInfo = quotaDto.getDevcInfo();
		if (devcInfo != null) {
			validateParam(devcInfo);
		}
		CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(quotaDto.getUserId());
		if (customerInf == null) {
			saveCustOperateLog(quotaDto,"00", BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg())));
		}
		//根据订单号查询订单信息
		//TODO 根据订单号查询订单信息(新的订单表)
		QueryOrderInfoResDto orderLogPay = new QueryOrderInfoResDto();
		if(StringUtils.isNotEmpty(quotaDto.getOrderId())){
			QueryOrderInfoReqDto payOrderQueryReqDto = new QueryOrderInfoReqDto();
			payOrderQueryReqDto.setOrderId(quotaDto.getOrderId());
			R<QueryOrderInfoResDto> r = chydanOrderFeign.queryOrderById(payOrderQueryReqDto,SecurityConstants.FROM_IN);
			if(r.isFail()){
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.ORDER_NO_ERROR.getCode(),BizDealError.ORDER_NO_ERROR.getMsg())));
			}
			orderLogPay = r.getData();
		}
		//证件信息
		JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());
		if (idCardJson == null) {
			saveCustOperateLog(quotaDto,"00",BizDealError.CORE_IDINFO_NULL.getCode(),BizDealError.CORE_IDINFO_NULL.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_IDINFO_NULL.getCode(), BizDealError.CORE_IDINFO_NULL.getMsg())));
		}
		if ("01".equals(customerInf.getRealNameStatus())) {
			saveCustOperateLog(quotaDto,"00",BizDealError.CORE_IDINFO_CHECK_FAILD.getCode(),BizDealError.CORE_IDINFO_CHECK_FAILD.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_IDINFO_CHECK_FAILD.getCode(), BizDealError.CORE_IDINFO_CHECK_FAILD.getMsg())));
		}
		if ("01".equals(customerInf.getFaceRecognition())) {
			saveCustOperateLog(quotaDto,"00",BizDealError.CORE_FACE_CHECK_FAILD.getCode(),BizDealError.CORE_FACE_CHECK_FAILD.getMsg());
			return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_FACE_CHECK_FAILD.getCode(), BizDealError.CORE_FACE_CHECK_FAILD.getMsg())));
		}
		CustomerCreditQuotaReqDto reqDto = new CustomerCreditQuotaReqDto();
		reqDto.setCustomerId(quotaDto.getUserId());
		reqDto.setCustomerName(idCardJson.getString("name"));
		reqDto.setIdNo(idCardJson.getString("idNo"));
		reqDto.setPhoneNumber(customerInf.getPhoneNumber());
		reqDto.setMerchantId(quotaDto.getMerchantId());
		if(StringUtils.isNotEmpty(orderLogPay.getProductCode())){
			//TODO ONLINE-00 STATIC_CODE-03 DYNAMIC_CODE-02 SCAN-01
			reqDto.setPayScenes(orderLogPay.getProductCode());//支付场景
			switch(orderLogPay.getProductCode()){
				case "ONLINE":reqDto.setPayScenes("00");break;
				case "STATIC_CODE":reqDto.setPayScenes("03");break;
				case "DYNAMIC_CODE":reqDto.setPayScenes("02");break;
				case "SCAN":reqDto.setPayScenes("01");break;
			}
		}
		//根据身份证号获取用户户籍地
		String province = "";
		String city = "";
		String twoAreaCode = idCardJson.getString("idNo").substring(0,2);
		QueryWrapper hjqw = new QueryWrapper();
		hjqw.eq("number",twoAreaCode+"0000");
		CoreProvinceInfo provinceQuery = coreProvinceInfoService.getOne(hjqw);
		if(null != provinceQuery){
			province = areaReplace(provinceQuery.getArea());
		}
		//直辖市
		if("11".equals(twoAreaCode) || "31".equals(twoAreaCode) || "50".equals(twoAreaCode) || "12".equals(twoAreaCode)){
			city = province;
		}else{
			QueryWrapper cityqw = new QueryWrapper();
			cityqw.eq("number",idCardJson.getString("idNo").substring(0,4)+"00");
			CoreProvinceInfo cityQuery = coreProvinceInfoService.getOne(cityqw);
			if(null != cityQuery){
				city = areaReplace(cityQuery.getArea());
			}
		}
		reqDto.setProvince(province);
		reqDto.setCity(city);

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
				//TODO 授信失败 调用订单转全额付接口
				if(StringUtils.isNotEmpty(quotaDto.getOrderId())){
					log.info("授信失败,调用订单转全额付接口");
					chydanOrderFeign.changeToFullPay(quotaDto.getOrderId(),BizDealError.CR_ACCESS_FAILD.getMsg(), com.kuye.chydan.common.core.constant.SecurityConstants.FROM_IN);
				}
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
			saveCustOperateLog(quotaDto,"00",code,msg);
			return ApiRespDto.success(ResponseDto.successResp(quotaResult));
		}
		saveCustOperateLog(quotaDto,"00",BizDealError.CR_ACCESS_FAILD.getCode(), BizDealError.CR_ACCESS_FAILD.getMsg());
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
			operate.eq("invoke_type", InvokeTypeEnum.ADMIN.getCode());
			operate.eq("invoke_drctn",InvokeTypeEnum.PAY_TO_RISK.getCode());
			operate.ne("resp_code","CR_SYS_RISK_ERROR");
			operate.ge("DATE_FORMAT(created_time,'%Y%m%d')", LocalDateTime.now().minus(30, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			List<CrCustomerOperateLog> customerOperateLogs = crCustomerOperateLogService.list(operate);
			if(!customerOperateLogs.isEmpty() && customerOperateLogs.size()>=3){
				log.info("该客户30天内准入次数已达到三次，不可再做准入");
				return R.failed("该客户30天内准入次数已达到三次，不可再做准入！");
			}
			log.info("根据客户号查询授信信息表");
			UserQuotaResp userQuotaResp =crUserCreditInfoService.queryUserCrInfo(UserTypeEnum.CUST_TYPE.getCode(),req.getCustomerId(),"PLAT_QUOTA");
			if(userQuotaResp==null){
				log.info("客户授信信息不存在则新增一条记录!");
				CustQuotaCmd custQuotaCmd =crUserInfoDto(req,UserTypeEnum.CUST_TYPE.getCode());
				userQuotaResp=new UserQuotaResp();
				BeanUtils.copyProperties(custQuotaCmd,userQuotaResp);
				Response response=quotaFeign.createCustQuota(custQuotaCmd, SecurityConstants.FROM_IN);
				if(!response.isSuccess()){
					return R.failed("登记授信信息表失败！");
				}
			}else{
				log.info("客户授信信息已存在!");
				if(CreditStatus.CREDIT_FUNDER_SUCC.getCode().equals(userQuotaResp.getCreditStatus())){
					log.info("该客户已授信!");
					respDto.setDefaultQuota(userQuotaResp.getCreditQuota().toString());
					respDto.setUsableQuota(userQuotaResp.getUsableQuota().toString());
					return R.ok(respDto);
				}
			}
			log.info("更新授信状态为授信中");
			updateCrUserInfo(userQuotaResp, CreditStatus.CREDITING.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
			//调风控接口授信
			RiskInterfaceReqDto riskInterfaceReqDto =riskInterfaceReqDto(req,"0");
			log.info("调风控接口授信入参：{}",riskInterfaceReqDto);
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
				updateCrUserInfo(userQuotaResp,CreditStatus.CREDIT_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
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
					updateCrUserInfo(userQuotaResp,CreditStatus.CREDIT_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
					respDto.setCanStage("Y");
					return R.ok(respDto);
				}else{
					creditAmt = new BigDecimal(riskPassAmount);
				}
			}else{
				creditAmt = new BigDecimal(accessRespDto.getAdviseAmount());//授信额度
			}
			log.info("更新授信结果及授信金额");
			updateCrUserInfo(userQuotaResp,CreditStatus.CREDITED.getCode(),creditAmt,creditAmt);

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
				updateCrUserInfo(userQuotaResp,CreditStatus.CREDIT_FUNDER_SUCC.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
				return R.ok(respDto);
			}
			if(null == custInComeRespDto || "F".equals(custInComeRespDto.getResult()) ){
				updateCrUserInfo(userQuotaResp,CreditStatus.CREDIT_FUNDER_FAILD.getCode(),new BigDecimal(0.00),new BigDecimal(0.00));
				respDto.setCanStage("Y");
				return R.ok(respDto);
			}
			log.info("更新状态为通知资金方成功");
			if(StringUtils.isNotEmpty(custInComeRespDto.getDefaultQuota())){
				creditAmt = new BigDecimal(custInComeRespDto.getDefaultQuota());
			}
			updateCrUserInfo(userQuotaResp,CreditStatus.CREDIT_FUNDER_SUCC.getCode(),creditAmt,creditAmt);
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
		commonDateDto.setProvince(req.getProvince());//省份
		commonDateDto.setCity(req.getCity());
		riskInterfaceReqDto.setCommonData(commonDateDto);
		riskInterfaceReqDto.setAntifraudData(req.getOtherInfo());
		if(StringUtils.isNotEmpty(req.getMerchantId())){
			PersonalDataDto personalDataDto = new PersonalDataDto();
			personalDataDto.setMerchantId(req.getMerchantId());
			riskInterfaceReqDto.setPersonalData(personalDataDto);
		}
		if(StringUtils.isNotEmpty(req.getPayScenes())){
			StatDataDto statDataDto = new StatDataDto();
			statDataDto.setBizScenes(req.getPayScenes());
			riskInterfaceReqDto.setStatData(statDataDto);
		}
		return riskInterfaceReqDto;
	}

	/**
	 * 新增授信信息
	 */
	public CustQuotaCmd crUserInfoDto(CustomerCreditQuotaReqDto req, String type) {
		CustQuotaCmd custQuotaCmd = new CustQuotaCmd();
		BeanUtils.copyProperties(req,custQuotaCmd);
		custQuotaCmd.setCreditStatus(CreditStatus.WAIT_CREDIT.getCode());//待授信
		custQuotaCmd.setQuotaType("PLAT_QUOTA");
		custQuotaCmd.setUsableQuota(new BigDecimal(0.00));
		custQuotaCmd.setCreditQuota(new BigDecimal(0.00));
		custQuotaCmd.setTempQuota(new BigDecimal(0.00));
		custQuotaCmd.setFreezeQuota(new BigDecimal(0.00));
		return custQuotaCmd;
	}

	/**
	 * 更新授信信息
	 */
	public boolean updateCrUserInfo(UserQuotaResp userQuotaResp,String status,BigDecimal defaultAmt,BigDecimal usableAmt) {
		//更新授信结果
		CustQuotaCmd custQuotaCmd=new CustQuotaCmd();
		custQuotaCmd.setCustomerId(userQuotaResp.getCustomerId());
		custQuotaCmd.setUpdatedTime(LocalDateTime.now());
		custQuotaCmd.setCreditStatus(status);//已授信
		custQuotaCmd.setQuotaType("PLAT_QUOTA");
		if(defaultAmt.compareTo(BigDecimal.ZERO)>0){
			custQuotaCmd.setCreditQuota(defaultAmt);//由风控或资方给出
		}
		if(usableAmt.compareTo(BigDecimal.ZERO)>0){
			custQuotaCmd.setUsableQuota(usableAmt);;//由风控或资方给出
		}
//		crUserCreditInfoService.updateById(crUserInfo);
		Response response=quotaFeign.updateCustQuota(custQuotaCmd,SecurityConstants.FROM_IN);
		if(response.isSuccess()){
			return true;
		}else {
			return false;
		}
	}

	/**
	 * 去掉省、市、区、自治州等字符
	 */
	public String areaReplace(String area){
		if(area.contains("市") || area.contains("省") || area.contains("盟")){
			area = area.substring(0,area.length()-1);
		}else if(area.contains("地区")){
			area = area.substring(0,area.length()-2);
		}
		return area;
	}

	public void validateParam(DeviceInfo devcInfo) {
		if (com.sunyard.woopay.common.core.util.StringUtils.isEmpty(devcInfo.getIp())) {
			throw new ParamValidateMissException("MISSING PARAM IP ","ip信息不能为空");
		}
		if (com.sunyard.woopay.common.core.util.StringUtils.isEmpty(devcInfo.getLoginTime())) {
			throw new ParamValidateMissException("MISSING PARAM loginTime ","登录时间不能为空！");
		}
	}

	/**
	 * 支用记录客户操作日志
	 * @return
	 */
	public R saveCustOperateLog(UserQuotaDto quotaDto,String type,String respCode,String respMsg){
		CustOperateLogReqDto custOperateLogReqDto = new CustOperateLogReqDto();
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
		com.sunyard.woopay.common.core.util.R custOperate = customerOperateManager.custOperate(custOperateLogReqDto);
		log.info("记录客户操作日志出参：{}",custOperate);
		return R.ok();
	}
}
