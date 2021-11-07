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

import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.recon.dto.BillCreateRequestDto;

/**
 * 
 * 对账单文件服务
 * @author daoq.c
 * @date 2021-05-13 14:48:06
 */
public interface BillFileHandlerService {

    /**
     * 创建生成对账文件
     * @param bizSysInfo
     * @param billCreateRequestDto
     */
    void createBillFile(BizSysInfo bizSysInfo, BillCreateRequestDto billCreateRequestDto);
}
