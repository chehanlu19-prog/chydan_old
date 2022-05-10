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

package com.sunyard.woopay.service.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchAssetsRespDto;
import com.sunyard.woopay.data.dto.resp.order.board.QueryMchDetailRespDto;
import com.sunyard.woopay.data.entity.DataboardMchDetail;
import com.sunyard.woopay.service.order.dto.req.order.borad.QueryDataBoardMchDetailReqDto;

import java.util.List;

/**
 * 商户明细看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
public interface DataboardMchDetailService extends IService<DataboardMchDetail> {

	int saveOrUpdate(DataboardMchDetail databoardMchDetail,String nowDate);

	QueryMchDetailRespDto queryMchDetail(Page page, QueryDataBoardMchDetailReqDto reqDto);

	QueryMchAssetsRespDto queryMchAssets(Page page,QueryDataBoardMchDetailReqDto reqDto);

}
