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
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.RepayPlan;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.data.po.OrderLogRepayQueryDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 支付订单流水表
 *
 * @author pigx code generator
 * @date 2021-11-19 17:12:56
 */
@Mapper
public interface OrderLogPayMapper extends WoopayBaseMapper<OrderLogPay> {

    String queryAmtByOrderId(String orderId);

    List<RepayPlan> queryRepayInfo(List orderIdList);

    int actualRecon(@Param("reconDate") String reconDate);

    CollectionPo calcInAmt(@Param("organId") String organId, @Param("billDate") String billDate);

	IPage<OrderLogPay> queryPage(Page page, @Param("orderLogPay") OrderLogRepayQueryDto orderLogRepayQueryDto);

	int getChildNum(String orderId);

	OrderLogPay getSyncStatus(String orderId);

	OrderLogPay getExceSubject(String refundOriOrderId);

	String sevenMovePin(@Param("merchantId")String merchantId,@Param("startDate")String startDate,@Param("endDate") String endDate);

	List<OrderLogPay> ovdRepayOrderNum(@Param("nowDate")String nowDate,@Param("orderId")String orderId);

	Integer custFirstRepay(@Param("merchantId")String merchantId,@Param("nowDate")String nowDate);

	List<OrderLogPay> timeOutOrderClose();
}



