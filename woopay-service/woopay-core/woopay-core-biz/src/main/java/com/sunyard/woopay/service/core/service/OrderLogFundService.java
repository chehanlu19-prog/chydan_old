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

package com.sunyard.woopay.service.core.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.data.po.PlatFundOperateLogReqDto;
import com.sunyard.woopay.service.core.dto.resp.PlatFundOperateLogRespDto;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 资金操作订单流水表
 *
 * @author pigx code generator
 * @date 2021-12-16 17:33:04
 */
public interface OrderLogFundService extends IService<OrderLogFund> {

    OrderLogFund queryRecharge(String outOrderId);

    List<OrderLogFundPo> queryByTypeAndStatus(String actionType, String orderStatus);

    List<OrderLogFundPo> queryByTypeAndStatusDelay(String actionType, String orderStatus, int second);

    void close(List<OrderLogFundPo> result);

    void updateOrderStatus(OrderLogFundPo orderLogFundPo);

    void close(OrderLogFundPo orderLogFundPo, String orderStatus, String orderStatusDesc);

    Page<OrderLogFund> pageInfo(Page page, OrderLogFundDto orderLogFund);

    OrderLogFund queryWithdraw(String outOrderId);

    PlatFundOperateLogRespDto platFundOperateLog(PlatFundOperateLogReqDto reqDto);

    OrderLogFundPo queryByGalleryId(String galleryOrderId);

	OrderLogFund queryWithdrawandRecharge(String outOrderId,String type);

    R<Boolean> saveFundLog(OrderLogFund orderLogFund);

    R<Boolean> updateFundLog(OrderLogFund orderLogFund);

    OrderLogFundPo queryByTradeNo(String tradeNo);

    void fundLogExport(PlatFundOperateLogReqDto req, HttpServletResponse httpServletResponse);

    List<OrderLogFund> listByTypeAndStatus(String actionType, String orderStatus,String remark);
}
