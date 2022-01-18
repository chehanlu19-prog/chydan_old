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

package com.sunyard.woopay.service.account.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.account.dto.req.ApplyLogQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.ApplyLogQueryRespDto;

import java.util.List;

/**
 * 开户申请表
 *
 * @author daoq.c
 * @date 2021-11-23 21:23:16
 */
public interface AcctLogApplyService extends IService<AcctLogApply> {

    /**
     * 新增
     * @param acctLogApply
     * @return
     */
    Boolean insert(AcctLogApply acctLogApply);

    /**
     * 修改
     * @param acctLogApply
     * @return
     */
    Boolean update(AcctLogApply acctLogApply);

    /**
     * 再次提交
     * @param oldAcctLogApply
     * @param newAcctLogApply
     * @return
     */
    Boolean againInsert(AcctLogApply oldAcctLogApply, AcctLogApply newAcctLogApply);

    /**
     * 查询
     * @return
     */
    List<AcctLogApply> queryByNotFinishApplyStatus();

    /**
     * 批量查询
     * @param applyLogQueryReqDto
     * @return
     */
    List<ApplyLogQueryRespDto> batchQuery(ApplyLogQueryReqDto applyLogQueryReqDto);

    /**
     * 保存绑定卡信息
     * @param acctLogApply
     * @return
     */
    boolean saveBindCard(AcctLogApply acctLogApply);
}
