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
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.data.dto.resp.order.board.FinanceControlQueryListRespDto;
import com.sunyard.woopay.data.entity.DataboardFinanceControl;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.data.po.FinanceControlQueryResultPo;
import com.sunyard.woopay.data.po.order.board.QueryDataBoardFinancePo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 金融监控看板
 *
 * @author pigx code generator
 * @date 2022-04-28 10:34:20
 */
@Mapper
public interface DataboardFinanceControlMapper extends WoopayBaseMapper<DataboardFinanceControl> {

	Page<FinanceControlQueryListRespDto> queryFinanceControl(@Param("page") Page page,@Param("queryData") QueryDataBoardFinancePo financePo);

	OrderLogRefund orderLogRefund(@Param("exeDate")String exeDate,@Param("payOrderId")String payOrderId);
	/**
	 * 查询在当日逾期的订单
	 */
	List<CrRepaymentPlan> repaymentList(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 查询当日在逾期状态的金额
	 */
//	FinanceControlQueryResultPo onOvdAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 查询订单是否逾期过
	 */
	List<CrRepaymentPlan> ovdOrder(@Param("payOrderId")String payOrderId,@Param("currentDay")String currentDay,@Param("customerId")String customerId,@Param("planRepayDate")String planRepayDate);
	/**
	 * 当日放款金额
	 */
	FinanceControlQueryResultPo loanTotalAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 当日回款金额
	 */
	String repayAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	String refundAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 在贷余额
	 */
	FinanceControlQueryResultPo onloanTotalAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	FinanceControlQueryResultPo ydayonloanTotalAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 提前还款订单数、提前还款订单人数
	 */
	FinanceControlQueryResultPo earlyRepay(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 当日提前清账数、当日提前清账人数
	 */
	FinanceControlQueryResultPo earlyClear(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 当日在逾期状态订单数
	 */
	FinanceControlQueryResultPo todayOvdNum(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	FinanceControlQueryResultPo ydaytodayOvdNum(@Param("funderId")String funderId,@Param("merchantId")String merchantId,@Param("exeDate")String exeDate);

	/**
	 * 累计放款金额
	 */
	FinanceControlQueryResultPo cusumLoanTotalAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 累计逾期总金额
	 */
	FinanceControlQueryResultPo cusumOvdTotalAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 当日逾期还款订单数、当日逾期还款订单人数、当日逾期还款金额
	 */
	FinanceControlQueryResultPo ovdRepay(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 累计提前清账数
	 */
	FinanceControlQueryResultPo cusumEarlyclear(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 累计需回购金额
	 */
	FinanceControlQueryResultPo baybackAmt(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("exeDate")String exeDate);
	/**
	 * 当日需回购金额
	 */
	String todayBaybackAmt(@Param("payOrderId")String payOrderId,@Param("currentDay")String currentDay);
	List<CrRepaymentPlan> repaymentBayBack(@Param("funderId")String funderId,@Param("merchantId")String merchantId, @Param("sixDate")String sixDate, @Param("exeDate")String exeDate);


}
