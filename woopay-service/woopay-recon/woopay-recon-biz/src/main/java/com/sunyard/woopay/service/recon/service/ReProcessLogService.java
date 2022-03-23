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

package com.sunyard.woopay.service.recon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.ReProcessLog;

import java.util.Date;
import java.util.List;

/**
 * 对账进度表
 *
 * @author li.xiang
 * @date 2022-03-03 16:44:37
 */
public interface ReProcessLogService extends IService<ReProcessLog> {

	public List<ReProcessLog> queryGalleryReconData(String reconDate);

	void processLogStart(String startTime,String endTime,String billDate)throws Exception;

	void processLogBatchStart(List<Date> billDate);

	public boolean updateExecStatus(ReProcessLog reProcessLog, String status);

	List<ReProcessLog> queryOrderReconData(String reconDate, String billDate);
}
