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

package com.sunyard.woopay.service.calc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.calc.dto.BizSysInfoDto;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import com.sunyard.woopay.service.calc.entity.BizSysSecretKeyConf;

import java.util.List;

/**
 * 业务系统信息表
 *
 * @author zhangxin
 * @date 2020-12-21 10:08:36
 */
public interface BizSysInfoService extends IService<BizSysInfo> {

    /**
     * 根据系统编号查询业务系统信息
     *
     * @param bizSysId
     * @return
     */
    BizSysInfo findOne(String bizSysId);

    /**
     * 根据业务系统编号及签名类型查询秘钥信息
     * @param bizSysId
     * @param signType
     * @return
     */
    BizSysSecretKeyConf findSecretKey(String bizSysId, String signType);

    /**
     * 查询业务系统，参数条件为空，默认查询所有
     * @param bizSysId
     * @return
     */
    List<BizSysInfo> findBizSysByEvent(String bizSysId, String eventType);

    /**
     * 查询业务系统及开通支付通道配置
     * @param bizSysId
     * @return
     */
    List<BizSysInfoDto> findBizSysAndChannel(String bizSysId);
}
