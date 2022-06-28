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
package com.sunyard.woopay.credit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.constant.enums.CreditStatusEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.credit.dto.req.DepositPageReqDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.mapper.CrDepositFunderFlowMapper;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 保证金资方流水表
 *
 * @author pigx code generator
 * @date 2022-04-28 10:32:42
 */
@Slf4j
@Service
public class CrDepositFunderFlowServiceImpl extends ServiceImpl<CrDepositFunderFlowMapper, CrDepositFunderFlow> implements CrDepositFunderFlowService {

	@Autowired
	private CrDepositFunderFlowMapper crDepositFunderFlowMapper;

	@Override
	public Page<CrDepositFunderFlow> queryPageList(Page page, DepositPageReqDto dto) {

		QueryWrapper<CrDepositFunderFlow> wrapper = new QueryWrapper<>();
		wrapper.select(
				"id",
				"funder_id",
				"funder_name",
				"changed_time",
				" case when operator = 'P' then '系统' when operator = 'F' then '资方' else operator   end as operator",
				"notice_type",
				"deposit_ratio",
				"usable_amt",
				"frozen_amt",
				"change_usable_amt",
				"change_frozen_amt",
				"order_id",
				"repay_plan_list",
				"remark",
				"created_time",
				"updated_time",
				"DELETED_FLAG")
				.eq(StringUtils.isNotEmpty(dto.getFunderId()),"funder_id",dto.getFunderId())
				.like(StringUtils.isNotEmpty(dto.getFunderName()), "funder_name", dto.getFunderName())
				.eq(StringUtils.isNotEmpty(dto.getNoticeType()), "notice_type", dto.getNoticeType())
				.like(StringUtils.isNotEmpty(dto.getOrderId()), "order_id", dto.getOrderId())
				.eq("DELETED_FLAG", CreditStatusEnum.UNDELETED.getCode())

				.orderByDesc("id");
		if (StringUtils.isNotEmpty(dto.getOperator())){
			if (BlngSrcTpEnum.FUNDER.getCode().equals(dto.getOperator())){
				//查询资方统计的数据
				wrapper.eq("operator",BlngSrcTpEnum.FUNDER.getCode());
			}else {
				//查询非资方统计的
				wrapper.ne("operator", BlngSrcTpEnum.FUNDER.getCode());
			}
		}else {
			//没有传的话，查询非资方统计的
			wrapper.ne("operator", BlngSrcTpEnum.FUNDER.getCode());
		}


		LocalDate startDate = dto.getStartDate();
		LocalDate endDate = dto.getEndDate();
		if (startDate != null) {
			LocalDateTime startTime = LocalDateTime.of(startDate, LocalTime.MIN);//当天零点
			wrapper.ge("changed_time", startTime);
			if (endDate != null) {
				LocalDateTime endTime = LocalDateTime.of(endDate, LocalTime.MAX); //当天最后一秒
				wrapper.le("changed_time", endTime);

			}

		}

		return baseMapper.selectPage(page, wrapper);
	}

	@Override
	public int loginDelete(Long id) {

		UpdateWrapper<CrDepositFunderFlow> wrapper = new UpdateWrapper<>();
		WoopayUser user = SecurityUtils.getUser();
		if (user != null && StringUtils.isNotEmpty(user.getUsername())){
			wrapper.set("DELETED_FLAG", CreditStatusEnum.DELETED.getCode())
					.set("operator",user.getUsername())
					.set("updated_time",LocalDateTime.now())
					.eq("id", id);
			return baseMapper.update(null, wrapper);
		}else {
			return 0;
		}
	}

	/**
	 * 获取没有记录的逾期还款计划。
	 * @return
	 */
	@Override
	public List<CrRepaymentPlan> getOverdue() {

		return crDepositFunderFlowMapper.getOverdue();
	}

	@Override
	public List<CrRepaymentPlan> queryDue() {

		return crDepositFunderFlowMapper.queryDue();
	}


}
