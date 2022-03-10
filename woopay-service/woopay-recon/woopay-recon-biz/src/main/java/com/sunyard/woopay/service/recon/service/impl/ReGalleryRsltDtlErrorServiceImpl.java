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
package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.dto.req.ReGalleryErrReqDto;
import com.sunyard.woopay.data.entity.ReGalleryRsltDtlError;
import com.sunyard.woopay.data.mapper.ReGalleryRsltDtlErrorMapper;
import com.sunyard.woopay.service.recon.service.ReGalleryRsltDtlErrorService;
import org.springframework.stereotype.Service;

/**
 * 通道对账异常结果明细表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Service
public class ReGalleryRsltDtlErrorServiceImpl extends ServiceImpl<ReGalleryRsltDtlErrorMapper, ReGalleryRsltDtlError> implements ReGalleryRsltDtlErrorService {

	@Override
	public Page<ReGalleryRsltDtlError> queryChnCheckAcctErrResultDetailList(Page page, ReGalleryErrReqDto bizContent) {
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq(StringUtils.isNotEmpty(bizContent.getGalleryDtlErrId()),"gallery_dtl_err_id",bizContent.getGalleryDtlErrId())
				.eq(StringUtils.isNotEmpty(bizContent.getProcessId()),"process_id",bizContent.getProcessId())
				.eq(StringUtils.isNotEmpty(bizContent.getHandlerStatus()),"handler_status",bizContent.getHandlerStatus())
				.eq(StringUtils.isNotEmpty(bizContent.getOrderId()),"order_id",bizContent.getOrderId())
				.eq(StringUtils.isNotEmpty(bizContent.getOrderType()),"order_type",bizContent.getOrderType())
				.ge(StringUtils.isNotEmpty(bizContent.getReconStartDate()),"bill_date",bizContent.getReconStartDate())
				.le(StringUtils.isNotEmpty(bizContent.getReconEndDate()),"bill_date",bizContent.getReconEndDate())
				.orderByDesc("created_time");
		return baseMapper.selectPage(page,queryWrapper);
	}
}
