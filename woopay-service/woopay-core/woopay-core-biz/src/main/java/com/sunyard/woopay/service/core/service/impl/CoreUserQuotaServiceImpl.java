package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.CanStageEnum;
import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.BizDealException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.*;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.mapper.CoreCustomerInfMapper;
import com.sunyard.woopay.data.mapper.CoreOrganInfoMapper;
import com.sunyard.woopay.service.core.dto.DevcInfo;
import com.sunyard.woopay.service.core.dto.UserQuotaDto;
import com.sunyard.woopay.service.core.dto.UserQuotaResultDto;
import com.sunyard.woopay.service.core.dto.req.CoreCreditQuotaQueryReqDto;
import com.sunyard.woopay.service.core.service.UserQuotaService;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.req.ScenesInfoDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang.StringUtils.isNotEmpty;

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

    @Autowired
    private CoreOrganInfoMapper coreOrganInfoMapper;

	@Resource
	private WoopayOrderFeign woopayOrderFeign;

    @Override
    public ApiRespDto<UserQuotaResultDto> apply(ApiReqDto<UserQuotaDto> apiReqDto) {
		log.info("用户授信 请求参数 {}", JSONObject.toJSONString(apiReqDto));
		//校验参数
		apiReqDto.validateParam();
		UserQuotaDto quotaDto = apiReqDto.getContent();
		DevcInfo devcInfo = quotaDto.getDevcInfo();
		if (devcInfo != null) {
			devcInfo.validateParam();
		}

		//根据订单号查询订单金额
//		String amt = orderLogPayMapper.queryAmtByOrderId(quotaDto.getOrderId());
		PayOrderQueryRespDto payOrderQueryRespDto = null;
		if (quotaDto.getOrderId() != null) {
			PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(quotaDto.getOrderId());
			R r = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
			payOrderQueryRespDto = ConvertUtils.convertData(r.getData(), PayOrderQueryRespDto.class);

		}
		R result = null;
		if ("C".equals(quotaDto.getApplyType())) {
			//根据用户号查询客户信息
			CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(quotaDto.getUserId());
			if (customerInf == null) {
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(),BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg())));
			}
			//证件信息
			JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());
			if (idCardJson == null) {
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_IDINFO_NULL.getCode(), BizDealError.CORE_IDINFO_NULL.getMsg())));
			}
			if ("01".equals(customerInf.getRealNameStatus())) {
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_IDINFO_CHECK_FAILD.getCode(), BizDealError.CORE_IDINFO_CHECK_FAILD.getMsg())));
			}
			if ("01".equals(customerInf.getFaceRecognition())) {
				return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_FACE_CHECK_FAILD.getCode(), BizDealError.CORE_FACE_CHECK_FAILD.getMsg())));
			}
			CustomerCreditQuotaReqDto reqDto = new CustomerCreditQuotaReqDto();
			reqDto.setCustomerId(quotaDto.getUserId());
			reqDto.setCustomerName(idCardJson.getString("name"));
			reqDto.setIdNo(idCardJson.getString("idNo"));
			reqDto.setPhoneNumber(customerInf.getPhoneNumber());
			reqDto.setOrderId(quotaDto.getOrderId());
			if (payOrderQueryRespDto != null && payOrderQueryRespDto.getPayAmt() != null){
				reqDto.setOrderAmout(payOrderQueryRespDto.getPayAmt().toPlainString());
			}
			if (isNotEmpty(quotaDto.getOrderId())) {
				PayOrderUpdateReqDto payOrderUpdateReqDto = new PayOrderUpdateReqDto();
				payOrderUpdateReqDto.setOrderId(quotaDto.getOrderId());
				payOrderUpdateReqDto.setCustomerId(quotaDto.getUserId());
				payOrderUpdateReqDto.setCustomerName(customerInf.getCustomerName());
				payOrderUpdateReqDto.setDevcInfo(JSONUtil.toJsonStr(quotaDto.getDevcInfo()));
				woopayOrderFeign.updateById(payOrderUpdateReqDto);
			}
			log.info("客户额度授信 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
			result = intoFeign.customerCreditQuota(reqDto);
			log.info("客户额度授信 信贷中心返回结果{}", JSONUtil.toJsonStr(result));
		} else if ("M".equals(quotaDto.getApplyType())) {
			CoreOrganInfo merchantInfo = coreOrganInfoMapper.selectById(quotaDto.getUserId());
			MerchantCreditQuotaReqDto reqDto = new MerchantCreditQuotaReqDto();
			reqDto.setMerchantId(quotaDto.getUserId());
			reqDto.setMerchantName(merchantInfo.getName());
			reqDto.setLevel(merchantInfo.getLevel());
			reqDto.setStarLevel(merchantInfo.getStarLevel());
			CoreOrganInfo funderInfo = coreOrganInfoMapper.selectById(quotaDto.getFunderId());
			reqDto.setFunderId(quotaDto.getFunderId());
			reqDto.setFunderName(funderInfo.getName());
			log.info("商户额度授信 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
			result = intoFeign.merchantCreditQuota(reqDto);
			log.info("商户额度授信 信贷中心返回结果{}", JSONUtil.toJsonStr(result));
		}
		if (result.isSuccess()) {
			UserQuotaResultDto quotaResult = new UserQuotaResultDto();
			String canStage = null;
			if ("M".equals(quotaDto.getApplyType())) {
				MerchantCreditQuotaRespDto merchantCreditQuotaRespDto =
						ConvertUtils.convertData(result.getData(), MerchantCreditQuotaRespDto.class);
				quotaResult.setUsableQuota(merchantCreditQuotaRespDto.getUsableQuota());
				quotaResult.setDefaultQuota(merchantCreditQuotaRespDto.getDefaultQuota());
				//quotaResult.setCanStage(merchantCreditQuotaRespDto.getCanStage());
				canStage = merchantCreditQuotaRespDto.getCanStage();
			} else if ("C".equals(quotaDto.getApplyType())) {
				CustomerCreditQuotaRespDto customerCreditQuotaRespDto =
						ConvertUtils.convertData(result.getData(), CustomerCreditQuotaRespDto.class);
				quotaResult.setUsableQuota(customerCreditQuotaRespDto.getUsableQuota());
				quotaResult.setDefaultQuota(customerCreditQuotaRespDto.getDefaultQuota());
				//quotaResult.setCanStage(customerCreditQuotaRespDto.getCanStage());
				canStage = customerCreditQuotaRespDto.getCanStage();
			}
			if(CanStageEnum.YES.getCode().equals(canStage)){
				quotaResult.setResult("S");
				quotaResult.setResultMsg("授信成功");
			}else{
				quotaResult.setResult(BizDealError.CR_ALL_RISK_ACCESS_REFUSE.getCode());
				quotaResult.setResultMsg(BizDealError.CR_ALL_RISK_ACCESS_REFUSE.getMsg());
			}
			return ApiRespDto.success(ResponseDto.successResp(quotaResult));

		} else if (result.isFail()) {
			return ApiRespDto.success(ResponseDto.successResp(
					new ApiRespContentDto(BizDealError.CORE_FACE_CHECK_FAILD.getCode(),
							BizDealError.CORE_FACE_CHECK_FAILD.getMsg()+ ("C".equals(quotaDto.getApplyType()) ? result.getMsg() : result.getMsg()))));
		}
		return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_FACE_CHECK_FAILD.getCode(), BizDealError.CORE_FACE_CHECK_FAILD.getMsg())));
    }
	/**
	 * 用户授信入口
	 * @param apiReqDto
	 * @return
	 */
	@Override
	public ApiRespDto<UserQuotaResultDto> userApply(ApiReqDto<UserQuotaDto> apiReqDto) {
		apiReqDto.validateParam();
		UserQuotaDto quotaDto = apiReqDto.getContent();
    	//1.调原用户授信
		ApiRespDto<UserQuotaResultDto> result =  apply(apiReqDto);
		//若授信失败，直接返回授信失败结果 或者 若无订单号，或者授信结果为，不可分期，直接返回授信结果
		if(!"S".equals(result.getContent().getResult()) || StringUtils.isEmpty(quotaDto.getOrderId())){
			return result;
		}
		UserQuotaResultDto resultDto = result.getContent();
		resultDto.setResult("S");
		resultDto.setResultMsg("通过");
		return ApiRespDto.success(orderRiskControl(quotaDto,resultDto));

	}

	/**
	 * 根据订单号，判断是否可分期，是否允许支付
	 * @param quotaDto
	 * @param resultDto
	 * @return
	 */
	public ResponseDto<UserQuotaResultDto> orderRiskControl(UserQuotaDto quotaDto,UserQuotaResultDto resultDto){
		//resultDto.setAllowPay(CanStageEnum.YES.getCode());
		//根据订单号查询订单信息
		R r = woopayOrderFeign.payOrderQueryInfo(PayOrderQueryReqDto.build(quotaDto.getOrderId(),null));
		if(!r.isSuccess()){
			return (ResponseDto.successResp(new ApiRespContentDto(BizDealError.ORDER_QUERY_ERROR.getCode(),BizDealError.ORDER_QUERY_ERROR.getMsg())));
		}
		PayOrderQueryInfoRespDto orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
		if(!quotaDto.getUserId().equals(orderLogPay.getCustomerId())){
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CORE_USER_CHECK_FAILD.getCode(), BizDealError.CORE_USER_CHECK_FAILD.getMsg()));
		}
		/*//若订单号对应流水的支付类型已经为分期支付，则直接返回成功。
		if(BizTypeEnum.STAGE.getCode().equals(orderLogPay.getBizType())){
			log.info("原支付流水已经授信成功，不再重复授信！");
			return ResponseDto.successResp(resultDto);
		}*/
		//2.授信成功，且可分期时，调信贷接口，判断额度是否足够
		//调信贷判断额度是否足够
		QuatoIsEnoughReqDto reqDto = new QuatoIsEnoughReqDto();
		reqDto.setOrderId(quotaDto.getOrderId());
		log.info("额度是否足够 请求信贷中心参数{}", JSONUtil.toJsonStr(reqDto));
		ResponseDto resultByEnough = intoFeign.quatoIsEnough(reqDto);
		log.info("额度是否足够 信贷中心返回结果{}", JSONUtil.toJsonStr(resultByEnough));
		if(!resultByEnough.isSuccess()){
			//return ResponseDto.successResp(new ApiRespContentDto("F",  resultByEnough.getMsg()));
			resultDto.setResult(resultByEnough.getSubCode());
			resultDto.setResultMsg(resultByEnough.getSubMsg());
			return ResponseDto.successResp(resultDto);
		}
		//resultDto.setCanStage(resultByEnough.getData().getCanStage());
		//3.如果全额付，则不需要调支用接口，无需借款申请，无需更新订单信息
	/*	if(CanStageEnum.NO.getCode().equals(resultByEnough.getData().getCanStage())){
			resultDto.setResult(BizDealError.CR_ALL_QUOTA_NO_ENOUGH.getCode());
			resultDto.setResultMsg(BizDealError.CR_ALL_QUOTA_NO_ENOUGH.getMsg());
			return ResponseDto.successResp(resultDto);
		}*/
		//根据用户号查询客户信息
		CoreCustomerInf customerInf = coreCustomerInfMapper.selectById(quotaDto.getUserId());
		if (customerInf == null) {
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CUSTOMER_INFO_NOT_FUNDER.getCode(), BizDealError.CUSTOMER_INFO_NOT_FUNDER.getMsg()));
		}
		//证件信息
		JSONObject idCardJson = JSONObject.parseObject(customerInf.getIdCardInfo());

		//获取订单分期信息，订单实付金额 贷款金额 订单应付金额
		List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = new ArrayList<>();
		if(StringUtils.isNotEmpty(orderLogPay.getStageInfo())) {
			stageInfoDtos = JSONUtil.toList(orderLogPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
			if (stageInfoDtos.size() <= 0) {
				return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_STAGE_IS_NULL.getCode(), BizDealError.CR_STAGE_IS_NULL.getMsg()));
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
		//若订单存在营销，则重新计算分期信息,重新获取订单应付金额
		if(orderLogPay.getOrderSumAjustAmt().compareTo(BigDecimal.ZERO)==1){
			R<CaclStageRuleRespDto> caclStageRuleRespDtoR = intoFeign.caclStageRule(CaclStageRuleReqDto.build("M", orderLogPay.getMerchantId(), orderLogPay.getOrderSumAmt().toString()));
			if (caclStageRuleRespDtoR.isFail()) {
				return ResponseDto.successResp(new ApiRespContentDto("F", "分期信息计算异常！"));
			}
			CaclStageRuleRespDto caclstageInfo = caclStageRuleRespDtoR.getData();
			if (!StringUtils.equals(caclstageInfo.getIsStage(), "0")) { //0-可分期 1-不可分期
				return ResponseDto.successResp(new ApiRespContentDto("F", "订单总金额不可分期！"));

			}
			List<CaclStageRuleRespDto.RepayListDto> stageList = caclstageInfo.getRepayList();
			if (CollectionUtils.isEmpty(stageList)) {
				return ResponseDto.successResp(new ApiRespContentDto("F", "分期信息不能为空！"));
			}
			oneOrderPayAmount = new BigDecimal(stageList.get(0).getPlanRepayAmt());

		}

		//分期付，调分控支用接口，调借款申请借款，并更新订单信息为分期付
		RiskSpendReqDto riskSpendReqDto = riskSpendReqDto(CanStageEnum.YES.getCode(),quotaDto,idCardJson,customerInf,loanAmount,resultDto);
		log.info("风控支用 请求信贷中心参数{}", JSONUtil.toJsonStr(riskSpendReqDto));
		R<RiskSpendRespDto> resultBySpend = intoFeign.riskSpend(riskSpendReqDto);
		log.info("风控支用 信贷中心返回结果{}", JSONUtil.toJsonStr(resultBySpend));
		if(!resultBySpend.isSuccess()){
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_RISK_SPEND_FAILD.getCode(), BizDealError.CR_RISK_SPEND_FAILD.getMsg()+ resultBySpend.getMsg()));
		}
	/*	resultDto.setAllowPay(resultBySpend.getData().getAllowPay());
		resultDto.setCanStage(resultBySpend.getData().getCanStage());
		//如果不能支付，或者需全额付，则直接返回
		if(CanStageEnum.NO.getCode().equals(resultBySpend.getData().getAllowPay()) || CanStageEnum.NO.getCode().equals(resultBySpend.getData().getCanStage()))){
			return ResponseDto.successResp(resultDto);
		}*/
		if(CanStageEnum.NO.getCode().equals(resultBySpend.getData().getAllowPay())){
			resultDto.setResult(BizDealError.CR_RISK_SPEND_REFUSE_PAY.getCode());
			resultDto.setResultMsg(BizDealError.CR_RISK_SPEND_REFUSE_PAY.getMsg());
			return ResponseDto.successResp(resultDto);
		}
		if(CanStageEnum.NO.getCode().equals(resultBySpend.getData().getCanStage())){
			resultDto.setResult(BizDealError.CR_ALL_RISK_SPEND_REFUSE.getCode());
			resultDto.setResultMsg(BizDealError.CR_ALL_RISK_SPEND_REFUSE.getMsg());
			return ResponseDto.successResp(resultDto);
		}
		//可分期，调借款申请
		R borrowApplyResult = borrowApply(quotaDto,orderLogPay,loanAmount);
		if(!borrowApplyResult.isSuccess()){
			return ResponseDto.successResp(new ApiRespContentDto(BizDealError.CR_ALL_FUNDER_BORROW_AMT.getCode(), BizDealError.CR_ALL_FUNDER_BORROW_AMT.getMsg() + borrowApplyResult.getMsg()));
		}
		//借款申请成功后，更新订单中心分期信息
		R upResult = woopayOrderFeign.updateById(payOrderUpdateReqDto(orderLogPay,onePayAmount,loanAmount,oneOrderPayAmount));
		if(!upResult.isSuccess()){
			return ResponseDto.successResp(new ApiRespContentDto("F", "更新订单信息失败：" + upResult.getMsg()));
		}
		return ResponseDto.successResp(resultDto);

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
		UserQuotaDto userQuotaDto = new UserQuotaDto();
		BeanUtils.copyProperties(quotaDto,userQuotaDto);
		userQuotaDto.setApplyType(quotaDto.getQueryType());
		userQuotaResultDto.setResult("S");
		userQuotaResultDto.setResultMsg("授信查询成功");
		return orderRiskControl(userQuotaDto,userQuotaResultDto);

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
	 * @param quotaDto
	 * @param orderLogPay
	 * @param loanAmount
	 * @return
	 */
	public R borrowApply(UserQuotaDto quotaDto,PayOrderQueryInfoRespDto orderLogPay,BigDecimal loanAmount){
		//可分期，则调信贷客户借款申请
		CustBorrowApplyReqDto custBorrowApplyReqDto = new CustBorrowApplyReqDto();
		BeanUtils.copyProperties(orderLogPay,custBorrowApplyReqDto);
		AntifraudDataDto antifraudDataDto = new AntifraudDataDto();
		BeanUtils.copyProperties(quotaDto.getDevcInfo(),antifraudDataDto);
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
	 * @param quotaDto
	 * @param idCardJson
	 * @param customerInf
	 * @param loanAmount
	 * @param resultDto
	 * @return
	 */
	public RiskSpendReqDto riskSpendReqDto(String canStage,UserQuotaDto quotaDto,JSONObject idCardJson, CoreCustomerInf customerInf ,BigDecimal loanAmount ,UserQuotaResultDto resultDto){
		RiskSpendReqDto riskSpendReqDto = new RiskSpendReqDto();
		riskSpendReqDto.setCanStage(canStage);
		riskSpendReqDto.setCustomerId(quotaDto.getUserId());
		riskSpendReqDto.setCustomerName(idCardJson.getString("name"));
		riskSpendReqDto.setDefaultQuota(resultDto.getDefaultQuota());
		riskSpendReqDto.setLoanAmount(loanAmount.toString());
		riskSpendReqDto.setIdNo(idCardJson.getString("idNo"));
		riskSpendReqDto.setOrderId(quotaDto.getOrderId());
		riskSpendReqDto.setOtherInfo(JSONUtil.toJsonStr(quotaDto.getDevcInfo()));
		riskSpendReqDto.setPhoneNumber(customerInf.getPhoneNumber());
		return riskSpendReqDto;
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
