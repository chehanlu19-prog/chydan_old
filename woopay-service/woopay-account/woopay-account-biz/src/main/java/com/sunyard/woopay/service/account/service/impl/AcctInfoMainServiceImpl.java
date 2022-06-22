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
package com.sunyard.woopay.service.account.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.data.uidto.AcctInfoMainBookDto;
import com.sunyard.woopay.service.account.dto.req.AcctInfoReqDto;
import com.sunyard.woopay.service.account.dto.resp.AcctInfoRespDto;
import com.sunyard.woopay.service.account.exception.AccountException;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.channel.dto.request.UserInfoQueryDto;
import com.sunyard.woopay.service.channel.dto.response.UserInfoQuerResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 账户信息表
 *
 * @author daoq.c
 * @date 2021-11-23 21:25:41
 */
@Service
@Slf4j
public class AcctInfoMainServiceImpl extends ServiceImpl<AcctInfoMainMapper, AcctInfoMain> implements AcctInfoMainService {

	@Autowired
	private AcctInfoElecBookMapper acctInfoElecBookMapper;

	@Autowired
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	private CoreFeign coreFeign;

	@Autowired
	private MessageNotifyFeign messageNotifyFeign;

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
        return super.save(acctInfoMain);
    }

	@Override
	public Page<AcctInfoMainBookDto> pageInfo(Page page, AcctInfoMainBookDto acctInfoMainBookDto) {
		WoopayUser woopayUser = SecurityUtils.getUser();
		if(!StringUtils.equals(woopayUser.getOrganType(), OrganTypeEnum.PLATFORM.getType())){
			acctInfoMainBookDto.setBlngSrcId(SecurityUtils.getUser().getOrganId());
		}
		Page<AcctInfoMainBookDto> pageList=baseMapper.pageInfoMain(page,acctInfoMainBookDto);
		List<AcctInfoMainBookDto> list=pageList.getRecords();
		for(int i=0;i<list.size();i++){

			List<AcctInfoMainBookDto> bookList=acctInfoElecBookMapper.pageInfoBook(list.get(i).getAcctNo());
			list.get(i).setChildren(bookList);
		}
		return pageList.setRecords(list);
	}

	@Override
	public Page<AcctInfoMainBookDto> pageInfoMorF(Page page, AcctInfoMainBookDto acctInfoMainBookDto) throws Exception {
		//获取登录的用户信息
		WoopayUser woopayUser= SecurityUtils.getUser();
		if(StringUtils.isEmpty(woopayUser.getOrganId())){
			throw  new Exception("未配置权限，无权访问");
		}
		acctInfoMainBookDto.setBlngSrcId(woopayUser.getOrganId());
		acctInfoMainBookDto.setBlngSrcTp(woopayUser.getOrganType());
		Page<AcctInfoMainBookDto> pageList=baseMapper.pageInfoMain(page,acctInfoMainBookDto);
		List<AcctInfoMainBookDto> list=pageList.getRecords();
		for(int i=0;i<list.size();i++){
			List<AcctInfoMainBookDto> bookList=acctInfoElecBookMapper.pageInfoBook(list.get(i).getAcctNo());
			//计算账户总的冻结余额
			BigDecimal freezAmount=BigDecimal.ZERO;
			for(AcctInfoMainBookDto dto:bookList){
				if(dto.getBookType().equals(AcctBookTypeEnum.FREE_BOOK.getCode())){
					freezAmount=freezAmount.add(dto.getUsableAmt());
				}else {
					freezAmount=freezAmount.add(dto.getFreezeAmt());
				}
			}
			BigDecimal freezMain=list.get(i).getUsableAmt().subtract(freezAmount);
			list.get(i).setUsableAmt(freezMain);
			list.get(i).setFreezeAmt(freezAmount);

			list.get(i).setChildren(bookList);
		}
		return pageList.setRecords(list);
	}

	@Override
	public AcctInfoMain findOne(String blngSrcId, String blngSrcTp, String galleryId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("blng_src_id", blngSrcId);
		queryWrapper.eq("blng_src_tp", blngSrcTp);
		queryWrapper.eq("gallery_id", galleryId);
		return super.getOne(queryWrapper);
	}


	/**
	 * 外部账户余额信息查询
	 * @param outUserId
	 * @return
	 */
	@Override
	public R<AcctInfoRespDto> queryAcctBanlance(String outUserId) {
		UserInfoQueryDto userInfoQueryDto = new UserInfoQueryDto();
		userInfoQueryDto.setUserID(outUserId);
		AcctInfoRespDto acctInfoRespDto = null;
		try {
			R<UserInfoQuerResDto> result = cpcnServiceFeign.userInfoQuery(userInfoQueryDto);
			if(result.isFail()){
				throw new AccountException("req_channel_cpcn_error",result.getMsg());
			}
			acctInfoRespDto = BeanUtils.copyProperties(result.getData(),AcctInfoRespDto.class);
		}catch (Exception e){
			log.error("请求渠道查询外部账户信息出现异常，异常信息：{}",e);
			return R.failed(e.getMessage());
		}
		return R.ok(acctInfoRespDto);
	}

	@Override
	public Rresult getDetailPlat() {
		AcctInfoMainBookDto acctInfoMainBookDto=new AcctInfoMainBookDto();
		Page page=new Page();
		WoopayUser woopayUser= SecurityUtils.getUser();
		if(null==woopayUser){
			acctInfoMainBookDto.setBlngSrcTp("P");
		}else {
			acctInfoMainBookDto.setBlngSrcId(woopayUser.getOrganId());
			acctInfoMainBookDto.setBlngSrcTp(woopayUser.getOrganType());
		}
		//调核心接口查询有那些通道编号
		R<List<CoreAcqGalleryInfo>> result = coreFeign.queryGalleryInfos(SecurityConstants.FROM_IN);
		if(!result.isSuccess()){
			throw new BusinessProcessFailException(ReconBizDealError.RE_ORDER_RECON_QUERY_DATA_FAILD);
		}
		List<CoreAcqGalleryInfo> listGallery = result.getData();
		Page<AcctInfoMainBookDto> pageList=baseMapper.pageInfoMain(page,acctInfoMainBookDto);
		List<AcctInfoMainBookDto> list=pageList.getRecords();
		for(int i=0;i<list.size();i++){
			for(CoreAcqGalleryInfo coreAcqGalleryInfo:listGallery){
				if(coreAcqGalleryInfo.getGalleryId().equals(list.get(i).getGalleryId())){
					list.get(i).setGalleryName(coreAcqGalleryInfo.getGalleryName());
				}
			}
			List<AcctInfoMainBookDto> bookList=acctInfoElecBookMapper.pageInfoBook(list.get(i).getAcctNo());
			list.get(i).setChildren(bookList);
		}
		return Rresult.ok(list);
	}

	@Override
	public Rresult nonWithdraw(AcctInfoMain acctInfoMain) {
		log.info("商户更改不可提现余额：",acctInfoMain.getNonWithdrawAmt());
		if(StringUtils.isEmpty(acctInfoMain.getAcctNo())){
			return Rresult.failed("FAIL","账户号不能为空");
		}
		//获取操作人信息
		WoopayUser woopayUser=SecurityUtils.getUser();
		//查询账户信息
		AcctInfoMain info=baseMapper.selectById(acctInfoMain);
		//更改的不可提现余额值
		BigDecimal actionAmt=acctInfoMain.getNonWithdrawAmt();
		int flag=this.baseMapper.updateById(acctInfoMain);
		if(SqlHelper.retBool(flag)){
			//查询商户信息
			R<CoreOrganInfo> r=coreFeign.queryOrgInfoByCondition(new OrganInfoQueryDto(info.getBlngSrcTp(),info.getBlngSrcId()));
			log.info("查询商户信息出参{}",r.getData());
			CoreOrganInfo coreOrganInfo = r.getData();
			if(actionAmt.compareTo(info.getNonWithdrawAmt())==-1){
				//调低的时候/调整到某一风险值，配置保存后，邮件预警，通知到相关责任人。
				log.info("调低的时候/调整到某一风险值，配置保存后，邮件预警，通知到相关责任人。");
				sendWarnNonWithd(info.getNonWithdrawAmt(),coreOrganInfo,acctInfoMain.getNonWithdrawAmt(),woopayUser.getUsername());
			}
			return Rresult.ok();
		}else {
			return Rresult.failed("FAIL","修改失败");
		}
	}

	private Rresult sendWarnNonWithd(BigDecimal oldAmt,CoreOrganInfo coreOrganInfo,BigDecimal actionAmt,String actionName){
		//原设定的不可提现值
		String oriNonWithdrawAmt = String.valueOf(oldAmt);
		//封装参数,准备发送邮件

		//封装消息参数
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		JSONObject requestJson = new JSONObject();
		EventParam eventParam = new EventParam();

		requestJson.put("oriAmt", oriNonWithdrawAmt);
		requestJson.put("newAmt",String.valueOf(actionAmt));
		requestJson.put("merchantName",coreOrganInfo.getName());
		requestJson.put("operatorName",actionName);

		messageNotifyRequestDto.setEventId("EventId_00026");
		eventParam.setTemplateParam(requestJson);
		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventParam);
		//发送消息
		messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);

		return Rresult.ok();
	}
}