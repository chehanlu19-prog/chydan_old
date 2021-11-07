package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.credit.dto.ResetBalancePwdReqDto;
import com.sunyard.woopay.credit.dto.ResetPwdSmsCodeReqDto;
import com.sunyard.woopay.credit.dto.UpdateBalancePwdReqDto;
import com.sunyard.woopay.credit.dto.res.ResetBalancePwdRespDto;
import com.sunyard.woopay.credit.dto.res.ResetPwdSmsCodeRespDto;
import com.sunyard.woopay.credit.dto.res.UpdateBalancePwdRespDto;
import com.sunyard.woopay.service.account.api.feign.ApplicationApi;
import com.sunyard.woopay.service.account.dto.issue.open.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author daoq.c
 * @date 2021-03-18 20:21:53
 */
@Slf4j
@Service
@AllArgsConstructor
public class BalancePwdManager {

	@Autowired
	private ApplicationApi applicationApi;

	/**
	 * 交易授权码重置-获取短信验证码
	 * @param resetPwdSmsCodeReqDto
	 * @return
	 */
	public ResponseDto resetPwdSmsCode(ResetPwdSmsCodeReqDto resetPwdSmsCodeReqDto) {
		try {
			// 请求参数
			BalanceSmsCodeIssueReqDto issueReqDto = new BalanceSmsCodeIssueReqDto();
			issueReqDto.setBizUserId(resetPwdSmsCodeReqDto.getBizUserId());
			issueReqDto.setBalanceAcctId(resetPwdSmsCodeReqDto.getBalanceAcctId());
			// 调用接口
			ResponseDto result = applicationApi.resetPwdSmsCode(issueReqDto);
			log.info("交易授权码重置-获取短信验证码，响应：{}", JSONObject.toJSON(result));
			if(!result.isSuccess() || result.getBizContent()==null){
				return ResponseDto.failureResp(result.getSubCode(), result.getSubMsg());
			}
			// 解析数据
			BalanceSmsCodeIssueRespDto issueRespDto = ConvertUtils
					.convertData(result.getBizContent(), BalanceSmsCodeIssueRespDto.class);
			ResetPwdSmsCodeRespDto resetPwdSmsCodeRespDto = new ResetPwdSmsCodeRespDto();
			resetPwdSmsCodeRespDto.setBizUserId(issueRespDto.getBizUserId());
			resetPwdSmsCodeRespDto.setBalanceAcctId(issueRespDto.getBalanceAcctId());
			resetPwdSmsCodeRespDto.setStatus(issueRespDto.getStatus());
			return ResponseDto.successResp(resetPwdSmsCodeRespDto);
		} catch (Exception e) {
			log.error("交易授权码重置-获取短信验证码，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}

	/**
	 * 电子账簿交易授权码重置
	 * @param resetBalancePwdReqDto
	 * @return
	 */
	public ResponseDto resetPassword(ResetBalancePwdReqDto resetBalancePwdReqDto) {
		try {
			// 请求参数
			BalanceResetPwdIssueReqDto issueReqDto = new BalanceResetPwdIssueReqDto();
			issueReqDto.setBizUserId(resetBalancePwdReqDto.getBizUserId());
			issueReqDto.setBalanceAcctId(resetBalancePwdReqDto.getBalanceAcctId());
			issueReqDto.setSmsCode(resetBalancePwdReqDto.getSmsCode());
			issueReqDto.setNewPassword(resetBalancePwdReqDto.getNewPassword());
			// 调用接口
			ResponseDto result = applicationApi.resetPassword(issueReqDto);
			log.info("交易授权码重置-获取短信验证码，响应：{}", JSONObject.toJSON(result));
			if(!result.isSuccess() || result.getBizContent()==null){
				return ResponseDto.failureResp(result.getSubCode(), result.getSubMsg());
			}
			// 解析数据
			BalanceResetPwdIssueRespDto issueRespDto = ConvertUtils
					.convertData(result.getBizContent(), BalanceResetPwdIssueRespDto.class);
			ResetBalancePwdRespDto resetBalancePwdRespDto = new ResetBalancePwdRespDto();
			resetBalancePwdRespDto.setBizUserId(issueRespDto.getBizUserId());
			resetBalancePwdRespDto.setBalanceAcctId(issueRespDto.getBalanceAcctId());
			resetBalancePwdRespDto.setStatus(issueRespDto.getStatus());
			return ResponseDto.successResp(resetBalancePwdRespDto);
		} catch (Exception e) {
			log.error("交易授权码重置-获取短信验证码，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 电子账簿交易授权码修改
	 * @param updateBalancePwdReqDto
	 * @return
	 */
	public ResponseDto updatePassword(UpdateBalancePwdReqDto updateBalancePwdReqDto) {
		try {
			// 请求参数
			BalanceUpdatePwdIssueReqDto issueReqDto = new BalanceUpdatePwdIssueReqDto();
			issueReqDto.setBizUserId(updateBalancePwdReqDto.getBizUserId());
			issueReqDto.setBalanceAcctId(updateBalancePwdReqDto.getBalanceAcctId());
			issueReqDto.setOriginalPassword(updateBalancePwdReqDto.getOriginalPassword());
			issueReqDto.setNewPassword(updateBalancePwdReqDto.getNewPassword());
			// 调用接口
			ResponseDto result = applicationApi.updatePassword(issueReqDto);
			log.info("电子账簿交易授权码修改，响应：{}", JSONObject.toJSON(result));
			if(!result.isSuccess() || result.getBizContent()==null){
				return ResponseDto.failureResp(result.getSubCode(), result.getSubMsg());
			}
			// 解析数据
			BalanceUpdatePwdIssueRespDto issueRespDto = ConvertUtils
					.convertData(result.getBizContent(), BalanceUpdatePwdIssueRespDto.class);
			UpdateBalancePwdRespDto updateBalancePwdRespDto = new UpdateBalancePwdRespDto();
			updateBalancePwdRespDto.setBizUserId(issueRespDto.getBizUserId());
			updateBalancePwdRespDto.setBalanceAcctId(issueRespDto.getBalanceAcctId());
			updateBalancePwdRespDto.setStatus(issueRespDto.getStatus());
			return ResponseDto.successResp(updateBalancePwdRespDto);
		} catch (Exception e) {
			log.error("电子账簿交易授权码修改，发送请求失败！！！", e);
			return ResponseDto.failureResp(RespCode.FAIL.value(),e.getMessage());
		}
	}
}
