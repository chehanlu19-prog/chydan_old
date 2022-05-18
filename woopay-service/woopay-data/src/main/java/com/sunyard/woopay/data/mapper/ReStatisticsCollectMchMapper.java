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

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.dto.req.ReOrganFileLogReqDto;
import com.sunyard.woopay.data.dto.resp.TransReportRespDto;
import com.sunyard.woopay.data.entity.ReStatisticsCollectMch;
import com.sunyard.woopay.data.po.CollectionPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商户账务汇总统计数据表
 *
 * @author pigx code generator
 * @date 2022-04-08 16:57:12
 */
@Mapper
public interface ReStatisticsCollectMchMapper extends WoopayBaseMapper<ReStatisticsCollectMch> {

    CollectionPo calcInAmt(@Param("organId") String organId, @Param("billDate") String billDate);

    List<TransReportRespDto> transReportTrendqSum(@Param("reOrganFileLogReqDto")ReOrganFileLogReqDto reOrganFileLogReqDto);

    List<TransReportRespDto> transReportTrendqQueryList(@Param("reOrganFileLogReqDto")ReOrganFileLogReqDto reOrganFileLogReqDto);
}
