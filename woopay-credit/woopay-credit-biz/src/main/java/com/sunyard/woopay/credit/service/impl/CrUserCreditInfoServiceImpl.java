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
package com.sunyard.woopay.credit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.enums.CreditStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.credit.mapper.CrUserCreditInfoMapper;
import com.sunyard.woopay.credit.service.CrUserCreditInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:07
 */
@Service
public class CrUserCreditInfoServiceImpl extends ServiceImpl<CrUserCreditInfoMapper, CrUserCreditInfo> implements CrUserCreditInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public CrUserCreditInfo queryUserCrInfo(String type, String userId) {
		QueryWrapper queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("type",type);
		queryWrapper.eq("deleted_flag","0");
		if(type.equals("C")){
			queryWrapper.eq("customer_id",userId);
		}else{
			queryWrapper.eq("merchant_id",userId);
		}
		return baseMapper.selectOne(queryWrapper);
	}

	@Override
	public Boolean saveInfo(CrUserCreditInfo crUserCreditInfo) {
		java.time.LocalDateTime currentTime = LocalDateTime.now();
		crUserCreditInfo.setUserCreditId(sequence.nextNo());
		//正常
		crUserCreditInfo.setStatus("00");
		//删除标记
		crUserCreditInfo.setDeletedFlag(CreditStatusEnum.UNDELETED.getCode());
		//修改时间
		crUserCreditInfo.setUpdatedTime(currentTime);
		//创建时间
		crUserCreditInfo.setCreatedTime(currentTime);
		//授信状态
		crUserCreditInfo.setCreditStatus(CreditStatusEnum.WAIT_CREDIT.getCode());
		return super.save(crUserCreditInfo);
	}

	@Override
	public Boolean userCreditIsExist(CrUserCreditInfo crUserCreditInfo) {

		//校验授信信息是否存在
		QueryWrapper queryWrapper=new QueryWrapper();
		if ("C".equals(crUserCreditInfo.getType())){
			queryWrapper.eq("CUSTOMER_NAME",crUserCreditInfo.getCustomerName());
			queryWrapper.eq("CUSTOMER_ID",crUserCreditInfo.getCustomerId());
		}else if ("M".equals(crUserCreditInfo.getType())){
			queryWrapper.eq("MERCHANT_ID",crUserCreditInfo.getMerchantId());
			queryWrapper.eq("MERCHANT_NAME",crUserCreditInfo.getMerchantName());
		}
		queryWrapper.eq("TYPE",crUserCreditInfo.getType());
		queryWrapper.eq("FUNDER_ID",crUserCreditInfo.getFunderId());
		queryWrapper.eq("FUNDER_NAME",crUserCreditInfo.getFunderName());
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());

		return SqlHelper.retBool(baseMapper.selectCount(queryWrapper));
	}

	@Override
	public Page<CrUserCreditInfo> pageInfo(Page page,CrUserCreditInfo crUserCreditInfo) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(crUserCreditInfo.getType()!=null,"type",crUserCreditInfo.getType())
				.eq(crUserCreditInfo.getCreditStatus()!=null,"credit_status",crUserCreditInfo.getCreditStatus())
				.likeRight(crUserCreditInfo.getCustomerName()!=null,"customer_name",crUserCreditInfo.getCustomerName())
				.eq(crUserCreditInfo.getCustomerId()!=null,"customer_id",crUserCreditInfo.getCustomerId()).orderByDesc("user_credit_id");
		queryWrapper.eq("deleted_flag",DeletedFlagEnum.DEFAULT.getCode());
		return baseMapper.selectPage(page,queryWrapper);
	}

}
