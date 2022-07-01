package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.CanStageEnum;
import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.InvokeTypeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.*;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.service.core.dto.DevcInfo;
import com.sunyard.woopay.service.core.dto.RiskControlDto;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;
import com.sunyard.woopay.service.core.dto.req.CoreCreditQuotaQueryReqDto;
import com.sunyard.woopay.service.core.service.UserQuotaService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.ScenesInfoDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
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
    private CoreCustomerInfMapper coreCustomerInfMapper;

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
//		if ("C".equals(quotaDto.getApplyType())) {
			//根据用户号查询客户信息
			CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(quotaDto.getUserId());
			if (customerInf == null) {
				saveCustOperateLog(null,quotaDto,"00",BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg());
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg())));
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

//			reqDto.setOrderId(quotaDto.getOrderId());
//			if (payOrderQueryRespDto != null && payOrderQueryRespDto.getPayAmt() != null){
//				reqDto.setOrderAmout(payOrderQueryRespDto.getPayAmt().toPlainString());
//			}
//			if (isNotEmpty(quotaDto.getOrderId())) {
//				PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
//				payOrderUpdateReqDto.setOrderId(quotaDto.getOrderId());
//				payOrderUpdateReqDto.setCustomerId(quotaDto.getUserId());
//				payOrderUpdateReqDto.setCustomerName(customerInf.getCustomerName());
//				payOrderUpdateReqDto.setDevcInfo(JSONUtil.toJsonStr(quotaDto.getDevcInfo()));
//				woopayOrderFeign.updateById(payOrderUpdateReqDto);
//			}
			log.info("客户额度授信 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
			R  result = intoFeign.customerCreditQuota(reqDto);
			log.info("客户额度授信 信贷中心返回结果{}", JSONUtil.toJsonStr(result));
//		} else if ("M".equals(quotaDto.getApplyType())) {
//			CoreOrganInfo merchantInfo = coreOrganInfoMapper.selectById(quotaDto.getUserId());
//			MerchantCreditQuotaReqDto reqDto = new MerchantCreditQuotaReqDto();
//			reqDto.setMerchantId(quotaDto.getUserId());
//			reqDto.setMerchantName(merchantInfo.getName());
//			reqDto.setLevel(merchantInfo.getLevel());
//			reqDto.setStarLevel(merchantInfo.getStarLevel());
//			CoreOrganInfo funderInfo = coreOrganInfoMapper.selectById(quotaDto.getFunderId());
//			reqDto.setFunderId(quotaDto.getFunderId());
//			reqDto.setFunderName(funderInfo.getName());
//			log.info("商户额度授信 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
//			result = intoFeign.merchantCreditQuota(reqDto);
//			log.info("商户额度授信 信贷中心返回结果{}", JSONUtil.toJsonStr(result));
//		}
		if (result.isSuccess()) {
			UserQuotaResultDto quotaResult = new UserQuotaResultDto();
			String canStage = null;
//			if ("M".equals(quotaDto.getApplyType())) {
//				MerchantCreditQuotaRespDto merchantCreditQuotaRespDto =
//						ConvertUtils.convertData(result.getData(), MerchantCreditQuotaRespDto.class);
//				quotaResult.setUsableQuota(merchantCreditQuotaRespDto.getUsableQuota());
//				quotaResult.setDefaultQuota(merchantCreditQuotaRespDto.getDefaultQuota());
//				//quotaResult.setCanStage(merchantCreditQuotaRespDto.getCanStage());
//				canStage = merchantCreditQuotaRespDto.getCanStage();
//			} else if ("C".equals(quotaDto.getApplyType())) {
				CustomerCreditQuotaRespDto customerCreditQuotaRespDto =
						ConvertUtils.convertData(result.getData(), CustomerCreditQuotaRespDto.class);
				quotaResult.setUsableQuota(customerCreditQuotaRespDto.getUsableQuota());
				quotaResult.setDefaultQuota(customerCreditQuotaRespDto.getDefaultQuota());
				//quotaResult.setCanStage(customerCreditQuotaRespDto.getCanStage());
				canStage = customerCreditQuotaRespDto.getCanStage();
//			}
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
		R result = intoFeign.merchantCreditQuota(reqDto);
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
		custOperateLogReqDto.setInvokeDrctn(InvokeTypeEnum.APPLET_TO_PAY.getCode());
		custOperateLogReqDto.setInvokeStatus(type);
		custOperateLogReqDto.setRespCode(respCode);
		custOperateLogReqDto.setRespMsg(respMsg);
		log.info("记录客户操作日志入参：{}",custOperateLogReqDto);
		R custOperate = intoFeign.custOperate(custOperateLogReqDto);
		log.info("记录客户操作日志出参：{}",custOperate);
		return R.ok();
	}

	/**
	 * 用户授信信息查询
	 * @param apiReqDto
	 * @return
	 */
	@Override
	public ResponseDto<UserQuotaResultDto> userCreditQuotaQuery(ApiReqDto<CoreCreditQuotaQueryReqDto> apiReqDto) {
		//校验参数
		apiReqDto.validateParam();
		CoreCreditQuotaQueryReqDto quotaDto = apiReqDto.getContent();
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

		ResponseDto<CreditQuotaQueryRespDto> responseDto = intoFeign.userCreditQuotaQuery(CreditQuotaQueryReqDto.build(quotaDto.getQueryType(), quotaDto.getUserId(), null,null));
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
			R result = intoFeign.customerCreditQuota(reqDto);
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
	 * 商户授信
	 * @param quotaDto
	 * @return
	 */
	public ResponseDto merchantCreditQuota(CoreCreditQuotaQueryReqDto quotaDto){
		UserQuotaResultDto userQuotaResultDto = new UserQuotaResultDto();
		ResponseDto<CreditQuotaQueryRespDto> responseDto = intoFeign.userCreditQuotaQuery(CreditQuotaQueryReqDto.build(quotaDto.getQueryType(), quotaDto.getUserId(), null,null));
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
