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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.channel.dto.request.AcctInfoRespDto;
import com.kuye.chydan.service.channel.dto.request.UserInfoQueryDto;
import com.kuye.chydan.service.channel.dto.response.UserInfoQuerResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.message.api.feign.ChydanMessageNotifyFeign;
import com.kuye.chydan.service.message.dto.EventParam;
import com.kuye.chydan.service.message.dto.MessageNotifyRequestDto;
import com.kuye.chydan.service.order.dto.account.QueryAcctInfoReq;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoBookDto;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainBookDto;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.manager.CoreInnerInvokeManager;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import com.sunyard.woopay.service.core.service.CoreAcqGalleryInfoService;
import com.sunyard.woopay.service.core.service.CoreOrganInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
	private ChydanOrderFeign chydanAcctFeign;

	@Autowired
	private ChydanAcctFeign acctFeign;

	@Autowired
	private CoreOrganInfoService coreOrganInfoService;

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
		com.kuye.chydan.common.core.constant.R<AcctInfoMainDto> r = chydanAcctFeign.saveAcct(dto);
		if (r.isSuccess()) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public Page<AcctInfoMainDto> pageInfo(Page page, AcctInfoMainBookDto acctInfoMainBookDto) {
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
		SingleResponse<List<AcctInfoMainDto>> resultList = acctFeign.listAccts(queryAcctInfoReq,SecurityConstants.FROM_IN);
		List<AcctInfoMainDto> pageList = resultList.getData();
		Page<AcctInfoMainDto> resultPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
//		List<AcctInfoMainBookDto> list = resultPage.getRecords();
		for (int i = 0; i < pageList.size(); i++) {
			queryAcctInfoReq.setAcctNo(pageList.get(i).getAcctNo());
			SingleResponse<List<AcctInfoBookDto>>  result = acctFeign.listBooks(queryAcctInfoReq,SecurityConstants.FROM_IN);
			List<AcctInfoBookDto> bookList = result.getData();
			pageList.get(i).setBooks(bookList);
		}
		return resultPage.setRecords(pageList);
	}

	@Override
	public Page<AcctInfoMainBookDto> pageInfoMorF(Page page, AcctInfoMainBookDto acctInfoMainBookDto) throws Exception {
		//获取登录的用户信息
		WoopayUser woopayUser = SecurityUtils.getUser();
		if (StringUtils.isEmpty(woopayUser.getOrganId())) {
			throw new Exception("未配置权限，无权访问");
		}
		acctInfoMainBookDto.setUserId(woopayUser.getOrganId());
		acctInfoMainBookDto.setUserType(woopayUser.getOrganType());
		com.kuye.chydan.common.core.constant.R<com.kuye.chydan.common.core.constant.Page<AcctInfoMainBookDto>> resultList = chydanAcctFeign.pageAcctInfo(page.getSize(), page.getTotal(), page.getCurrent(), acctInfoMainBookDto);
		com.kuye.chydan.common.core.constant.Page<AcctInfoMainBookDto> pageList = resultList.getData();
		Page<AcctInfoMainBookDto> resultPage = new Page<>(pageList.getCurrent(), pageList.getSize(), pageList.getTotal());
		resultPage.setRecords(pageList.getRecords());
		List<AcctInfoMainBookDto> list = resultPage.getRecords();
		for (int i = 0; i < list.size(); i++) {
			com.kuye.chydan.common.core.constant.R<List<AcctInfoMainBookDto>> result = chydanAcctFeign.pageInfoBook(list.get(i).getAcctNo());
			List<AcctInfoMainBookDto> bookList = result.getData();
			//计算账户总的冻结余额
			BigDecimal freezAmount = BigDecimal.ZERO;
			for (AcctInfoMainBookDto dto : result.getData()) {
				if (dto.getBookType().equals(AcctBookTypeEnum.FREE_BOOK.getCode())) {
					freezAmount = freezAmount.add(dto.getUsableAmt());
				} else {
					freezAmount = freezAmount.add(dto.getFreezeAmt());
				}
			}
			BigDecimal freezMain = list.get(i).getUsableAmt().subtract(freezAmount);
			list.get(i).setUsableAmt(freezMain);
			list.get(i).setFreezeAmt(freezAmount);

			list.get(i).setChildren(bookList);
		}
		return resultPage.setRecords(list);
	}

	@Override
	public R<AcctInfoMainDto> findOne(String blngSrcId, String blngSrcTp, String galleryId, String outUserId) {
		QueryAcctInfoReq queryAcctInfoReq=new QueryAcctInfoReq();
		queryAcctInfoReq.setUserId(blngSrcId);
		queryAcctInfoReq.setUserType(blngSrcTp);
		queryAcctInfoReq.setGalleryId(galleryId);
		queryAcctInfoReq.setGalleryUserId(outUserId);
		SingleResponse<List<AcctInfoMainDto>> list=acctFeign.listAccts(queryAcctInfoReq,SecurityConstants.FROM_IN);
		if(!list.isSuccess()||list.getData().size()==0){
			R.failed(NewResponseDto.successResp(new ArrayList<>()));
		}
		return R.ok(list.getData().get(0));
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
				sendWarnNonWithd(acctInfoMainDto.getWithdrawLimitAmt(), coreOrganInfo, acctInfoMain.getWithdrawLimitAmt(), woopayUser.getUsername());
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

	private Rresult sendWarnNonWithd(BigDecimal oldAmt, CoreOrganInfo coreOrganInfo, BigDecimal actionAmt, String actionName) {
		//原设定的不可提现值
		String oriNonWithdrawAmt = String.valueOf(oldAmt);
		//封装参数,准备发送邮件

		//封装消息参数
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		JSONObject requestJson = new JSONObject();
		EventParam eventParam = new EventParam();

		requestJson.put("oriAmt", oriNonWithdrawAmt);
		requestJson.put("newAmt", String.valueOf(actionAmt));
		requestJson.put("merchantName", coreOrganInfo.getName());
		requestJson.put("operatorName", actionName);

		messageNotifyRequestDto.setEventId("EventId_00026");
		eventParam.setTemplateParam(requestJson);
		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventParam);
		//发送消息
		messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);

		return Rresult.ok();
	}
}