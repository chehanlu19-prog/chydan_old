package com.sunyard.woopay.service.account.service.impl.trade;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.BaseRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.issue.trade.ImmediateReceiptIssueReqDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.ParamError;
import com.sunyard.woopay.service.account.handler.DepositAcctHandler;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.service.VAcctRechargeDetailLogService;
import com.sunyard.woopay.service.account.service.VAcctRechargeLogService;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import com.sunyard.woopay.service.calc.entity.BizSysInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 即时到账支付交易记账
 */
@Slf4j
@Service("payImmediateCombinedService")
public class PayImmediateCombinedServiceImpl extends AbstractCommonReqService<ImmediateReceiptIssueReqDto>{

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private DepositAcctHandler acctHandler;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VAcctRechargeDetailLogService vAcctRechargeDetailLogService;

    @Override
    public void bizValidate(ImmediateReceiptIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始-》业务校验");
        // 校验记账主流水
        VAcctLog vAcctLog = verifyAcctLogImmediateReceipt(reqDto, context);
        if(null == vAcctLog){
            // 校验业务系统
            BizSysInfo bizSysInfo = verifyBizSys(reqDto.getBizSysId(), context);
            // 获取账户路由编号
            String accountRouteId = queryAcctRouteId(bizSysInfo, reqDto.getBizSysId(), reqDto.getBizUsrId());
            // 校验账户路由
            VAccountRouteInfo vAccountRouteInfo = verifyAccountRoute(accountRouteId, context);
            // 校验外部账户系统
            verifyAccountSystem(vAccountRouteInfo.getAccountSysId(), context);
            // 校验用户电子账簿
            verifyBalanceAcct(reqDto.getBizUsrId(), vAccountRouteInfo.getAccountSysId(), context);
        }
    }

    @Override
    public ResponseDto doBiz(ImmediateReceiptIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始-》业务处理");
        // 缓存数据
        VAccountSystemInfo vAccountSystemInfo = (VAccountSystemInfo)context.get("vAccountSystemInfo");
        VAccountRouteInfo vAccountRouteInfo = (VAccountRouteInfo)context.get("vAccountRouteInfo");
        VAcctLog vAcctLog = (VAcctLog)context.get("vAcctLog");

        // 及时到账记账明细
        List<VAcctRechargeLog> vAcctRechargeLogs = new ArrayList<>();
        // 及时到账记账明细详情
        List<VAcctRechargeDetailLog> vAcctRechargeDetailLogs = new ArrayList<>();
        if(null != vAcctLog){
            // 查询即时到账交易记账明细流水
            vAcctRechargeLogs = vAcctRechargeLogService.list(
                    Wrappers.lambdaQuery(VAcctRechargeLog.class)
                            .eq(VAcctRechargeLog::getAcctId, vAcctLog.getAcctId()));
            vAcctRechargeDetailLogs = buildAcctRechargeDetailLog(vAcctRechargeLogs);
            vAcctRechargeDetailLogService.saveBatch(vAcctRechargeDetailLogs);
        }else {
            vAcctLog = buildAcctLog(reqDto, vAccountRouteInfo);
            vAcctRechargeLogs = buildVacctRechargeLog(reqDto, vAccountSystemInfo, vAcctLog);
            vAcctRechargeDetailLogs = buildAcctRechargeDetailLog(vAcctRechargeLogs);
            log.info("保存即时到账交易记账流水");
            acctHandler.precreate(vAcctLog, vAcctRechargeLogs, vAcctRechargeDetailLogs);
        }

        log.info("异步执行即时到账交易记账");
        acctHandler.combinedDepositAsync(vAcctRechargeDetailLogs, vAcctRechargeLogs, vAcctLog);

        BaseRespContentDto baseRespContentDto = new BaseRespContentDto();
        baseRespContentDto.setResult(true);
        baseRespContentDto.setResultMsg("即时到账交易记账已受理");
        return ResponseDto.successResp(baseRespContentDto);
    }

    private List<VAcctRechargeDetailLog> buildAcctRechargeDetailLog(List<VAcctRechargeLog> vAcctRechargeLogs) {
        List<VAcctRechargeDetailLog> list = vAcctRechargeLogs
                .stream()
                .map(obj ->  {
                    VAcctRechargeDetailLog vAcctRechargeDetailLog = new VAcctRechargeDetailLog();
                    BeanUtils.copyProperties(obj, vAcctRechargeDetailLog);
                    vAcctRechargeDetailLog.setId(sequence.nextNo());
                    vAcctRechargeDetailLog.setAcctDate(DateUtils.getDate());
                    return vAcctRechargeDetailLog;
        }).collect(Collectors.toList());
        return list;
    }

    /**
     * 组装及时到账交易数据
     * @param reqDto
     * @param vAccountSystemInfo
     * @param vAcctLog
     * @return
     */
    private List<VAcctRechargeLog> buildVacctRechargeLog(ImmediateReceiptIssueReqDto reqDto, VAccountSystemInfo vAccountSystemInfo, VAcctLog vAcctLog) {
        List<VAcctRechargeLog> vAcctRechargeLogs = reqDto.getDepositReqParams()
                .stream()
                .map(obj -> {
                    VAcctRechargeLog vAcctRechargeLog = new VAcctRechargeLog();
                    BeanUtils.copyProperties(reqDto, VAcctRechargeLog.class);

                    vAcctRechargeLog.setAcctRechargeId(sequence.nextNo());
                    vAcctRechargeLog.setAcctId(vAcctLog.getAcctId());
                    vAcctRechargeLog.setBizSysId(reqDto.getBizSysId());
                    vAcctRechargeLog.setBizUsrId(reqDto.getBizUsrId());
                    vAcctRechargeLog.setSrcTransId(obj.getSrcMchTransId());
                    vAcctRechargeLog.setAmount(obj.getAmount());
                    vAcctRechargeLog.setActualAmount(obj.getActualAmount());
                    vAcctRechargeLog.setFeeAmount(obj.getFeeAmount());
                    vAcctRechargeLog.setRefundCnt(0);
                    vAcctRechargeLog.setRefundAmount(BigDecimal.ZERO);
                    // 获取平台付款电子账簿ID、外部账户系统付款电子账簿ID
                    VBalanceAcctInfo vBalanceAcctInfo1 = vBalanceAcctInfoService.getOne(
                            Wrappers.<VBalanceAcctInfo>lambdaQuery()
                                    .eq(VBalanceAcctInfo::getRefSysId, vAccountSystemInfo.getAccountSysId())
                                    .eq(VBalanceAcctInfo::getBizUserId, reqDto.getBizUsrId()));
                    vAcctRechargeLog.setBalanceAcctId(vBalanceAcctInfo1.getSubBalanceAcctId());
                    vAcctRechargeLog.setRefBalanceAcctId(vBalanceAcctInfo1.getRefBalanceAcctId());
                    vAcctRechargeLog.setGateBankId(obj.getGateBankId());
                    vAcctRechargeLog.setGateChnId(vAcctLog.getGateChnId());
                    vAcctRechargeLog.setAcctRouteId(vAcctLog.getAcctRouteId());
                    if(null == obj.getExtra()){
                        // 缺少扩展参数
                        throw new ParamValidateMissException(ParamError.MUST_EXTRA_PARAMS);
                    }
                    // 扩展参数
                    vAcctRechargeLog.setExtra(JSONObject.toJSONString(obj.getExtra()));
                    // 状态标识位
                    vAcctRechargeLog.setArrivalFlag(ArrivalFlagEnum.NO.getCode());
                    vAcctRechargeLog.setAllocationFlag(AllocationFlagEnum.NO.getCode());
                    vAcctRechargeLog.setRetryFlag(RetryFlagEnum.NO.getCode());
                    vAcctRechargeLog.setNotifyFlag(IsNotifyFlagEnum.NO.getCode());
                    vAcctRechargeLog.setBackSeqId(reqDto.getBackSeqId());
                    vAcctRechargeLog.setBackSeqTime(reqDto.getBackSeqTime());
                    // 初始状态
                    vAcctRechargeLog.setStatus(AcctStatusEnum.INIT.getCode());
                    LocalDateTime currentTime = LocalDateTime.now();
                    vAcctRechargeLog.setCreatedTime(currentTime);
                    vAcctRechargeLog.setUpdatedTime(currentTime);
                    vAcctRechargeLog.setAcctDate(DateUtils.getDate());
                    return vAcctRechargeLog;
                }).collect(Collectors.toList());
        return vAcctRechargeLogs;
    }

    /**
     * 组装记账主单流水
     * @param reqDto
     * @param vAccountRouteInfo
     * @return
     */
    public VAcctLog buildAcctLog(ImmediateReceiptIssueReqDto reqDto, VAccountRouteInfo vAccountRouteInfo){
        // 处理数据
        VAcctLog vAcctLog = BeanUtils.copyProperties(reqDto, VAcctLog.class);
        vAcctLog.setAcctId(sequence.nextNo());
        vAcctLog.setAcctType(AcctTypeEnum.IMMEDIATE.getCode());
        vAcctLog.setChnBackId(reqDto.getBackSeqId());
        vAcctLog.setChnBackTime(reqDto.getBackSeqTime());
        vAcctLog.setGateBankId(reqDto.getGateBankId());
        vAcctLog.setGateChnId(reqDto.getGateChnId());
        // 添加账户路由编号
        vAcctLog.setAcctRouteId(vAccountRouteInfo.getAccountRouteId());
        vAcctLog.setAcctDate(DateUtils.getDate());
        return vAcctLog;
    }
}
