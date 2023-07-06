/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */
package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.api.common.constant.enums.ChannelTypeEnum;
import com.kuye.chydan.api.common.constant.enums.MessageTransType;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.channel.dto.request.UserInfoQueryDto;
import com.kuye.chydan.service.channel.dto.response.UserInfoQuerResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventReqParam;
import com.kuye.chydan.service.message.dto.MessageSendNotifyRequestDto;
import com.kuye.chydan.service.order.dto.account.QueryAcctInfoReq;
import com.kuye.chydan.service.order.dto.req.account.*;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeValues;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.dto.req.AutoWithdrawReq;
import com.sunyard.woopay.service.core.dto.resp.AcctInfoRespDto;
import com.sunyard.woopay.service.core.manager.CoreInnerInvokeManager;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import com.sunyard.woopay.service.core.service.CoreAcqGalleryInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 账户信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AcctInfoMainServiceImpl implements AcctInfoMainService {


	@Autowired(required = false)
	private ChydanCpcnServiceFeign cpcnServiceFeign;

	@Autowired(required = false)
	private CoreAcqGalleryInfoService coreAcqGalleryInfoService;

	@Autowired(required = false)
	private ChydanMessageNotifyFeign messageNotifyFeign;

	@Autowired
	private CoreInnerInvokeManager coreInnerInvokeManager;

	@Autowired(required = false)
	private ChydanAcctFeign acctFeign;

	private final StringRedisTemplate stringRedisTemplate;

	@Autowired(required = false)
	private BankAcctBindInfoService bankAcctBindInfoService;

	/**
	 * 不可提现余额--默认值
	 */
	@Value("${nonWithd.defaultAmt}")
	private String defaultAmt;

	/**
	 * 更改不可提现余额--预警值
	 */
	@Value("${nonWithd.warnAmt}")
	private String warnAmt;

	@Override
	public Boolean insert(AcctInfoMain acctInfoMain) {
		acctInfoMain.setFreezeAmt(BigDecimal.ZERO);
		acctInfoMain.setTotalAmt(BigDecimal.ZERO);
		acctInfoMain.setUsableAmt(BigDecimal.ZERO);
		acctInfoMain.setOverQuota(BigDecimal.ZERO);
		acctInfoMain.setPendAmt(BigDecimal.ZERO);
		acctInfoMain.setStatus("I");
		acctInfoMain.setCurrency("CNY");
		acctInfoMain.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
		LocalDateTime currentTime = LocalDateTime.now();
		acctInfoMain.setCreatedTime(currentTime);
		acctInfoMain.setUpdatedTime(currentTime);
		acctInfoMain.setNonWithdrawAmt(new BigDecimal(defaultAmt));
		AcctInfoMainDto dto = new AcctInfoMainDto();
		BeanUtils.copyProperties(acctInfoMain, dto);
		dto.setUserId(acctInfoMain.getBlngSrcId());
		dto.setUserType(acctInfoMain.getBlngSrcTp());
		dto.setGalleryUserId(acctInfoMain.getOutUserId());
		//com.kuye.chydan.common.core.constant.R<AcctInfoMainDto> r = chydanAcctFeign.saveAcct(dto);

		SingleResponse r = acctFeign.saveAcct(dto, SecurityConstants.FROM_IN);
		if (r.isSuccess()) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public com.kuye.chydan.common.core.constant.Page<AcctInfoMainDto> pageInfo(Page page, AcctInfoMainBookDto acctInfoMainBookDto) {
		WoopayUser woopayUser = SecurityUtils.getUser();
		if (!StringUtils.equals(woopayUser.getOrganType(), OrganTypeEnum.PLATFORM.getType())) {
			acctInfoMainBookDto.setUserId(SecurityUtils.getUser().getOrganId());
		}
		QueryAcctInfoReq queryAcctInfoReq=new QueryAcctInfoReq();
		BeanUtils.copyProperties(acctInfoMainBookDto,queryAcctInfoReq);
		com.kuye.chydan.common.core.constant.Page page1=new com.kuye.chydan.common.core.constant.Page<>();
		page1.setSize(page.getSize());
		page1.setCurrent(page.getCurrent());
		page1.setTotal(page.getTotal());
		queryAcctInfoReq.setPage(page1);
		SingleResponse<com.kuye.chydan.common.core.constant.Page<AcctInfoMainDto>> resultList = acctFeign.pageAccts(queryAcctInfoReq,SecurityConstants.FROM_IN);
		com.kuye.chydan.common.core.constant.Page<AcctInfoMainDto> pageList = resultList.getData();
		return pageList;

	}


	@Override
	public R<AcctInfoMainDto> findOne(String blngSrcId, String blngSrcTp, String galleryId, String outUserId) {
		QueryAcctInfoReq queryAcctInfoReq=new QueryAcctInfoReq();
		queryAcctInfoReq.setUserId(blngSrcId);
		queryAcctInfoReq.setUserType(blngSrcTp);
		queryAcctInfoReq.setGalleryId(galleryId);
		queryAcctInfoReq.setGalleryUserId(outUserId);
		SingleResponse<AcctInfoMainDto> result=acctFeign.findOneAcct(queryAcctInfoReq,SecurityConstants.FROM_IN);
		if(result.isSuccess() && ObjectUtil.isNotNull(result.getData())){
			return R.ok(result.getData());
		}else{
			return R.failed();
		}
	}


	/**
	 * 外部账户余额信息查询
	 *
	 * @param outUserId
	 * @return
	 */
	@Override
	public R<AcctInfoRespDto> queryAcctBanlance(String outUserId) {
		UserInfoQueryDto userInfoQueryDto = new UserInfoQueryDto();
		userInfoQueryDto.setUserID(outUserId);
		AcctInfoRespDto acctInfoRespDto = null;
		try {
			com.kuye.chydan.common.core.constant.R<UserInfoQuerResDto> result = cpcnServiceFeign.userInfoQuery(userInfoQueryDto);
			if (result.isFail()) {
				throw new AccountException("req_channel_cpcn_error", result.getMsg());
			}
			acctInfoRespDto = BeanUtils.copyProperties(result.getData(), AcctInfoRespDto.class);
		} catch (Exception e) {
			log.error("请求渠道查询外部账户信息出现异常，异常信息：{}", e);
			return R.failed(e.getMessage());
		}
		return R.ok(acctInfoRespDto);
	}

	@Override
	public NewApiRespDto getDetailAcct() {
		QueryAcctInfoReq queryAcctInfoReq=new QueryAcctInfoReq();
		Page page = new Page();
		WoopayUser woopayUser = SecurityUtils.getUser();
		if (null == woopayUser) {
			queryAcctInfoReq.setUserType("P");
		} else {
			queryAcctInfoReq.setUserId(woopayUser.getOrganId());
			queryAcctInfoReq.setUserType(woopayUser.getOrganType());
		}
		//调核心接口查询有那些通道编号
		List<CoreAcqGalleryInfo> listGallery = coreAcqGalleryInfoService.selectGalleryInfos();

		SingleResponse<List<AcctInfoMainDto>> acctResult=acctFeign.listAccts(queryAcctInfoReq,SecurityConstants.FROM_IN);
		if(!acctResult.isSuccess()||acctResult.getData().size()==0){
			NewApiRespDto.success(NewResponseDto.successResp(new ArrayList<>()));
		}
		List<AcctInfoMainDto> list=acctResult.getData();
		for (int i = 0; i < list.size(); i++) {
			for (CoreAcqGalleryInfo coreAcqGalleryInfo : listGallery) {
				if (coreAcqGalleryInfo.getGalleryId().equals(list.get(i).getGalleryId())) {
					list.get(i).setGalleryName(coreAcqGalleryInfo.getGalleryName());
				}
			}
			queryAcctInfoReq.setAcctNo(list.get(i).getAcctNo());
			SingleResponse<List<AcctInfoBookDto>> result=acctFeign.listBooks(queryAcctInfoReq,SecurityConstants.FROM_IN);
			List<AcctInfoBookDto> bookList = result.getData();
			list.get(i).setBooks(bookList);
		}
		return NewApiRespDto.success(NewResponseDto.successResp(list));
	}

	@Override
	public Rresult nonWithdraw(AcctInfoMainDto acctInfoMain) {
		log.info("商户更改不可提现余额：", acctInfoMain.getWithdrawLimitAmt());
		if (StringUtils.isEmpty(acctInfoMain.getAcctNo())) {
			return Rresult.failed("FAIL", "账户号不能为空");
		}
		//获取操作人信息
		WoopayUser woopayUser = SecurityUtils.getUser();
		//查询账户信息
		SingleResponse<AcctInfoMainDto> info = acctFeign.getByAcctNo(acctInfoMain.getAcctNo(),SecurityConstants.FROM_IN);
		if(info.getData()==null){
			return Rresult.failed("FAIL", "账户不存在");
		}
		AcctInfoMainDto acctInfoMainDto=info.getData();
		//更改的不可提现余额值
		BigDecimal actionAmt = acctInfoMain.getWithdrawLimitAmt();
		//原本的不可提现余额值
		BigDecimal actionAmtOld = acctInfoMainDto.getWithdrawLimitAmt();
		acctInfoMainDto.setWithdrawLimitAmt(actionAmt);
		SingleResponse result = acctFeign.updateAcct(acctInfoMainDto,SecurityConstants.FROM_IN);
		if (result.isSuccess()) {
			//查询商户信息
			com.sunyard.woopay.common.core.util.R<CoreOrganInfo> r = coreInnerInvokeManager.queryOrgInfoByCondition(new OrganInfoQueryDto(acctInfoMainDto.getUserType(), acctInfoMainDto.getUserId()));
			log.info("查询商户信息出参{}", r.getData());
			CoreOrganInfo coreOrganInfo = r.getData();
			if (actionAmt.compareTo(actionAmtOld) == -1) {
				//调低的时候/调整到某一风险值，配置保存后，邮件预警，通知到相关责任人。
				log.info("调低的时候/调整到某一风险值，配置保存后，邮件预警，通知到相关责任人。");
				sendWarnNonWithd(actionAmtOld, coreOrganInfo, actionAmt, woopayUser.getUsername());
			}
			return Rresult.ok();
		} else {
			return Rresult.failed("FAIL", "修改失败");
		}
	}

	@Override
	public Rresult getByAcctNo(String acctNo) {
		SingleResponse<AcctInfoMainDto> response=acctFeign.getByAcctNo(acctNo,SecurityConstants.FROM_IN);
		return Rresult.ok(response.getData());
	}

	@Override
	public Rresult updateAcct(AcctInfoMainDto acctInfoMain) {
		SingleResponse response=acctFeign.updateAcct(acctInfoMain,SecurityConstants.FROM_IN);
		if(response.isSuccess()){
			return Rresult.ok(null,"修改账户信息成功");
		}else {
			return Rresult.failed("FAILED","修改账户信息失败");
		}
	}

	@Override
	public Rresult removeAcct(String acctNo) {
		SingleResponse response=acctFeign.removeAcct(acctNo,SecurityConstants.FROM_IN);
		if(response.isSuccess()){
			return Rresult.ok(null,"删除账户信息成功");
		}else {
			return Rresult.failed("FAILED","删除账户信息失败");
		}
	}

	@Override
	public NewApiRespDto autoWithdraw(AutoWithdrawReq req) {
		log.info("开启/关闭自动提现功能入参:{}",req);
		Rresult rresult=validateReq(req);
		if(rresult.isFail()){
			return NewApiRespDto.fail("FAIL",rresult.getMsg());
		}
		WoopayUser woopayUser= SecurityUtils.getUser();
		//校验验证码
		//存放验证码的key
		String redisKey="phone:smsCode:auto:";
		String flag=stringRedisTemplate.opsForValue().get(redisKey+woopayUser.getPhone());
		if(StringUtils.isEmpty(flag)){
			log.info("验证码过期！请重新提现");
			return NewApiRespDto.fail("FAIL","验证码过期！请重新获取验证码");
		}
		if(!flag.equals(req.getSmsCode())){
			return NewApiRespDto.fail("FAIL","验证码错误！请输入正确验证码");
		}
		stringRedisTemplate.delete(redisKey+woopayUser.getPhone());
		//校验信息源
		// 管理控制台需要校验登录用户信息与操作人是否一致
		if (!StringUtils.equals(woopayUser.getOrganId(), req.getOrganId())) {
			return NewApiRespDto.fail(OrderPayDealError.USER_NO_AUTH.getCode(),OrderPayDealError.USER_NO_AUTH.getMsg());
		}
		com.sunyard.woopay.common.core.util.R<CoreOrganInfo> r = coreInnerInvokeManager.queryOrgInfoByCondition(OrganInfoQueryDto.build(req.getOrganType(), req.getOrganId()));
		if (r.isFail() || r.getData() == null) {
			log.info("查询机构信息异常:",r.getMsg());
			return NewApiRespDto.fail(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
		}
		log.info("查询机构信息:{}",r.getData());
		BankAcctBindInfo bankAcctBindInfo = bankAcctBindInfoService.getById(req.getAutoBankCard());
		if (bankAcctBindInfo == null) {
			log.info("查询绑定银行卡信息异常:",r.getMsg());
			return NewApiRespDto.fail(SystemError.UNKNOWN_ERROR.getCode(),"银行卡信息错误");
		}
		log.info("查询绑定银行卡信息:{}",bankAcctBindInfo);
		SingleResponse<AcctInfoMainDto> resp = acctFeign.getByAcctNo(req.getAcctNo(), SecurityConstants.FROM_IN);
		if (!resp.isSuccess() || resp.getData() == null) {
			log.info("调用账户中心服务查询账户信息异常:",resp.getErrMessage());
			return NewApiRespDto.fail(SystemError.UNKNOWN_ERROR.getCode(), resp.getErrMessage());
		}
		AcctInfoMainDto acctInfoMainDto = resp.getData();
		log.info("调用账户中心服务查询账户信息异常{}:",acctInfoMainDto);
		acctInfoMainDto.setAutoBankCard(req.getAutoBankCard());
		acctInfoMainDto.setAutoWithdraw(req.getAutoWithdraw());
		SingleResponse<AcctInfoMainDto> updResp = acctFeign.updateAcct(acctInfoMainDto, SecurityConstants.FROM_IN);
		if (!resp.isSuccess() || resp.getData() == null) {
			log.info("调用账户中心服务修改账户信息异常:",resp.getErrMessage());
			return NewApiRespDto.fail(SystemError.UNKNOWN_ERROR.getCode(), resp.getErrMessage());
		}
		return NewApiRespDto.success();
	}

	private Rresult sendWarnNonWithd(BigDecimal oldAmt, CoreOrganInfo coreOrganInfo, BigDecimal actionAmt, String actionName) {
		//原设定的不可提现值
		String oriNonWithdrawAmt = String.valueOf(oldAmt);
		//封装参数,准备发送邮件

		//封装消息参数
		MessageSendNotifyRequestDto messageNotifyRequestDto = new MessageSendNotifyRequestDto();
		JSONObject requestJson = new JSONObject();
		EventReqParam eventReqParam = new EventReqParam();

		requestJson.put("oriAmt", oriNonWithdrawAmt);
		requestJson.put("newAmt", String.valueOf(actionAmt));
		requestJson.put("merchantName", coreOrganInfo.getName());
		requestJson.put("operatorName", actionName);
		eventReqParam.setTemplateParam(requestJson);

		messageNotifyRequestDto.setRouteMeth(ChannelTypeEnum.FEI_SHU_ROBOT.getCode());
		messageNotifyRequestDto.setTransType(MessageTransType.WITHDRAW_LIMIT_AMT_CHANGE.getCode());
		messageNotifyRequestDto.setReceiveType(OrganTypeEnum.PLATFORM.getType());
//		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventReqParam);
		//发送消息
		messageNotifyFeign.sendMessage(messageNotifyRequestDto, SecurityConstants.FROM_IN);

		return Rresult.ok();
	}

	private Rresult validateReq(AutoWithdrawReq req) {
		if(StringUtils.isEmpty(req.getAutoBankCard())){
			return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(),"请选择银行卡");
		}
		if(StringUtils.isEmpty(req.getSmsCode())){
			return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(),"请填写验证码");
		}
		return Rresult.ok();
	}
}