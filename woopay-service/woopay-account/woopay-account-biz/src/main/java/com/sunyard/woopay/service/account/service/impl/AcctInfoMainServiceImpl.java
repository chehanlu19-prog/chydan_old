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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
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
import org.springframework.beans.factory.annotation.Autowired;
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
public class AcctInfoMainServiceImpl extends ServiceImpl<AcctInfoMainMapper, AcctInfoMain> implements AcctInfoMainService {

	@Autowired
	private AcctInfoElecBookMapper acctInfoElecBookMapper;

	@Autowired
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	private CoreFeign coreFeign;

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
				freezAmount=freezAmount.add(dto.getFreezeAmt());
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
		if(StringUtils.isEmpty(acctInfoMain.getAcctNo())){
			return Rresult.failed("FAIL","账户号不能为空");
		}
		int flag=this.baseMapper.updateById(acctInfoMain);
		if(SqlHelper.retBool(flag)){
			return Rresult.ok();
		}else {
			return Rresult.failed("FAIL","修改失败");
		}
	}
}