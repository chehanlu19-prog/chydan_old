package com.sunyard.woopay.service.account.handler.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.feign.OutAccountSystemApi;
import com.sunyard.woopay.service.account.handler.UserApplyHandler;
import com.sunyard.woopay.service.account.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/6 0006 17:58
 * @Description: TODO
 */
@Slf4j
@Service
public class UserApplyHandlerImpl implements UserApplyHandler {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private VAccountRouteUsrDefaultService vAccountRouteUsrDefaultService;

    @Autowired
    private VSettleAcctInfoService vSettleAcctInfoService;

    @Autowired
    private VMainBalanceAcctInfoService vMainBalanceAcctInfoService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VAccountApplyLogService vAccountApplyLogService;

    @Autowired
    private VUsrInfoService vUsrInfoService;

    @Autowired
    private VUserApplicationService vUserApplicationService;

    @Autowired
    private OutAccountSystemApi outAccountSystemApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initUserApply(VAccountApplyLog vAccountApplyLog, VSettleAcctInfo vSettleAcctInfo, VBalanceAcctInfo vBalanceAcctInfo, VAccountRouteUsrDefault vAccountRouteUsrDefault) {
        // 创建主账簿
        VMainBalanceAcctInfo vMainBalanceAcctInfo = createVMainbalanceAcct(vAccountApplyLog.getBizUsrId());
        // 创建电子账簿（子）
        vBalanceAcctInfo.setBalanceAcctId(vMainBalanceAcctInfo.getBalanceAcctId());
        vBalanceAcctInfoService.create(vBalanceAcctInfo);
        // 绑定账户
        vSettleAcctInfo.setSettleAcctId(sequence.nextNo());
        vSettleAcctInfoService.create(vSettleAcctInfo);
        // 创建用户（B2B场景）默认收款账户路由
        if(null != vAccountRouteUsrDefault){
            vAccountRouteUsrDefaultService.create(vAccountRouteUsrDefault);
        }
        // 更新进件流水
        vAccountApplyLogService.update(vAccountApplyLog);

        // 更新用户进件申请状态
        updateUserApplication(vAccountApplyLog);
        // 更新用户进件状态
        updateUsrInfo(vAccountApplyLog);
    }

    private void updateUsrInfo(VAccountApplyLog vAccountApplyLog){
        VUsrInfo vUsrInfo = new VUsrInfo();
        vUsrInfo.setApplyFlag(vAccountApplyLog.getStatus());
        LocalDateTime currentTime = LocalDateTime.now();
        vUsrInfo.setUpdatedTime(currentTime);
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("biz_usr_id", vAccountApplyLog.getBizUsrId());
        queryWrapper.eq("usr_type", vAccountApplyLog.getUserType());
        vUsrInfoService.update(vUsrInfo, queryWrapper);
    }

    private void updateUserApplication(VAccountApplyLog vAccountApplyLog){
        VUserApplication vUserApplication = vUserApplicationService.getOne(
                Wrappers.lambdaQuery(VUserApplication.class).eq(VUserApplication::getApplyId, vAccountApplyLog.getReqApplyId()));
        vUserApplication.setApplyResult(vAccountApplyLog.getStatus());
        vUserApplication.setAcctValidation(vAccountApplyLog.getAcctValidation());
        vUserApplication.setUpdatedTime(LocalDateTime.now());
        vUserApplicationService.updateById(vUserApplication);
    }

    /**
     * 创建用户主账簿
     * @param bizUsrId
     * @return
     */
    private VMainBalanceAcctInfo createVMainbalanceAcct(String bizUsrId) {

        // 创建电子账簿（主），校验是否已经创建过
        VMainBalanceAcctInfo vMainBalanceAcctInfo = vMainBalanceAcctInfoService
                .getOne(Wrappers.<VMainBalanceAcctInfo>lambdaQuery()
                        .eq(VMainBalanceAcctInfo::getBizUserId, bizUsrId));
        if(null == vMainBalanceAcctInfo){
            vMainBalanceAcctInfo = new VMainBalanceAcctInfo();
            vMainBalanceAcctInfo.setBizUserId(bizUsrId);
            String balanceAcctId = sequence.nextNo();
            vMainBalanceAcctInfo.setBalanceAcctId(balanceAcctId);
            vMainBalanceAcctInfo.setBalanceAcctNo("M"+balanceAcctId);
            vMainBalanceAcctInfoService.create(vMainBalanceAcctInfo);
        }
        return vMainBalanceAcctInfo;
    }

    @Override
    public ResponseDto cusApplyQuery(String applyId, String backRefApplyId) {
        try {
            // 组装请求参数
            CusApplyQueryProvideReqDto provideReqDto = new CusApplyQueryProvideReqDto();
            provideReqDto.setApplyId(applyId);
            provideReqDto.setBackApplyId(backRefApplyId);
            log.info("查询个人用户进件结果，参数：{}", JSONObject.toJSON(provideReqDto));

            // 调用个人用户进件结果查询
            ResponseDto responseDto = outAccountSystemApi.cusApplyQuery(provideReqDto, SecurityConstants.FROM_IN);
            log.info("查询个人用户进件结果，响应：{}", JSONObject.toJSON(responseDto));
            return responseDto;

        } catch (Exception e){
            log.error("查询个人用户进件结果，处理失败", e);
            throw new AccountException(AcctBusinessError.IDCARD_COPY_EMPTY);
        }
    }

    @Override
    public ResponseDto mchApplyQuery(String applyId, String backRefApplyId) {
        try {
            // 组装请求参数
            MchApplyQueryProvideReqDto provideReqDto = new MchApplyQueryProvideReqDto();
            provideReqDto.setApplyId(applyId);
            provideReqDto.setBackApplyId(backRefApplyId);
            log.info("查询二级商户进件结果，参数：{}", JSONObject.toJSON(provideReqDto));

            // 调用二级商户进件结果查询
            ResponseDto responseDto = outAccountSystemApi.mchApplyQuery(provideReqDto, SecurityConstants.FROM_IN);
            log.info("查询二级商户进件结果，响应：{}", JSONObject.toJSON(responseDto));
            return responseDto;

        } catch (Exception e){
            log.error("查询二级商户进件结果，处理失败", e);
            throw new AccountException(AcctBusinessError.IDCARD_COPY_EMPTY);
        }
    }

}
