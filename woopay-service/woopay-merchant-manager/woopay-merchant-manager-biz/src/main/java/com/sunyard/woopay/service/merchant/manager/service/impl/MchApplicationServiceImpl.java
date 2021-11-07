package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.NumberUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.detail.info.BusinessInfo;
import com.sunyard.woopay.service.account.dto.detail.info.HoldingCompanyInfo;
import com.sunyard.woopay.service.account.dto.provide.AcctValidationParam;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.UseApplyProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.res.MchApplyQueryProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.MchApplicationService;
import com.unionpay.upyzt.Upyzt;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.MchApplication;
import com.unionpay.upyzt.resp.MchApplicationResp;
import com.unionpay.upyzt.resp.MchApplicationStoreResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 二级商户进件
 * Created by Administrator on 2021/3/26 0026.
 */
@Slf4j
@Service
public class MchApplicationServiceImpl implements MchApplicationService {

    @Override
    public ResponseDto mchApplications(MchApplyProvideReqDto bizReqDto) {
		// 组装数据
		Map<String, Object> params = buildReqParams(bizReqDto);
        log.info("二级商户进件请求体【{}】", JSONObject.toJSON(params));
		MchApplicationStoreResp resp =null;
		try {
			// 调用接口发起
			resp = MchApplication.create(params);
			log.info("二级商户进件响应体【{}】",JSONObject.toJSON(resp));
		} catch (UpyztException e){
			log.error("调用云直通-二级商户进件接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-二级商户进件接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
		// 封装返回
		return buildRespData(resp);
    }

	/**
	 * 组装返回数据
	 * @param resp
	 * @return
	 */
	private ResponseDto buildRespData(MchApplicationStoreResp resp){
		UseApplyProvideRespDto provideRespDto = BeanUtils.copyProperties(resp, UseApplyProvideRespDto.class);

		provideRespDto.setApplyId(resp.getOutRequestNo());
		provideRespDto.setBackApplyId(resp.getMchApplicationId());

		provideRespDto.setApplyStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
		return ResponseDto.successResp(provideRespDto);
	}

	/**
	 * 组装请求参数
	 * @param bizReqDto
	 * @return
	 */
	private Map<String, Object> buildReqParams(MchApplyProvideReqDto bizReqDto) {

		Map<String, Object> params = new HashMap<>();
		try {
			params.put("out_request_no", bizReqDto.getApplyId());
			params.put("organization_type", bizReqDto.getOrganizationType());
			params.put("short_name", bizReqDto.getShortName());

			Map<String, Object> businessLicence = new HashMap<>();
			businessLicence.put("copy", bizReqDto.getBusinessLicense().getCopy());
			businessLicence.put("number", bizReqDto.getBusinessLicense().getNumber());
			businessLicence.put("company_name", bizReqDto.getBusinessLicense().getCompanyName());
			businessLicence.put("company_address", bizReqDto.getBusinessLicense().getCompanyAddress());
			businessLicence.put("valid_time", bizReqDto.getBusinessLicense().getValidTime());
			params.put("business_license", businessLicence);

			Map<String, Object> legalPersonIdCard = new HashMap<>();
			legalPersonIdCard.put("type", bizReqDto.getLegalPersonIdCard().getType());
			legalPersonIdCard.put("copy", bizReqDto.getLegalPersonIdCard().getCopy());
			legalPersonIdCard.put("national", bizReqDto.getLegalPersonIdCard().getNational());
			legalPersonIdCard.put("number", Upyzt.encryptField(bizReqDto.getLegalPersonIdCard().getNumber()));
			legalPersonIdCard.put("name", Upyzt.encryptField(bizReqDto.getLegalPersonIdCard().getName()));
			legalPersonIdCard.put("valid_time", bizReqDto.getLegalPersonIdCard().getValidTime());
			params.put("legal_person_id_card", legalPersonIdCard);

			Map<String, Object> settleAcct = new HashMap<>();
			settleAcct.put("type", bizReqDto.getSettleAcct().getType());
			settleAcct.put("bank_code", bizReqDto.getSettleAcct().getBankCode());
			settleAcct.put("name", Upyzt.encryptField(bizReqDto.getSettleAcct().getName()));
			settleAcct.put("bank_address_code", bizReqDto.getSettleAcct().getBankAddressCode());
			settleAcct.put("bank_branch_code", bizReqDto.getSettleAcct().getBankBranchCode());
			settleAcct.put("bank_acct_no", Upyzt.encryptField(bizReqDto.getSettleAcct().getBankAcctNo()));
			params.put("settle_acct", settleAcct);
			BusinessInfo businessInfos = bizReqDto.getBusinessInfo();
			if(null != businessInfos){
				Map<String, Object> businessInfo = new HashMap<>();
				businessInfo.put("type", businessInfos.getType());
				businessInfo.put("sub_type", businessInfos.getSubType());
				businessInfo.put("economy", businessInfos.getEconomy());
				businessInfo.put("scale", businessInfos.getScale());
				params.put("business_info", businessInfo);
			}

			HoldingCompanyInfo holdingCompanyInfo = bizReqDto.getHoldingCompany();
			if(null != holdingCompanyInfo){
				Map<String, Object> holdingCompany = new HashMap<>();
				holdingCompany.put("type", holdingCompanyInfo.getType());
				holdingCompany.put("name", holdingCompanyInfo.getName());
				holdingCompany.put("license_number", holdingCompanyInfo.getLicenseNumber());
				holdingCompany.put("license_valid_time", holdingCompanyInfo.getLicenseValidTime());
				holdingCompany.put("valid_time", holdingCompanyInfo.getLicenseValidTime());
				params.put("holding_company", holdingCompany);
			}
			params.put("legal_person_mobile_number", Upyzt.encryptField(bizReqDto.getLegalPersonMobileNumber()));
			params.put("contact_mobile_number", Upyzt.encryptField(bizReqDto.getContactMobileNumber()));
			params.put("contact_email", Upyzt.encryptField(bizReqDto.getContactEmail()));
			params.put("password", Upyzt.encryptField(bizReqDto.getPassword()));
			if(null !=  bizReqDto.getAdditionImgs()){
				params.put("addition_imgs", bizReqDto.getAdditionImgs());
			}
			if(null != bizReqDto.getAdditionDesc()){
				params.put("addition_desc", bizReqDto.getAdditionDesc());
			}
			if(null != bizReqDto.getMetadata()){
				params.put("metadata", bizReqDto.getMetadata());
			}
		} catch (Exception e){
			log.error("组装二级商户进件请求参数，处理异常错误", e);
			throw new ParamValidateMissException("request params error", "二级商户进件请求参数组装失败");
		}
		return params;
	}


	@Override
	public ResponseDto<MchApplyQueryProvideRespDto> mchApplicationsSysQuery(MchApplyQueryProvideReqDto req) {
		log.info("二级商户进件查询请求体【{}】", JSONObject.toJSON(req));
		try {
			String cusApplicationId = req.getBackApplyId();
			String outRequestNo = req.getApplyId();
			// 调用接口发起
			MchApplicationResp res = null;
			if(!StringUtils.isEmpty(cusApplicationId)){
				res = MchApplication.retrieveById(cusApplicationId);
			}else {
				res = MchApplication.retrieveByOutRequestNo(outRequestNo);
			}
			log.info("二级商户进件查询响应体【{}】", JSONObject.toJSON(res));
			// 封装返回
			return buildQueryRespData(res);
		} catch (UpyztException e) {
			log.error("调用云直通-二级商户进件查询接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-二级商户进件查询接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
	}

	/**
	 * 组装返回数据
	 * @param resp
	 * @return
	 */
	private ResponseDto<MchApplyQueryProvideRespDto> buildQueryRespData(MchApplicationResp resp){
		// 解析
		MchApplyQueryProvideRespDto provideRespDto = BeanUtils.copyProperties(resp, MchApplyQueryProvideRespDto.class);
		provideRespDto.setApplyId(resp.getOutRequestNo());
		provideRespDto.setBackApplyId(resp.getMchApplicationId());
		provideRespDto.setMetadata(JSONObject.toJSONString(resp.getMetadata()));

		if (StringUtils.equals(resp.getApplicationStatus(), "succeeded")) {
			// 成功
			provideRespDto.setMchId(resp.getMchId());
			provideRespDto.setRefBalanceAcctId(resp.getBalanceAcctId());
			provideRespDto.setRefBalanceAcctNo(resp.getRelAcctNo());
			provideRespDto.setSettleAcctId(resp.getSettleAcctId());
			provideRespDto.setApplyStatus(UserApplyEnum.APPLY_SUCCESS.getCode());

		} else if (StringUtils.equals(resp.getApplicationStatus(), "failed")) {
			// 失败
			provideRespDto.setFailedReason(JSONObject.toJSONString(resp.getFailureMsgs()));
			provideRespDto.setApplyStatus(UserApplyEnum.APPLY_FAIL.getCode());

		} else {
			// 处理中
			provideRespDto.setApplyStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
			// 二级商户账户验证打款信息
			if(null != resp.getAcctValidation()){
				AcctValidationParam acctValidationParam = new AcctValidationParam();
				acctValidationParam.setAcctName(resp.getAcctValidation().getAcctName());
				acctValidationParam.setAcctNo(resp.getAcctValidation().getAcctNo());
				acctValidationParam.setDeadline(resp.getAcctValidation().getDeadline());
				acctValidationParam.setDestAcctBankAddressCode(resp.getAcctValidation().getDestAcctBankAddressCode());
				acctValidationParam.setDestAcctBankBranchCode(resp.getAcctValidation().getDestAcctBankBranchCode());
				acctValidationParam.setDestAcctNo(resp.getAcctValidation().getDestAcctNo());
				acctValidationParam.setDestAcctName(resp.getAcctValidation().getDestAcctName());
				acctValidationParam.setType(resp.getAcctValidation().getType());
				BigDecimal payAmount = NumberUtils.centToYuan(resp.getAcctValidation().getPayAmount());
				acctValidationParam.setPayAmount(payAmount);
				acctValidationParam.setMemo(resp.getAcctValidation().getMemo());
				provideRespDto.setAcctValidation(JSON.toJSONString(acctValidationParam));
			}
		}
		return ResponseDto.successResp(provideRespDto);
	}
}
