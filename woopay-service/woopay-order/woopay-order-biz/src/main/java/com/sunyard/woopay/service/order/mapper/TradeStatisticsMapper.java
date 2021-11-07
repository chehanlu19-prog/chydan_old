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

package com.sunyard.woopay.service.order.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.service.order.dto.TradeStatisticsDto;
import com.sunyard.woopay.service.order.po.TradeStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 交易统计
 *
 * @author wd
 * @date 2021-05-18 10:20:42
 */
@Mapper
public interface TradeStatisticsMapper extends WoopayBaseMapper<TradeStatistics> {

    Page<TradeStatistics> pageList(Page page,@Param("info") TradeStatisticsDto tradeStatisticsDto);

    Page<TradeStatistics> pageListSys(Page page,@Param("info") TradeStatisticsDto tradeStatisticsDto);

}
