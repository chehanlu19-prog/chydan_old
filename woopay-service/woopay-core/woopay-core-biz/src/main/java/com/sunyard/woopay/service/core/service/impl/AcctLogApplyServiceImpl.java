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
package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kuye.chydan.service.core.dto.req.AppliedMchInfoReqDto;
import com.kuye.chydan.service.core.dto.resp.AppliedMchInfoRespDto;
import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.mapper.AcctLogApplyMapper;
import com.sunyard.woopay.service.core.dto.req.ApplyLogQueryReqDto;
import com.sunyard.woopay.service.core.dto.resp.ApplyLogQueryRespDto;
import com.sunyard.woopay.service.core.service.AcctLogApplyService;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 开户申请表
 *
 * @author daoq.c
 * @date 2021-11-23 21:23:16
 */
@Service
public class AcctLogApplyServiceImpl extends ServiceImpl<AcctLogApplyMapper, AcctLogApply> implements AcctLogApplyService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private BankAcctBindInfoService bankAcctBindInfoService;

    @Override
    public Boolean insert(AcctLogApply acctLogApply) {
        // 生成主键
        String id = sequence.nextNo();
        acctLogApply.setApplyId(id);
        acctLogApply.setApplyStatus(AcctApplyStatusEnum.INIT.getCode());
        acctLogApply.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogApply.setUpdatedTime(currentTime);
        acctLogApply.setCreatedTime(currentTime);
        return super.save(acctLogApply);
    }

    @Override
    public Boolean update(AcctLogApply acctLogApply) {
        LocalDateTime currentTime = LocalDateTime.now();
        acctLogApply.setUpdatedTime(currentTime);
        return super.updateById(acctLogApply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean againInsert(AcctLogApply oldAcctLogApply, AcctLogApply newAcctLogApply) {
        // 伪删除上次申请记录
        LocalDateTime currentTime = LocalDateTime.now();
        oldAcctLogApply.setUpdatedTime(currentTime);
        oldAcctLogApply.setDeletedFlag(DeletedFlagEnum.DELETED.getCode());
        super.updateById(oldAcctLogApply);
        // 再次新增申请记录
        String id = sequence.nextNo();
        newAcctLogApply.setApplyId(id);
        newAcctLogApply.setApplyStatus(AcctApplyStatusEnum.INIT.getCode());
        newAcctLogApply.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
        newAcctLogApply.setCreatedTime(currentTime);
        newAcctLogApply.setUpdatedTime(currentTime);
        return super.save(newAcctLogApply);
    }

    @Override
    public List<AcctLogApply> queryByNotFinishApplyStatus() {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.notIn("apply_type", AcctOpenProcessEnum.IMAGE_COLLECT.getCode());
        queryWrapper.in("apply_status", AcctApplyStatusEnum.INIT.getCode(), AcctApplyStatusEnum.PROCESS.getCode(), AcctApplyStatusEnum.ACCEPT.getCode());
        queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
        return super.list(queryWrapper);
    }

    @Override
    public List<ApplyLogQueryRespDto> batchQuery(ApplyLogQueryReqDto applyLogQueryReqDto) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.in("blng_src_id", applyLogQueryReqDto.getBlngSrcId());
        queryWrapper.in("blng_src_tp", applyLogQueryReqDto.getBlngSrcTp());
        queryWrapper.in("gallery_id", applyLogQueryReqDto.getGalleryId());
        queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
        List<AcctLogApply> acctLogApplyList = super.list(queryWrapper);

        List<ApplyLogQueryRespDto> applyLogQueryRespDtos = new ArrayList<>();
        for (AcctLogApply acctLogApply : acctLogApplyList) {
            ApplyLogQueryRespDto respDto = new ApplyLogQueryRespDto();
            BeanUtils.copyProperties(applyLogQueryReqDto, respDto);
            BeanUtils.copyProperties(acctLogApply, respDto);
            // 根据状态，返回提示信息
            if (StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())) {
                respDto.setApplyMsg("操作申请成功");
            } else if(StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.ACCEPT.getCode())){
                respDto.setApplyMsg("操作受理成功");
            } else {
                // 申请结果描述
                JSONObject jsonObject = JSONUtil.parseObj(acctLogApply.getGalleryBackData());
                String applyMsg = jsonObject.getStr("msg");
                if (StringUtils.isEmpty(applyMsg)) {
                    applyMsg = JSONUtil.parseObj(jsonObject.getStr("data")).getStr("responseMessage");
                }
				//增加处理失败，没有响应描述的情况
				if(StringUtils.isEmpty(applyMsg) && StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.FAILED.getCode())){
					applyMsg = AcctApplyStatusEnum.FAILED.getMsg();
				}
                respDto.setApplyMsg(applyMsg);
                // 通知结果描述
                JSONObject jsonObject1 = JSONUtil.parseObj(acctLogApply.getGalleryBackOtherData());
                String notifyMsg = JSONUtil.parseObj(jsonObject1.getStr("messageData")).getStr("responseMessage");
                respDto.setNotifyMsg(notifyMsg);
            }
            applyLogQueryRespDtos.add(respDto);
        }
        return applyLogQueryRespDtos;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBindCard(AcctLogApply acctLogApply) {
        // 更新绑卡流水为成功
        this.update(acctLogApply);
        BankAcctBindInfo bankAcctBindInfo = new BankAcctBindInfo();
        bankAcctBindInfo.setBindLogId(acctLogApply.getGalleryBackId());
        // 提现绑卡
        bankAcctBindInfo.setBindType("0");
        bankAcctBindInfo.setBlngSrcTp(acctLogApply.getBlngSrcTp());
        bankAcctBindInfo.setBlngSrcId(acctLogApply.getBlngSrcId());
        bankAcctBindInfo.setBlngSrcName(acctLogApply.getBlngSrcName());
        bankAcctBindInfo.setGalleryId(acctLogApply.getGalleryId());
        JSONObject applyData = JSONUtil.parseObj(acctLogApply.getApplyData());
        bankAcctBindInfo.setBankId(applyData.getJSONObject("bindBankCardInfo").getStr("bankCode"));
        bankAcctBindInfo.setBankName(applyData.getJSONObject("bindBankCardInfo").getStr("bankName"));
        bankAcctBindInfo.setBankAcctNo(applyData.getJSONObject("bindBankCardInfo").getStr("bankAcctNo"));
        bankAcctBindInfo.setBankAcctName(applyData.getJSONObject("bindBankCardInfo").getStr("name"));
        bankAcctBindInfo.setBankPhone(applyData.getJSONObject("bindBankCardInfo").getStr("bankPhoneNumber"));
        bankAcctBindInfo.setCardType("10");
        bankAcctBindInfo.setBindStatus("0");
        LocalDateTime now = LocalDateTime.now();
        bankAcctBindInfo.setCreatedTime(now);
        bankAcctBindInfo.setUpdatedTime(now);
        // 插入绑定银行账户
        return bankAcctBindInfoService.save(bankAcctBindInfo);
    }
}
