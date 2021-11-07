package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.merchant.manager.dto.ComResultDispose;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordResetReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordSmsCodesReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.AcctPasswordsReq;
import com.sunyard.woopay.service.merchant.manager.dto.openAccount.SettleAcctsValidateReq;
import com.sunyard.woopay.service.merchant.manager.service.OpenAccountService;
import com.unionpay.upyzt.model.AcctPassword;
import com.unionpay.upyzt.resp.AcctPasswordResp;
import com.unionpay.upyzt.resp.MediaResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OpenAccountServiceImpl implements OpenAccountService {

	@Override
	public ResponseDto<AcctPasswordResp> acctPasswords(AcctPasswordsReq req) {
		log.info("修改交易授权码请求体【{}】", JSONObject.toJSON(req));
		try {
			AcctPasswordResp res = AcctPassword.update(BeanUtils.toMap(req));
			log.info("修改交易授权码响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-修改交易授权码接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<AcctPasswordResp> acctPasswordSmsCodes(AcctPasswordSmsCodesReq req) {
		log.info("交易授权码重置-获取短信验证码请求体【{}】", JSONObject.toJSON(req));
		try {
			AcctPasswordResp res = AcctPassword.smsCode(BeanUtils.toMap(req));
			log.info("交易授权码重置-获取短信验证码响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-交易授权码重置-获取短信验证码接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}

	@Override
	public ResponseDto<AcctPasswordResp> acctPasswordReset(AcctPasswordResetReq req) {
		log.info("重置交易授权码请求体【{}】", JSONObject.toJSON(req));
		try {
			AcctPasswordResp res = AcctPassword.reset(BeanUtils.toMap(req));
			log.info("重置交易授权码响应体【{}】",JSONObject.toJSON(res));
			return ComResultDispose.res(BeanUtils.toMap(res));
		} catch (Exception e) {
			log.error("调用云直通-重置交易授权码接口，执行异常失败！！！", e);
			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
		}
	}



	@Override
	public ResponseDto<MediaResp> settleAcctsValidate(SettleAcctsValidateReq req) {
//		log.info(" 打款金额验证请求体【{}】", JSONObject.toJSON(req));
//		try {
//			MediaResp res = Media.uploadImage(BeanUtils.toMap(req));
//			log.info(" 打款金额验证响应体【{}】",JSONObject.toJSON(res));
//			return ComResultDispose.res(BeanUtils.toMap(res));
//		} catch (Exception e) {
//			log.error("调用云直通- 打款金额验证接口，执行异常失败！！！", e);
//			return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用",null,null,null);
//		}
		return null;
	}
}
