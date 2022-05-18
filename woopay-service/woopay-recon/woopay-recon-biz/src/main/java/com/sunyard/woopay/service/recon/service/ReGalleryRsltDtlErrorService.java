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

package com.sunyard.woopay.service.recon.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.dto.req.ReGalleryErrReqDto;
import com.sunyard.woopay.data.dto.resp.ReGalleryRsltDtlErrorRespDto;
import com.sunyard.woopay.data.entity.ReGalleryRsltDtlError;

/**
 * 通道对账异常结果明细表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
public interface ReGalleryRsltDtlErrorService extends IService<ReGalleryRsltDtlError> {

	Page<ReGalleryRsltDtlErrorRespDto> queryChnCheckAcctErrResultDetailList(Page page, ReGalleryErrReqDto bizContent);

	boolean updateHandlerStatus(ReGalleryRsltDtlError reGalleryRsltDtlError);
}
