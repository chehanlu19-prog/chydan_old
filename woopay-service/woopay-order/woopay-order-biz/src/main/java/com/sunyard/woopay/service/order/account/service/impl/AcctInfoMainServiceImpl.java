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
package com.sunyard.woopay.service.order.account.service.impl;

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
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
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
import com.sunyard.woopay.service.channel.dto.request.UserInfoQueryDto;
import com.sunyard.woopay.service.channel.dto.response.UserInfoQuerResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.order.dto.acct.AcctInfoRespDto;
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
	private CpcnServiceFeign cpcnServiceFeign;


    @Override
    public Boolean insert(AcctInfoMain acctInfoMain) {
        return super.save(acctInfoMain);
    }


	@Override
	public AcctInfoMain findOne(String blngSrcId, String blngSrcTp, String galleryId,String outUserId) {
		QueryWrapper queryWrapper = new QueryWrapper();
		if (StringUtils.isNotEmpty(blngSrcId)) {
			queryWrapper.eq("blng_src_id", blngSrcId);
		}
		if (StringUtils.isNotEmpty(blngSrcTp)) {
			queryWrapper.eq("blng_src_tp", blngSrcTp);
		}
		if (StringUtils.isNotEmpty(galleryId)) {
			queryWrapper.eq("gallery_id", galleryId);
		}
		if (StringUtils.isNotEmpty(outUserId)) {
			queryWrapper.eq("out_user_id", outUserId);
		}
		queryWrapper.eq("DELETED_FLAG","0");
//		queryWrapper.eq("blng_src_id", blngSrcId);
//		queryWrapper.eq("blng_src_tp", blngSrcTp);
//		queryWrapper.eq("gallery_id", galleryId);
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
	public Page<AcctInfoMainBookDto> pageListInfo(Page page, AcctInfoMainBookDto acctInfoMainBookDto) {
		return baseMapper.pageInfoMain(page,acctInfoMainBookDto);
	}


}