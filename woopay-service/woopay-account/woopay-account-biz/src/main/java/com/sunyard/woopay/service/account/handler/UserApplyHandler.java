package com.sunyard.woopay.service.account.handler;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.entity.VAccountApplyLog;
import com.sunyard.woopay.service.account.entity.VAccountRouteUsrDefault;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.entity.VSettleAcctInfo;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/6 17:56
 * @Description: 用户进件
 */
public interface UserApplyHandler {

    /**
     * 初始化创建
     * 更新进件流水、创建电子账簿（主、子）、创建绑定账户
     * @param vAccountApplyLog
     * @param vSettleAcctInfo
     * @param vBalanceAcctInfo
     */
    void initUserApply(VAccountApplyLog vAccountApplyLog, VSettleAcctInfo vSettleAcctInfo, VBalanceAcctInfo vBalanceAcctInfo, VAccountRouteUsrDefault routeUsrDefault);

    /**
     * 个人用户进件查询
     * @param applyId
     * @param backRefApplyId
     */
    ResponseDto cusApplyQuery(String applyId, String backRefApplyId);

    /**
     * 二级商户进件查询
     * @param applyId
     * @param backRefApplyId
     */
    ResponseDto mchApplyQuery(String applyId, String backRefApplyId);
}
