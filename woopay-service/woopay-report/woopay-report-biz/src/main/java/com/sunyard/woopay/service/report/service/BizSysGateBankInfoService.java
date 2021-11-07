package com.sunyard.woopay.service.report.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sunyard.woopay.service.report.entity.BizSysGateBankInfo;

/**
 * 网关银行表
 *
 * @author pigx code generator
 * @date 2021-02-01 14:39:47
 */
public interface BizSysGateBankInfoService extends IService<BizSysGateBankInfo> {

    BizSysGateBankInfo getOne(String bizSysId, String bizType, String gateBankId);
}
