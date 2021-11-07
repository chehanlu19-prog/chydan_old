package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.UserApplyEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.CusApplyQueryProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.res.CusSmsCodeProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.CusApplicationService;
import com.unionpay.upyzt.Upyzt;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.CusApplication;
import com.unionpay.upyzt.resp.CusApplicationResp;
import com.unionpay.upyzt.resp.CusApplicationSmsCodeResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 个人用户进件
 * Created by Administrator on 2021/3/26 0026.
 */
@Slf4j
@Service
public class CusApplicationServiceImpl implements CusApplicationService {

	@Override
	public ResponseDto cusApplications(CusApplyProvideReqDto req) {
		// 组装数据
		Map<String, Object> params = buildReqParams(req);
		log.info("个人用户进件请求体【{}】", JSONObject.toJSON(req));

		CusApplicationResp res = null;
		try {

			// 调用接口发起
			res = CusApplication.create(params);
			log.info("个人用户进件响应体【{}】", JSONObject.toJSON(res));

		} catch (UpyztException e) {
			log.error("调用云直通-个人用户进件接口，数据处理失败！！！", e);
			log.error(e.toString());
			return ResponseDto.failureResp(e.getCode(), e.toString());
		} catch (Exception e) {
			log.error("调用云直通-个人用户进件接口，发送请求失败！！！", e);
			return new ResponseDto(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}

		// 封装返回
		return buildRespData(res);
	}

	@Override
	public ResponseDto<CusApplyQueryProvideRespDto> cusApplicationsQuery(CusApplyQueryProvideReqDto req) {
		log.info("个人用户进件查询请求体【{}】", JSONObject.toJSON(req));
		try {
			String cusApplicationId = req.getBackApplyId();
			String outRequestNo = req.getApplyId();
			// 调用接口发起
			CusApplicationResp res = null;
			if(!StringUtils.isEmpty(cusApplicationId)){
				res = CusApplication.retrieveById(cusApplicationId);
			}else {
				res = CusApplication.retrieveByOutRequestNo(outRequestNo);
			}
			log.info("个人用户进件查询响应体【{}】", JSONObject.toJSON(res));

			// 封装返回
			return buildRespData(res);

		} catch (UpyztException e) {
			log.error("调用云直通-个人用户进件查询接口，数据处理失败！！！", e);
			log.error(e.getCode());
			log.error(e.getField());
			log.error(e.getIssue());
			log.error(e.toString());
			log.error(e.getMessage());
			log.error(e.getLocalizedMessage());
			String failReason = e.getIssue() != null ? "，"+e.getIssue() : "";
			return ResponseDto.failureResp(e.getCode(), e.getMessage()+failReason);
		} catch (Exception e) {
			log.error("调用云直通-个人用户进件查询接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
	}


	/**
	 * 组装返回数据
	 * @param cusApplicationResp
	 * @return
	 */
	private ResponseDto<CusApplyQueryProvideRespDto> buildRespData(CusApplicationResp cusApplicationResp) {
		CusApplyQueryProvideRespDto provideRespDto = BeanUtils.copyProperties(cusApplicationResp, CusApplyQueryProvideRespDto.class);

		provideRespDto.setApplyId(cusApplicationResp.getOutRequestNo());
		provideRespDto.setBackApplyId(cusApplicationResp.getCusApplicationId());
		provideRespDto.setMetadata(JSONObject.toJSONString(cusApplicationResp.getMetadata()));

		if (StringUtils.equals(cusApplicationResp.getApplicationStatus(), "succeeded")) {
			// 成功
			provideRespDto.setRefSysUserId(cusApplicationResp.getCusId());
			provideRespDto.setRefBalanceAcctId(cusApplicationResp.getBalanceAcctId());
			provideRespDto.setRefBalanceAcctNo(cusApplicationResp.getRelAcctNo());
			provideRespDto.setSettleAcctId(cusApplicationResp.getSettleAcctId());
			provideRespDto.setApplyStatus(UserApplyEnum.APPLY_SUCCESS.getCode());

		} else if (StringUtils.equals(cusApplicationResp.getApplicationStatus(), "failed")) {
			// 失败
			provideRespDto.setFailedReason(JSONObject.toJSONString(cusApplicationResp.getFailureMsgs()));
			provideRespDto.setApplyStatus(UserApplyEnum.APPLY_FAIL.getCode());

		} else {
			// 处理中
			provideRespDto.setApplyStatus(UserApplyEnum.APPLY_EXECUTE.getCode());
		}
		return ResponseDto.successResp(provideRespDto);
	}

	/**
	 * 组装请求参数
	 *
	 * @param req
	 * @return
	 */
	private Map<String, Object> buildReqParams(CusApplyProvideReqDto req){

		Map<String, Object> params = new HashMap<>();
		try {
			// 身份证信息
			Map<String, Object> idCard = new HashMap<>();
			idCard.put("copy", req.getIdCardInfo().getCopy());
			idCard.put("national", req.getIdCardInfo().getNational());
			idCard.put("number", Upyzt.encryptField(req.getIdCardInfo().getNumber()));
			idCard.put("name", Upyzt.encryptField(req.getIdCardInfo().getName()));
			idCard.put("valid_time", req.getIdCardInfo().getValidTime());

			// 绑定账户信息
			Map<String, Object> settleAcct = new HashMap<>();
			settleAcct.put("bank_code", req.getSettleAcctInfo().getBankCode());
			settleAcct.put("name", Upyzt.encryptField(req.getSettleAcctInfo().getName()));
			settleAcct.put("bank_address_code", req.getSettleAcctInfo().getBankAddressCode());
			settleAcct.put("bank_branch_code", req.getSettleAcctInfo().getBankBranchCode());
			settleAcct.put("bank_acct_no", Upyzt.encryptField(req.getSettleAcctInfo().getBankAcctNo()));

			params.put("out_request_no", req.getApplyId());
			params.put("id_card", idCard);
			params.put("mobile_number", Upyzt.encryptField(req.getMobileNumber()));
			params.put("settle_acct", settleAcct);
			params.put("sms_code", req.getSmsCode());
			params.put("password", Upyzt.encryptField(req.getPassword()));
			params.put("metadata", req.getMetadata());

		} catch (Exception e){
			log.error("组装个人用户进件请求参数，处理异常错误", e);
			throw new ParamValidateMissException("request params error", "个人用户进件请求参数组装失败");
		}

		return params;
	}


	@Override
	public ResponseDto cusApplySmsCode(CusSmsCodeProvideReqDto cusSmsCodeProvideReqDto) {
		log.info("个人手机号验证，请求体【{}】", JSONObject.toJSON(cusSmsCodeProvideReqDto));
		try {
			Map<String, Object> params = new HashMap<>();
			params.put("mobile_number", cusSmsCodeProvideReqDto.getMobileNumber());

			// 调用接口发起
			CusApplicationSmsCodeResp resp = CusApplication.sendSmsCode(params);
			log.info("个人手机号验证，响应体【{}】", JSONObject.toJSON(resp));
			// 封装返回
			return buildRespData(resp);
		} catch (UpyztException e) {
			log.error("调用云直通-个人手机号验证接口，数据处理失败！！！", e);
			log.error(e.getCode());
			log.error(e.getField());
			log.error(e.getIssue());
			log.error(e.toString());
			log.error(e.getMessage());
			log.error(e.getLocalizedMessage());
			String failReason = e.getIssue() != null ? "，"+e.getIssue() : "";
			return ResponseDto.failureResp(e.getCode(), e.getMessage()+failReason);
		} catch (Exception e) {
			log.error("调用云直通-个人手机号验证接口，发送请求失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
		}
	}

	/**
	 * 组装返回数据
	 * @param cusApplicationSmsCodeResp
	 * @return
	 */
	private ResponseDto<CusSmsCodeProvideRespDto> buildRespData(CusApplicationSmsCodeResp cusApplicationSmsCodeResp) {
		CusSmsCodeProvideRespDto provideRespDto = BeanUtils.copyProperties(cusApplicationSmsCodeResp, CusSmsCodeProvideRespDto.class);
		provideRespDto.setMobileNumber(cusApplicationSmsCodeResp.getMobileNumber());
		return ResponseDto.successResp(provideRespDto);
	}
}


