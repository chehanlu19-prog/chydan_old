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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.order.dto.req.QuotaQueryReq;
import com.kuye.chydan.service.order.dto.resp.UserQuotaResp;
import com.kuye.chydan.service.order.feign.WoopayQuotaFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.CreditStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CrUserCreditInfo;
import com.sunyard.woopay.data.mapper.CrUserCreditInfoMapper;
import com.sunyard.woopay.service.core.service.CrUserCreditInfoService;
import org.springframework.beans.BeanUtils;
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
public class CrUserCreditInfoServiceImpl implements CrUserCreditInfoService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private WoopayQuotaFeign quotaFeign;

	@Override
	public UserQuotaResp queryUserCrInfo(String type, String userId,String quotaType) {
		CrUserCreditInfo crUserCreditInfo=new CrUserCreditInfo();
		QuotaQueryReq quotaQueryReq=new QuotaQueryReq();
		quotaQueryReq.setUserId(userId);
		quotaQueryReq.setQuotaType(quotaType);
		if(type.equals("C")){
			quotaQueryReq.setUserType("CUSTOMER");
		}else{
			quotaQueryReq.setUserType("MERCHANT");
		}
		R<UserQuotaResp> r=quotaFeign.queryQuota(quotaQueryReq, SecurityConstants.FROM_IN);
		if(r.isFail()){
			return null;
		}else {
			return  r.getData();
		}
	}

	@Override
	public Boolean saveInfo(CrUserCreditInfo crUserCreditInfo) {
		return true;
	}

	@Override
	public Boolean userCreditIsExist(CrUserCreditInfo crUserCreditInfo) {
		return true;
	}

	@Override
	public Page<CrUserCreditInfo> pageInfo(Page page,CrUserCreditInfo crUserCreditInfo) {
		return null;
	}

}
