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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.po.OrderLogRepayQueryDto;
import com.sunyard.woopay.service.recon.dto.req.ReProcessReqDto;
import com.sunyard.woopay.service.recon.dto.resp.ReProcessRespDto;
import com.sunyard.woopay.service.recon.entity.ReProcessDtlLog;
import com.sunyard.woopay.service.recon.mapper.ReProcessDtlLogMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 对账节点明细表
 *
 * @author wd
 * @date 2022-03-04 15:22:43
 */
public interface ReProcessDtlLogService extends IService<ReProcessDtlLog> {

	IPage<ReProcessRespDto> queryReprocessList(Page page, @Param("orderLogPay") ReProcessReqDto reProcessReqDto);

}
