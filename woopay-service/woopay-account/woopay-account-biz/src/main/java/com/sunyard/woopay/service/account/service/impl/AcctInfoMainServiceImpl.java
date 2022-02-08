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
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.mapper.AcctInfoElecBookMapper;
import com.sunyard.woopay.data.mapper.AcctInfoMainMapper;
import com.sunyard.woopay.data.uidto.AcctInfoMainBookDto;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Iterator;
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

	public Page<AcctInfoMainBookDto> pageInfoMorF(Page page,AcctInfoMainBookDto acctInfoMainBookDto) throws Exception {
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
}