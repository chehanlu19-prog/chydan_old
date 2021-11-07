package com.sunyard.woopay.service.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.service.report.entity.BizSysGateBankInfo;
import com.sunyard.woopay.service.report.mapper.BizSysGateBankInfoMapper;
import com.sunyard.woopay.service.report.service.BizSysGateBankInfoService;
import org.springframework.stereotype.Service;

/**
 * 网关银行表
 *
 * @author pigx code generator
 * @date 2021-02-01 14:39:47
 */
@Service
public class BizSysGateBankInfoServiceImpl extends ServiceImpl<BizSysGateBankInfoMapper, BizSysGateBankInfo> implements BizSysGateBankInfoService {

    @Override
    public BizSysGateBankInfo getOne(String bizSysId, String bizType, String gateBankId) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("biz_sys_id",bizSysId);
        queryWrapper.eq("gate_bank_id",gateBankId);
        queryWrapper.eq("biz_type",bizType);
        return getOne(queryWrapper);
    }
}
