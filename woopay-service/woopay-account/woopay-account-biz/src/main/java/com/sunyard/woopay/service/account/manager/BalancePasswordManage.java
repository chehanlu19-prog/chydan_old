package com.sunyard.woopay.service.account.manager;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.service.account.dto.issue.open.BalanceResetPwdIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.BalanceSmsCodeIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.open.BalanceSmsCodeIssueRespDto;
import com.sunyard.woopay.service.account.dto.issue.open.BalanceUpdatePwdIssueReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceResetPwdProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceUpdatePwdProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceResetPwdProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceSmsCodeProvideRespDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res.BalanceUpdatePwdProvideRespDto;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.enums.AcctAuthError;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @program: woopay
 * @description: 电子账簿交易授权码管理
 * @date 2021-05-25 11:13:09
 * @Version 1.0
 */
@Slf4j
@Service
public class BalancePasswordManage {

	@Autowired
	private OutAccountSystemApi outAccountSystemApi;

	@Autowired
	private VBalanceAcctInfoService vBalanceAcctInfoService;

	/**
	 * 短信验证码
	 * @param issueReqDto
	 * @return
	 */
	public ResponseDto resetPwdSmsCode(BalanceSmsCodeIssueReqDto issueReqDto){
		log.info("校验用户电子账簿");
        VBalanceAcctInfo vBalanceAcctInfo = verifyBalance(issueReqDto.getBizUserId(), issueReqDto.getBalanceAcctId());
		try {
			log.info("调用电子账簿交易授权码重置-获取短信验证码接口");
			BalanceSmsCodeProvideReqDto provideReqDto = new BalanceSmsCodeProvideReqDto();
			provideReqDto.setBizUserId(issueReqDto.getBizUserId());
			provideReqDto.setBalanceAcctId(vBalanceAcctInfo.getRefBalanceAcctId());
			log.info("请求参数：{}", JSONObject.toJSON(provideReqDto));

			ResponseDto responseDto = outAccountSystemApi.resetPwdSmsCode(provideReqDto, SecurityConstants.FROM_IN);
			log.info("响应结果：{}", JSONObject.toJSON(responseDto));
			return buildResponse(responseDto, issueReqDto);
		} catch (Exception e) {
			log.error("调用电子账簿交易授权码重置-获取短信验证码接口，失败", e);
			throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
		}
	}
	private ResponseDto buildResponse(ResponseDto result, BalanceSmsCodeIssueReqDto issueReqDto) {
		ResponseDto responseDto = new ResponseDto();
		responseDto.setCode(result.getCode());
		responseDto.setMsg(result.getMsg());
		responseDto.setSubCode(result.getSubCode());
		responseDto.setSubMsg(result.getSubMsg());
		if(StringUtils.equals(result.getCode(), RespCode.SUCCESS.code())){
			// 解析结果
			BalanceSmsCodeProvideRespDto provideRespDto = ConvertUtils
					.convertData(result.getBizContent(), BalanceSmsCodeProvideRespDto.class);
			BalanceSmsCodeIssueRespDto issueRespDto = new BalanceSmsCodeIssueRespDto();
			BeanUtils.copyProperties(provideRespDto, issueRespDto);
			issueRespDto.setBalanceAcctId(issueReqDto.getBalanceAcctId());
			responseDto.setBizContent(issueRespDto);
		}
		return responseDto;
	}

	/**
	 * 重置密码
	 * @param issueReqDto
	 * @return
	 */
	public ResponseDto resetPassword(BalanceResetPwdIssueReqDto issueReqDto){
		log.info("校验用户电子账簿");
		VBalanceAcctInfo vBalanceAcctInfo = verifyBalance(issueReqDto.getBizUserId(), issueReqDto.getBalanceAcctId());
		try {
			log.info("调用电子账簿交易授权码重置接口");
			BalanceResetPwdProvideReqDto provideReqDto = new BalanceResetPwdProvideReqDto();
			provideReqDto.setBizUserId(issueReqDto.getBizUserId());
			provideReqDto.setBalanceAcctId(vBalanceAcctInfo.getRefBalanceAcctId());
			provideReqDto.setSmsCode(issueReqDto.getSmsCode());
			provideReqDto.setNewPassword(issueReqDto.getNewPassword());
			log.info("请求参数：{}", JSONObject.toJSON(provideReqDto));
			ResponseDto responseDto = outAccountSystemApi.resetPassword(provideReqDto, SecurityConstants.FROM_IN);
			log.info("响应结果：{}", JSONObject.toJSON(responseDto));
			return buildResponse(responseDto, issueReqDto, vBalanceAcctInfo);

		} catch (Exception e) {
			log.error("调用电子账簿交易授权码重置接口，失败", e);
			throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
		}
	}

	private ResponseDto buildResponse(ResponseDto result, BalanceResetPwdIssueReqDto issueReqDto, VBalanceAcctInfo vBalanceAcctInfo) {
		ResponseDto responseDto = new ResponseDto();
		responseDto.setCode(result.getCode());
		responseDto.setMsg(result.getMsg());
		responseDto.setSubCode(result.getSubCode());
		responseDto.setSubMsg(result.getSubMsg());
		if(StringUtils.equals(result.getCode(), RespCode.SUCCESS.code())){
			// 更新电子账簿密码
			vBalanceAcctInfo.setPassword(issueReqDto.getNewPassword());
			vBalanceAcctInfoService.updateById(vBalanceAcctInfo);
			// 返回响应
			BalanceResetPwdProvideRespDto provideRespDto = ConvertUtils
					.convertData(result.getBizContent(), BalanceResetPwdProvideRespDto.class);
			BalanceSmsCodeIssueRespDto issueRespDto = new BalanceSmsCodeIssueRespDto();
			BeanUtils.copyProperties(provideRespDto, issueRespDto);
			issueRespDto.setBalanceAcctId(issueReqDto.getBalanceAcctId());
			responseDto.setBizContent(issueRespDto);
		}
		return responseDto;
	}

	/**
	 * 修改密码
	 * @param issueReqDto
	 * @return
	 */
	public ResponseDto updatePassword(BalanceUpdatePwdIssueReqDto issueReqDto){
		log.info("校验用户电子账簿");
		VBalanceAcctInfo vBalanceAcctInfo =verifyBalance(issueReqDto.getBizUserId(), issueReqDto.getBalanceAcctId());
		log.info("校验用户电子账簿原密码是否正确");
		if(!StringUtils.equals(issueReqDto.getOriginalPassword(), vBalanceAcctInfo.getPassword())){
			log.error("电子账簿修改交易授权码，原密码不正确 【{}】", issueReqDto.getBalanceAcctId());
			throw new AccountException(AcctAuthError.BALANCE_PASSWORD_ERROR);
		}
		try {
			log.info("调用电子账簿交易授权码修改接口");
			BalanceUpdatePwdProvideReqDto provideReqDto = new BalanceUpdatePwdProvideReqDto();
			provideReqDto.setBizUserId(issueReqDto.getBizUserId());
			provideReqDto.setBalanceAcctId(vBalanceAcctInfo.getRefBalanceAcctId());
			provideReqDto.setOriginalPassword(issueReqDto.getOriginalPassword());
			provideReqDto.setNewPassword(issueReqDto.getNewPassword());

			log.info("请求参数：{}", JSONObject.toJSON(provideReqDto));
			ResponseDto responseDto = outAccountSystemApi.updatePassword(provideReqDto, SecurityConstants.FROM_IN);
			log.info("响应结果：{}", JSONObject.toJSON(responseDto));
			return buildResponse(responseDto, issueReqDto, vBalanceAcctInfo);
		} catch (Exception e) {
			log.error("调用提现创建接口，失败", e);
			throw new AccountException(AcctBusinessError.REQUEST_ACCT_NET_ERROR);
		}
	}

	private ResponseDto buildResponse(ResponseDto result, BalanceUpdatePwdIssueReqDto issueReqDto, VBalanceAcctInfo vBalanceAcctInfo) {
		ResponseDto responseDto = new ResponseDto();
		responseDto.setCode(result.getCode());
		responseDto.setMsg(result.getMsg());
		responseDto.setSubCode(result.getSubCode());
		responseDto.setSubMsg(result.getSubMsg());
		if(StringUtils.equals(result.getCode(), RespCode.SUCCESS.code())){
			// 更新电子账簿密码
			vBalanceAcctInfo.setPassword(issueReqDto.getNewPassword());
			vBalanceAcctInfoService.updateById(vBalanceAcctInfo);
			// 返回响应
			BalanceUpdatePwdProvideRespDto provideRespDto = ConvertUtils
					.convertData(result.getBizContent(), BalanceUpdatePwdProvideRespDto.class);
			BalanceSmsCodeIssueRespDto issueRespDto = new BalanceSmsCodeIssueRespDto();
			BeanUtils.copyProperties(provideRespDto, issueRespDto);
			issueRespDto.setBalanceAcctId(issueReqDto.getBalanceAcctId());
			responseDto.setBizContent(issueRespDto);
		}
		return responseDto;
	}

	/**
	 * 查询校验用户电子账簿
	 * @param bizUserId
	 * @param balanceId
	 * @return
	 */
	private VBalanceAcctInfo verifyBalance(String bizUserId, String balanceId){
		VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
				Wrappers.lambdaQuery(VBalanceAcctInfo.class)
						.eq(VBalanceAcctInfo::getSubBalanceAcctId, balanceId)
						.eq(VBalanceAcctInfo::getBizUserId, bizUserId));
		if(null == vBalanceAcctInfo){
			// 用户电子账簿不存在
			throw new AccountException(AcctAuthError.BALANCE_NOT_EXIST);
		}
		return vBalanceAcctInfo;
	}

}
