package com.sunyard.woopay.service.merchant.manager.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceResetPwdProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceUpdatePwdProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceResetPwdProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceSmsCodeProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceUpdatePwdProvideRespDto;
import com.sunyard.woopay.service.merchant.manager.service.BalancePasswordService;
import com.unionpay.upyzt.Upyzt;
import com.unionpay.upyzt.exception.UpyztException;
import com.unionpay.upyzt.model.AcctPassword;
import com.unionpay.upyzt.resp.AcctPasswordResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author daoq.c
 * @version 1.0
 * @Description: 电子账簿交易授权码
 */
@Slf4j
@Service("balancePasswordService")
public class BalancePasswordServiceImpl implements BalancePasswordService {

    @Override
    public ResponseDto resetPwdSmsCode(BalanceSmsCodeProvideReqDto reqDto) {
        log.info("交易授权码重置-获取短信验证码请求体【{}】", JSONObject.toJSON(reqDto));
        try {
            // 组建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("balance_acct_id", reqDto.getBalanceAcctId());
            // 调用接口
            AcctPasswordResp res = AcctPassword.smsCode(params);
            log.info("交易授权码重置-获取短信验证码响应体【{}】",JSONObject.toJSON(res));
            // 响应处理
            BalanceSmsCodeProvideRespDto pwdProvideRespDto = new BalanceSmsCodeProvideRespDto();
            pwdProvideRespDto.setBalanceAcctId(res.getBalanceAcctId());
            pwdProvideRespDto.setBizUserId(reqDto.getBizUserId());
            pwdProvideRespDto.setStatus("S");
            return ResponseDto.successResp(pwdProvideRespDto);

        } catch (UpyztException e) {
            log.error("调用云直通-交易授权码重置-获取短信验证码接口，执行异常失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());
        } catch (Exception e) {
            log.error("调用云直通-交易授权码重置-获取短信验证码接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
    }

    @Override
    public ResponseDto resetPassword(BalanceResetPwdProvideReqDto reqDto) {
        log.info("重置交易授权码请求体【{}】", JSONObject.toJSON(reqDto));
        try {
            // 组建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("balance_acct_id", reqDto.getBalanceAcctId());
            params.put("sms_code", reqDto.getSmsCode());
            params.put("new_password", Upyzt.encryptField(reqDto.getNewPassword()));
            // 调用接口
            AcctPasswordResp res = AcctPassword.reset(params);
            log.info("重置交易授权码响应体【{}】",JSONObject.toJSON(res));
            // 响应处理
            BalanceResetPwdProvideRespDto pwdProvideRespDto = new BalanceResetPwdProvideRespDto();
            pwdProvideRespDto.setBalanceAcctId(res.getBalanceAcctId());
            pwdProvideRespDto.setBizUserId(reqDto.getBizUserId());
            pwdProvideRespDto.setStatus("S");
            return ResponseDto.successResp(pwdProvideRespDto);
        } catch (UpyztException e) {
            log.error("调用云直通-重置交易授权码接口，执行异常失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());
        } catch (Exception e) {
            log.error("调用云直通-重置交易授权码接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
    }

    @Override
    public ResponseDto updatePassword(BalanceUpdatePwdProvideReqDto reqDto) {
        log.info("修改交易授权码请求体【{}】", JSONObject.toJSON(reqDto));
        try {
            // 组建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("balance_acct_id", reqDto.getBalanceAcctId());
            params.put("original_password", Upyzt.encryptField(reqDto.getOriginalPassword()));
            params.put("new_password", Upyzt.encryptField(reqDto.getNewPassword()));
            // 调用接口
            AcctPasswordResp res = AcctPassword.update(params);
            log.info("修改交易授权码响应体【{}】",JSONObject.toJSON(res));
            // 响应处理
            BalanceUpdatePwdProvideRespDto pwdProvideRespDto = new BalanceUpdatePwdProvideRespDto();
            pwdProvideRespDto.setBalanceAcctId(res.getBalanceAcctId());
            pwdProvideRespDto.setBizUserId(reqDto.getBizUserId());
            pwdProvideRespDto.setStatus("S");
            return ResponseDto.successResp(pwdProvideRespDto);

        } catch (UpyztException e) {
            log.error("调用云直通-修改交易授权码接口，执行异常失败！！！", e);
            log.error(e.toString());
            return ResponseDto.failureResp(e.getCode(), e.toString());
        } catch (Exception e) {
            log.error("调用云直通-修改交易授权码接口，发送请求失败！！！", e);
            return new ResponseDto<>(RespCode.UNKNOWN_ERROR.value(), "服务不可用", null, null, null);
        }
    }
}
