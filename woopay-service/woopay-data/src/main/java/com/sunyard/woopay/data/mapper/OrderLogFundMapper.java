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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.data.po.PlatFundOperateLogPo;
import com.sunyard.woopay.data.po.PlatFundOperateLogReqDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 资金操作订单流水表
 *
 * @author pigx code generator
 * @date 2021-12-16 17:33:04
 */
@Mapper
public interface OrderLogFundMapper extends WoopayBaseMapper<OrderLogFund> {

    List<OrderLogFundPo> queryByTypeAndStatusDelay(@Param("actionType") String actionType, @Param("orderStatus") String orderStatus, @Param("second") int second);

    List<OrderLogFundPo> queryByTypeAndStatus(@Param("actionType") String actionType, @Param("orderStatus")String orderStatus);

    Page<PlatFundOperateLogPo> platFundOperateLog(@Param("page") Page page,@Param("reqDto") PlatFundOperateLogReqDto platFundOperateLogReqDto);

    OrderLogFundPo queryByGalleryId(@Param("galleryOrderId") String galleryOrderId);

    OrderLogFundPo queryByTradeNo(@Param("tradeNo") String tradeNo);
}
