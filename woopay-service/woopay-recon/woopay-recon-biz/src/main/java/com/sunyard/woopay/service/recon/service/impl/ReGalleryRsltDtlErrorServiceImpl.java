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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.dto.req.ReGalleryErrReqDto;
import com.sunyard.woopay.data.dto.resp.ReGalleryRsltDtlErrorRespDto;
import com.sunyard.woopay.data.entity.ReGalleryRsltDtlError;
import com.sunyard.woopay.data.mapper.ReGalleryRsltDtlErrorMapper;
import com.sunyard.woopay.service.recon.service.ReGalleryRsltDtlErrorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 通道对账异常结果明细表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Service
public class ReGalleryRsltDtlErrorServiceImpl extends ServiceImpl<ReGalleryRsltDtlErrorMapper, ReGalleryRsltDtlError> implements ReGalleryRsltDtlErrorService {

	@Autowired
	private ReGalleryRsltDtlErrorMapper reGalleryRsltDtlErrorMapper;

	@Override
	public Page<ReGalleryRsltDtlErrorRespDto> queryChnCheckAcctErrResultDetailList(Page page, ReGalleryErrReqDto bizContent) {
		return reGalleryRsltDtlErrorMapper.queryChnCheckAcctErrResultDetailList(page,bizContent);


	}

	@Override
	public boolean updateHandlerStatus(ReGalleryRsltDtlError reGalleryRsltDtlError) {
		return reGalleryRsltDtlErrorMapper.updateHandlerStatus(reGalleryRsltDtlError);
	}
}
