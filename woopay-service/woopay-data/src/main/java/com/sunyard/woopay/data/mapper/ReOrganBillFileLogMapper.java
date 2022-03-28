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
import com.sunyard.woopay.data.dto.resp.ReOrganBillFileLogRespDto;
import com.sunyard.woopay.data.dto.resp.TransReportRespDto;
import com.sunyard.woopay.data.entity.ReOrganBillFileLog;
import com.sunyard.woopay.data.po.CollectionPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 机构对账单文件表
 *
 * @author pigx code generator
 * @date 2022-03-06 15:04:44
 */
@Mapper
public interface ReOrganBillFileLogMapper extends WoopayBaseMapper<ReOrganBillFileLog> {

    List<TransReportRespDto> transReportTrendqQueryList(@Param("reOrganFileLogReqDto")ReOrganFileLogReqDto reOrganFileLogReqDto);

    int insert(ReOrganBillFileLog reOrganBillFileLog);

    int removeReOrganBillFileLog(String billDate);

    int sumTotalAmt(String billDate);

    IPage<ReOrganBillFileLogRespDto> selectReOrganBillFileLogRespDtoList(Page page, @Param("bizContent")  ReOrganFileLogReqDto bizContent);

    List<TransReportRespDto> transReportTrendqSum(@Param("reOrganFileLogReqDto")ReOrganFileLogReqDto reOrganFileLogReqDto);

    CollectionPo calcInAmt(@Param("organId") String organId, @Param("billDate") String billDate);
}
