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

package com.sunyard.woopay.data.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.dto.req.ReOrganFileLogReqDto;
import com.sunyard.woopay.data.dto.resp.RePlatBillFileLogRespDto;
import com.sunyard.woopay.data.entity.ReStatisticsPlat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 平台账务统计数据表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Mapper
public interface ReStatisticsPlatMapper extends WoopayBaseMapper<ReStatisticsPlat> {

    IPage<RePlatBillFileLogRespDto> selectBillFileLogRespDtoList(Page page, @Param("bizContent") ReOrganFileLogReqDto bizContent);

    ReStatisticsPlat collectFeeAmt(@Param("organId")String organId, @Param("startBillDate") String startBillDate, @Param("endBillDate") String endBillDate);
}
