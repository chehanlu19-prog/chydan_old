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
package com.sunyard.woopay.service.recon.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessNodeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProcessStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconProgressEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.ReProcessDtlLog;
import com.sunyard.woopay.data.mapper.ReProcessDtlLogMapper;
import com.sunyard.woopay.service.recon.service.ReProcessDtlLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 对账节点明细表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
@Service
public class ReProcessDtlLogServiceImpl extends ServiceImpl<ReProcessDtlLogMapper, ReProcessDtlLog> implements ReProcessDtlLogService {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Override
	public boolean saveInfo(String processId, LocalDate billDate) {
		ReProcessDtlLog newReProcessDtlLog = new ReProcessDtlLog();
		newReProcessDtlLog.setNodeId(sequence.nextNo());
		newReProcessDtlLog.setProcessId(processId);
		newReProcessDtlLog.setNodeType(ReconProcessNodeEnum.GALLERY_CICC_RECON.getCode());
		newReProcessDtlLog.setBillDate(billDate);
		newReProcessDtlLog.setReconDate(LocalDate.now());
		newReProcessDtlLog.setStartTime(LocalDateTime.now());
		newReProcessDtlLog.setRetryNum("0");
		newReProcessDtlLog.setProgress(ReconProgressEnum.GALLERY_DOWNLOAD.getCode());
		newReProcessDtlLog.setStatus(ReconProcessStatusEnum.EXECING.getCode());
		return super.save(newReProcessDtlLog);
	}

	@Override
	public boolean updateGalleryExecResult(String nodeId,String processStatus,String errorMsg) {
		//更新对账进度明细表 执行状态：执行中
		ReProcessDtlLog rePrDtlLog = new ReProcessDtlLog();
		rePrDtlLog.setNodeId(nodeId);
		rePrDtlLog.setStatus(processStatus);
		if(StringUtils.isNotEmpty(errorMsg)){
			rePrDtlLog.setErrorMsg(errorMsg);
		}
		return super.updateById(rePrDtlLog);
	}

	@Override
	public boolean updateGalleryExecing(String nodeId,String RetryNum,String progress) {
		//更新对账进度明细表 执行状态：执行中
		ReProcessDtlLog rePrDtlLog = new ReProcessDtlLog();
		rePrDtlLog.setNodeId(nodeId);
		rePrDtlLog.setReconDate(LocalDate.now());
		if(StringUtils.isNotEmpty(RetryNum)){
			rePrDtlLog.setRetryNum(RetryNum);
		}
		if(StringUtils.isNotEmpty(progress)){
			rePrDtlLog.setProgress(progress);
		}
		rePrDtlLog.setStatus(ReconProcessStatusEnum.EXECING.getCode());

		return super.updateById(rePrDtlLog);
	}

}
