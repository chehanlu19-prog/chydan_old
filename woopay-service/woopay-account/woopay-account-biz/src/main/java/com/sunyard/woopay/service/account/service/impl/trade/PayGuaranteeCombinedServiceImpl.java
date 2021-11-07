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
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeReceiptIssueReqDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.ParamError;
import com.sunyard.woopay.service.account.handler.GuaranteeAcctHandler;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.service.VAcctConsumeDetailLogService;
import com.sunyard.woopay.service.account.service.VAcctConsumeLogService;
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
 * @Description: 担保支付交易记账
 */
@Slf4j
@Service("payGuaranteeCombinedService")
public class PayGuaranteeCombinedServiceImpl extends AbstractCommonReqService<GuaranteeReceiptIssueReqDto>{

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private GuaranteeAcctHandler acctHandler;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctConsumeDetailLogService vAcctConsumeDetailLogService;

    @Override
    public void bizValidate(GuaranteeReceiptIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始进行业务校验");
        VAcctLog vAcctLog = verifyAcctLogGuaranteeReceipt(reqDto, context);
        if (null == vAcctLog){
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
    public ResponseDto doBiz(GuaranteeReceiptIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始进行处理业务");
        // 缓存数据
        VAccountSystemInfo vAccountSystemInfo = (VAccountSystemInfo)context.get("vAccountSystemInfo");
        VAccountRouteInfo vAccountRouteInfo = (VAccountRouteInfo)context.get("vAccountRouteInfo");
        VAcctLog vAcctLog = (VAcctLog)context.get("vAcctLog");

        List<VAcctConsumeLog> vAcctConsumeLogs = new ArrayList<>();
        List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs = new ArrayList<>();
        if (null != vAcctLog){
             vAcctConsumeLogs = vAcctConsumeLogService.list(
                    Wrappers.<VAcctConsumeLog>lambdaQuery()
                            .eq(VAcctConsumeLog::getAcctId, vAcctLog.getAcctId()));
            log.info("组建记账流水数据");
            vAcctConsumeDetailLogs = buildVacctConsumeDetailLog(vAcctConsumeLogs);
            log.info("保存担保交易记账流水");
            vAcctConsumeDetailLogService.saveBatch(vAcctConsumeDetailLogs);

        } else {
            log.info("组建记账流水数据");
            vAcctLog = buildAcctLog(reqDto, vAccountRouteInfo.getAccountRouteId());
            vAcctConsumeLogs = buildVacctConsumeLog(reqDto, vAcctLog, vAccountSystemInfo);
            vAcctConsumeDetailLogs = buildVacctConsumeDetailLog(vAcctConsumeLogs);
            log.info("保存担保交易记账流水");
            acctHandler.precreate(vAcctLog, vAcctConsumeLogs, vAcctConsumeDetailLogs);
        }

        log.info("异步执行担保交易记账");
        acctHandler.combinedGuaranteeAsync(vAcctConsumeDetailLogs, vAcctConsumeLogs, vAcctLog);

        // 返回告知已受理
        BaseRespContentDto baseRespContentDto = new BaseRespContentDto();
        baseRespContentDto.setResult(true);
        baseRespContentDto.setResultMsg("担保交易记账已受理");
        return ResponseDto.successResp(baseRespContentDto);
    }

    /**
     * 创建记账明细流水
     * @param vAcctConsumeLogs
     * @return
     */
    private List<VAcctConsumeDetailLog> buildVacctConsumeDetailLog(List<VAcctConsumeLog> vAcctConsumeLogs) {
        List<VAcctConsumeDetailLog> vAcctConsumeDetailLogs = vAcctConsumeLogs
                .stream()
                .map(obj ->{
                    VAcctConsumeDetailLog vAcctConsumeDetailLog = new VAcctConsumeDetailLog();
                    BeanUtils.copyProperties(obj, vAcctConsumeDetailLog);
                    vAcctConsumeDetailLog.setId(sequence.nextNo());
                    vAcctConsumeDetailLog.setAcctDate(DateUtils.getDate());
                    return vAcctConsumeDetailLog;
        }).collect(Collectors.toList());
        return vAcctConsumeDetailLogs;
    }

    /**
     * 组装担保下单数据
     * @param reqDto
     * @param vAcctLog
     * @param vAccountSystemInfo
     * @return
     */
    private List<VAcctConsumeLog> buildVacctConsumeLog(GuaranteeReceiptIssueReqDto reqDto, VAcctLog vAcctLog, VAccountSystemInfo vAccountSystemInfo) {
        // 处理商户子单数据，转换集合
        List<VAcctConsumeLog> vAcctConsumeLogs = reqDto.getGuaranteePaymentParams()
            .stream()
            .map(obj -> {
                // 转化
                VAcctConsumeLog vAcctConsumeLog = new VAcctConsumeLog();
                BeanUtils.copyProperties(obj, vAcctConsumeLog);
                vAcctConsumeLog.setAcctId(vAcctLog.getAcctId());
                vAcctConsumeLog.setAcctConsumeId(sequence.nextNo());
                vAcctConsumeLog.setBizSysId(vAcctLog.getBizSysId());
                vAcctConsumeLog.setBizUsrId(obj.getBizUsrId());
                vAcctConsumeLog.setGateBankId(obj.getGateBankId());
                vAcctConsumeLog.setGateChnId(vAcctLog.getGateChnId());
                vAcctConsumeLog.setAcctRouteId(vAcctLog.getAcctRouteId());
                vAcctConsumeLog.setSrcTransId(obj.getSrcMchTransId());
                vAcctConsumeLog.setAmount(obj.getAmount());
                vAcctConsumeLog.setFeeAmount(obj.getFeeAmount());
                vAcctConsumeLog.setActualAmount(obj.getActualAmount());
                vAcctConsumeLog.setRefundCnt(0);
                vAcctConsumeLog.setRefundAmount(BigDecimal.ZERO);
                vAcctConsumeLog.setArrivalFlag(ArrivalFlagEnum.NO.getCode());
                vAcctConsumeLog.setAllocationFlag(AllocationFlagEnum.NO.getCode());
                vAcctConsumeLog.setConfirmFlag(ConfirmFlagEnum.NO.getCode());
                vAcctConsumeLog.setRetryFlag(RetryFlagEnum.NO.getCode());
                vAcctConsumeLog.setNotifyFlag(IsNotifyFlagEnum.NO.getCode());
                if(null == obj.getExtra()){
                    // 缺少扩展参数
                    throw new ParamValidateMissException(ParamError.MUST_EXTRA_PARAMS);
                }
                // 扩展参数
                vAcctConsumeLog.setExtra(JSONObject.toJSONString(obj.getExtra()));
                // 获取平台付款电子账簿ID、外部账户系统付款电子账簿ID
                VBalanceAcctInfo vBalanceAcctInfo1 = vBalanceAcctInfoService
                        .getOne(Wrappers.<VBalanceAcctInfo>lambdaQuery()
                                .eq(VBalanceAcctInfo::getRefSysId, vAccountSystemInfo.getAccountSysId())
                                .eq(VBalanceAcctInfo::getBizUserId, reqDto.getBizUsrId()));
                vAcctConsumeLog.setPayBalanceAcctId(vBalanceAcctInfo1.getSubBalanceAcctId());
                vAcctConsumeLog.setRefPayBalanceAcctId(vBalanceAcctInfo1.getRefBalanceAcctId());
                // 获取平台收款电子账簿ID、外部账户系统收款电子账簿ID
                VBalanceAcctInfo vBalanceAcctInfo2 = vBalanceAcctInfoService
                        .getOne(Wrappers.<VBalanceAcctInfo>lambdaQuery()
                                .eq(VBalanceAcctInfo::getRefSysId, vAccountSystemInfo.getAccountSysId())
                                .eq(VBalanceAcctInfo::getBizUserId, obj.getBizUsrId()));
                vAcctConsumeLog.setRecvBalanceAcctId(vBalanceAcctInfo2.getSubBalanceAcctId());
                vAcctConsumeLog.setRefRecvBalanceAcctId(vBalanceAcctInfo2.getRefBalanceAcctId());
                // 初始状态
                vAcctConsumeLog.setStatus(AcctStatusEnum.INIT.getCode());
                LocalDateTime currentTime = LocalDateTime.now();
                vAcctConsumeLog.setCreatedTime(currentTime);
                vAcctConsumeLog.setUpdatedTime(currentTime);
                vAcctConsumeLog.setAcctDate(DateUtils.getDate());
                return vAcctConsumeLog;

        }).collect(Collectors.toList());
        return vAcctConsumeLogs;
    }


    /**
     * 组装记账主单流水
     * @param reqDto
     * @param accountRouteId
     * @return
     */
    public VAcctLog buildAcctLog(GuaranteeReceiptIssueReqDto reqDto, String accountRouteId){
        // 处理数据
        VAcctLog vAcctLog = BeanUtils.copyProperties(reqDto, VAcctLog.class);
        vAcctLog.setAcctId(sequence.nextNo());
        vAcctLog.setAcctType(AcctTypeEnum.GUARANTEE.getCode());
        vAcctLog.setChnBackId(reqDto.getBackSeqId());
        vAcctLog.setChnBackTime(reqDto.getBackSeqTime());
        vAcctLog.setGateBankId(reqDto.getGateBankId());
        vAcctLog.setGateChnId(reqDto.getGateChnId());
        // 添加账户路由编号
        vAcctLog.setAcctRouteId(accountRouteId);
        vAcctLog.setAcctDate(DateUtils.getDate());
        return vAcctLog;
    }
}
