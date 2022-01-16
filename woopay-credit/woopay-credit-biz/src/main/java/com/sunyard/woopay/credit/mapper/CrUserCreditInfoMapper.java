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

package com.sunyard.woopay.credit.mapper;

import com.sunyard.woopay.common.data.datascope.WoopayBaseMapper;
import com.sunyard.woopay.credit.dto.QuotaChangeDto;
import com.sunyard.woopay.credit.entity.CrUserCreditInfo;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户授信信息表
 *
 * @author pigx code generator
 * @date 2021-11-19 16:52:07
 */
@Mapper
public interface CrUserCreditInfoMapper extends WoopayBaseMapper<CrUserCreditInfo> {

	/**
	 * 商户额度冻结
	 * @param quotaChangeDto
	 * @return
	 */
	int quotaChangeByMchFreeze(QuotaChangeDto quotaChangeDto);

	/**
	 * 商户额度解除冻结
	 * @param quotaChangeDto
	 * @return
	 */
	int quotaChangeByMchDismiss(QuotaChangeDto quotaChangeDto);

	/**
	 * 商户额度扣除
	 * @param quotaChangeDto
	 * @return
	 */
	int quotaChangeByMchDeduct(QuotaChangeDto quotaChangeDto);

	/**
	 * 客户额度扣除
	 * @param quotaChangeDto
	 * @return
	 */
	int quotaChangeByCustDeduct(QuotaChangeDto quotaChangeDto);

	/**
	 * 商户及客户的额度恢复
	 * @param quotaChangeList
	 * @return
	 */
	int quotaChangeByRecover(List<QuotaChangeDto> quotaChangeList);
}
