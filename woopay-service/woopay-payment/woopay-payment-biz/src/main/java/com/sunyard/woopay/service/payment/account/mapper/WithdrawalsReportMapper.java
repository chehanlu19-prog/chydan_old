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

package com.sunyard.woopay.service.payment.account.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.payment.account.entity.WithdrawalsReport;
import com.sunyard.woopay.service.payment.dto.WithdrawalsReportDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 提现交易统计
 *
 * @author pigx code generator
 * @date 2021-06-01 15:01:23
 */
@Mapper
@DS("woopayx_account")
public interface WithdrawalsReportMapper extends WoopayBaseMapper<WithdrawalsReport> {

    @DS("#last")
    Page<WithdrawalsReport> pageList(Page page, @Param("info")WithdrawalsReportDto withdrawalsReportDto,String dsName);
}
