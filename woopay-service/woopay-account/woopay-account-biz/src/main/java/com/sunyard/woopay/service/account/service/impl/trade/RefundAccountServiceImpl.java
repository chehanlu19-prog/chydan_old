package com.sunyard.woopay.service.account.service.impl.trade;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.BaseRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.issue.trade.RefundIssueReqDto;
import com.sunyard.woopay.service.account.entity.*;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.handler.RefundAcctHandler;
import com.sunyard.woopay.service.account.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 退款下账
 */
@Slf4j
@Service("refundAccountService")
public class RefundAccountServiceImpl extends AbstractCommonReqService<RefundIssueReqDto>{

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private VAcctLogService vAcctLogService;

    @Autowired
    private VAcctSumInfoService vAcctSumInfoService;

    @Autowired
    private RefundAcctHandler refundAcctHandler;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRefundLogService vAcctRefundLogService;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    @Autowired
    private VGuaranteeConfirmLogService vGuaranteeConfirmLogService;

    /**
     * 业务校验
     * @param reqDto
     * @param context
     */
    @Override
    public void bizValidate(RefundIssueReqDto reqDto, Map<String, Object> context) {

        log.info("开始进行业务校验");
        // 校验原支付记账流水
        VAcctLog vAcctLog = verifyOrigAcctLog(reqDto, context);

        // 校验当日退款金额是否大于支付金额
        verifyPlatAmout(DateUtils.getDate(), reqDto.getAmount());

        // 校验记账流水明细、是否已完成退款下账
        if(StringUtils.equals(vAcctLog.getAcctType(), AcctTypeEnum.GUARANTEE.getCode())){
            // 校验原支付记账明细流水
            verifyConsumeOrder(vAcctLog, reqDto, context);
            // 校验退款流水
            verifyRefundOrdLog(reqDto, context);

        } else if(StringUtils.equals(vAcctLog.getAcctType(), AcctTypeEnum.IMMEDIATE.getCode())){
            // 校验原支付记账明细流水
            verifyRechargeOrder(vAcctLog, reqDto, context);
            // 校验退款流水
            verifyRefundOrdLog(reqDto, context);
        }
    }

    /**
     * 业务处理
     * @param reqDto
     * @param context
     * @return
     */
    @Override
    public ResponseDto doBiz(RefundIssueReqDto reqDto, Map<String, Object> context) {

        log.info("开始进行处理业务");
        VAcctLog vAcctLog = (VAcctLog) context.get("vAcctLog");
        VAcctRechargeLog vAcctRechargeLog = (VAcctRechargeLog) context.get("vAcctRechargeLog");
        VAcctConsumeLog vAcctConsumeLog = (VAcctConsumeLog) context.get("vAcctConsumeLog");
        VAcctRefundLog vAcctRefundLog = (VAcctRefundLog) context.get("vAcctRefundLog");
        VAcctRefundRechargeLog vAcctRefundRechargeLog = (VAcctRefundRechargeLog) context.get("vAcctRefundRechargeLog");
        VAcctRefundConsumeLog vAcctRefundConsumeLog = (VAcctRefundConsumeLog) context.get("vAcctRefundConsumeLog");

        // 根据原记账交易类型，发起进行退款处理
        switch (AcctTypeEnum.get(vAcctLog.getAcctType())){
            case GUARANTEE:
                if(null == vAcctRefundLog){
                    log.info("创建退款下账流水（担保支付交易）");
                    vAcctRefundLog = buildVacctRefundLog(reqDto, vAcctLog, vAcctConsumeLog.getFeeAmount());
                    vAcctRefundConsumeLog = buildVacctRefundConsumeLog(vAcctConsumeLog, vAcctRefundLog, reqDto);
                    // 新增退款下账流水
                    refundAcctHandler.precreateRefund(vAcctRefundLog, vAcctRefundConsumeLog);
                }
                log.info("异步执行处理退款下账（担保支付交易）");
                refundAcctHandler.refundHandlerAsync(vAcctRefundLog, vAcctRefundConsumeLog, vAcctLog, vAcctConsumeLog);
                break;

            case IMMEDIATE:
                if(null == vAcctRefundLog){
                    log.info("创建退款下账流水（及时到账交易）");
                    vAcctRefundLog = buildVacctRefundLog(reqDto, vAcctLog, vAcctRechargeLog.getFeeAmount());
                    vAcctRefundRechargeLog = buildVacctRefundRecharge(vAcctRefundLog, vAcctRechargeLog);
                    // 创建退款下账主单流水
                    refundAcctHandler.precreateRefund(vAcctRefundLog, vAcctRefundRechargeLog);
                }
                log.info("异步执行处理退款下账（及时到账交易）");
                refundAcctHandler.refundHandlerAsync(vAcctRefundLog, vAcctRefundRechargeLog, vAcctLog, vAcctRechargeLog);
                break;
            default:
                break;
        }

        BaseRespContentDto baseRespContentDto = new BaseRespContentDto();
        baseRespContentDto.setResult(true);
        baseRespContentDto.setResultMsg("退款下账已受理");
        // 同步应答返回响应
        return ResponseDto.successResp(baseRespContentDto);
    }

    /**
     * 组装退款担保下单明细数据
     * @param vAcctConsumeLog
     * @param vAcctRefundLog
     * @param reqDto
     * @return
     */
    private VAcctRefundConsumeLog buildVacctRefundConsumeLog(VAcctConsumeLog vAcctConsumeLog, VAcctRefundLog vAcctRefundLog, RefundIssueReqDto reqDto){
        VAcctRefundConsumeLog vAcctRefundConsumeLog = null;
        if(StringUtils.equals(vAcctConsumeLog.getConfirmFlag(), ConfirmFlagEnum.YES.getCode())){
            // 如果订单已经担保确认，退款需拿担保确认单流水
            VGuaranteeConfirmLog vGuaranteeConfirmLog = vGuaranteeConfirmLogService
                    .getOne(Wrappers.<VGuaranteeConfirmLog>lambdaQuery()
                            .eq(VGuaranteeConfirmLog::getBizSysId, reqDto.getBizSysId())
                            .eq(VGuaranteeConfirmLog::getConfirmOrderId, reqDto.getSrcMchTransId()));
            vAcctRefundConsumeLog = buildVacctRefundConsumeConfirm(vAcctRefundLog, vGuaranteeConfirmLog, vAcctConsumeLog);
        }else {
            vAcctRefundConsumeLog = buildVacctRefundConsume(vAcctRefundLog, vAcctConsumeLog);
        }
        vAcctRefundConsumeLog.setAcctDate(DateUtils.getDate());
        return vAcctRefundConsumeLog;
    }


    /**
     * 退款明细（担保下单）
     * @param vacctRefundLog
     * @param vAcctConsumeLog
     * @return
     */
    private VAcctRefundConsumeLog buildVacctRefundConsume(VAcctRefundLog vacctRefundLog, VAcctConsumeLog vAcctConsumeLog) {
        VAcctRefundConsumeLog refundConsumeLog = new VAcctRefundConsumeLog();
        refundConsumeLog.setRefundConsumeId(sequence.nextNo());
        refundConsumeLog.setRefundId(vacctRefundLog.getRefundId());
        refundConsumeLog.setOriRefBackId(vAcctConsumeLog.getRefBackId());
        refundConsumeLog.setSrcTransId(vAcctConsumeLog.getSrcTransId());
        refundConsumeLog.setBackSeqId(vAcctConsumeLog.getBackSeqId());
        refundConsumeLog.setAmount(vacctRefundLog.getAmount());
        refundConsumeLog.setBizSysId(vacctRefundLog.getBizSysId());
        refundConsumeLog.setBizUsrId(vacctRefundLog.getBizUsrId());
        refundConsumeLog.setAcctId(vAcctConsumeLog.getAcctId());
        refundConsumeLog.setAcctConsumeId(vAcctConsumeLog.getAcctConsumeId());
        return refundConsumeLog;
    }

    /**
     * 退款明细（担保下单确认）
     * @param vacctRefundLog
     * @param vAcctConsumeLog
     * @return
     */
    private VAcctRefundConsumeLog buildVacctRefundConsumeConfirm(VAcctRefundLog vacctRefundLog, VGuaranteeConfirmLog vGuaranteeConfirmLog, VAcctConsumeLog vAcctConsumeLog) {
        VAcctRefundConsumeLog refundConsumeLog = new VAcctRefundConsumeLog();
        refundConsumeLog.setRefundConsumeId(sequence.nextNo());
        refundConsumeLog.setRefundId(vacctRefundLog.getRefundId());
        refundConsumeLog.setOriRefBackId(vGuaranteeConfirmLog.getRefBackId());
        refundConsumeLog.setSrcTransId(vAcctConsumeLog.getSrcTransId());
        refundConsumeLog.setBackSeqId(vAcctConsumeLog.getBackSeqId());
        refundConsumeLog.setAmount(vacctRefundLog.getAmount());
        refundConsumeLog.setBizSysId(vacctRefundLog.getBizSysId());
        refundConsumeLog.setBizUsrId(vacctRefundLog.getBizUsrId());
        refundConsumeLog.setAcctId(vAcctConsumeLog.getAcctId());
        refundConsumeLog.setAcctConsumeId(vAcctConsumeLog.getAcctConsumeId());
        return refundConsumeLog;
    }

    /**
     * 退款明细（支付充值）
     * @param vacctRefundLog
     * @param vAcctRechargeLog
     * @return
     */
    private VAcctRefundRechargeLog buildVacctRefundRecharge(VAcctRefundLog vacctRefundLog, VAcctRechargeLog vAcctRechargeLog) {
        VAcctRefundRechargeLog refundRechargeLog = new VAcctRefundRechargeLog();
        refundRechargeLog.setRefundRechargeId(sequence.nextNo());
        refundRechargeLog.setRefundId(vacctRefundLog.getRefundId());
        // 通道侧返回的记账流水号
        refundRechargeLog.setOriRefBackId(vAcctRechargeLog.getRefBackId());
        refundRechargeLog.setBizSysId(vacctRefundLog.getBizSysId());
        refundRechargeLog.setBizUsrId(vacctRefundLog.getBizUsrId());
        refundRechargeLog.setAmount(vacctRefundLog.getAmount());
        refundRechargeLog.setSrcTransId(vAcctRechargeLog.getSrcTransId());
        refundRechargeLog.setBackSeqId(vAcctRechargeLog.getBackSeqId());
        refundRechargeLog.setAcctDate(DateUtils.getDate());
        refundRechargeLog.setAcctId(vAcctRechargeLog.getAcctId());
        refundRechargeLog.setAcctRechargeId(vAcctRechargeLog.getAcctRechargeId());
        return refundRechargeLog;
    }


    /**
     * 创建退款主流水
     * @param reqDto
     * @return
     */
    private VAcctRefundLog buildVacctRefundLog(RefundIssueReqDto reqDto, VAcctLog vAcctLog, BigDecimal feeAmout) {
        VAcctRefundLog vAcctRefundLog = new VAcctRefundLog();
        vAcctRefundLog.setBizSysId(reqDto.getBizSysId());
        vAcctRefundLog.setBizUsrId(reqDto.getBizUsrId());
        vAcctRefundLog.setAcctType(vAcctLog.getAcctType());
        vAcctRefundLog.setReqRefundId(reqDto.getReqRefundId());
        vAcctRefundLog.setRefundId(sequence.nextNo());
        vAcctRefundLog.setSrcTransId(reqDto.getSrcTransId());
        vAcctRefundLog.setAmount(reqDto.getAmount());
        vAcctRefundLog.setBackSeqId(vAcctLog.getChnBackId());
        vAcctRefundLog.setAcctDate(DateUtils.getDate());
        if(BigDecimal.ZERO.compareTo(feeAmout) == 0){
            vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.INIT.getCode());
        } else {
            vAcctRefundLog.setProcessNode(AcctProcessNodeEnum.ALLOCATION.getCode());
        }
        return vAcctRefundLog;
    }

    /**
     * 校验原记账流水的状态
     * @param reqDto
     * @param context
     */
    private VAcctLog verifyOrigAcctLog(RefundIssueReqDto reqDto, Map<String, Object> context) {
        // 查询主单
        VAcctLog vAcctLog = vAcctLogService.getOne(Wrappers.<VAcctLog>lambdaQuery()
                .eq(VAcctLog::getBizSysId, reqDto.getBizSysId())
                .eq(VAcctLog::getSrcTransId, reqDto.getSrcTransId()));
        log.info("校验支付记账流水数据：{}", JSONObject.toJSON(vAcctLog));
        if(null == vAcctLog){
            // 订单不存在
            throw new AccountException(AcctBusinessError.ACCT_LOG_NO_EXIST);
        }
        context.put("vAcctLog", vAcctLog);
        return vAcctLog;
    }

    /**
     * 校验退款订单数据
     * @param reqDto
     * @param context
     */
    private VAcctRefundLog verifyRefundOrdLog(RefundIssueReqDto reqDto, Map<String, Object> context) {
        VAcctRefundLog vAcctRefundLog = vAcctRefundLogService.getOne(
                Wrappers.<VAcctRefundLog>lambdaQuery()
                        .eq(VAcctRefundLog::getBizSysId, reqDto.getBizSysId())
                        .eq(VAcctRefundLog::getReqRefundId, reqDto.getReqRefundId())
                        .eq(VAcctRefundLog::getSrcTransId, reqDto.getSrcTransId()));
        log.info("校验退款下账流水数据：{}", JSONObject.toJSON(vAcctRefundLog));
        if(null != vAcctRefundLog){
            // 退款成功
            if(StringUtils.equals(vAcctRefundLog.getStatus(), TradeStatusEnum.SUCCESS.getCode())){
                throw new AccountException(AcctBusinessError.REFUND_ACCOUNT_SUCCESS);
            }
            // 校验退款金额是否相等，不相等抛错
            if(vAcctRefundLog.getAmount().compareTo(reqDto.getAmount())!=0){
                throw new AccountException(AcctBusinessError.REFUND_ACCOUNT_AMT_NOT_EQUALS);
            }
        }
        context.put("vAcctRefundLog", vAcctRefundLog);
        return vAcctRefundLog;
    }

    /**
     * 校验充值订单的退款状态
     * @param vAcctLog
     * @param reqDto
     * @param context
     * @return
     */
    private VAcctRechargeLog verifyRechargeOrder(VAcctLog vAcctLog, RefundIssueReqDto reqDto, Map<String, Object> context) {
        VAcctRechargeLog vAcctRechargeLog = vAcctRechargeLogService.getOne(
                Wrappers.<VAcctRechargeLog>lambdaQuery()
                        .eq(VAcctRechargeLog::getAcctId, vAcctLog.getAcctId())
                        .eq(VAcctRechargeLog::getSrcTransId, reqDto.getSrcMchTransId()));
        if(null == vAcctRechargeLog){
            throw new AccountException(AcctBusinessError.ORIGINAL_ACCTRECHARGE_LOG_NO_EXIST);
        }
        if(! StringUtils.equals(vAcctRechargeLog.getStatus(), TradeStatusEnum.SUCCESS.getCode())){
            // 支付失败
            throw new AccountException(AcctBusinessError.ORIGINAL_ACCT_LOG_NOT_REFUND);
        }
        if(vAcctRechargeLog.getAmount().compareTo(vAcctRechargeLog.getRefundAmount()) == 0){
            // 已退款，不允许退款
            throw new AccountException(AcctBusinessError.ORIGINAL_ACCT_LOG_ALREADY_REFUND);
        }

        // 退款金额，大于原支付金额
        if(reqDto.getAmount().compareTo(vAcctRechargeLog.getAmount())==1){
            throw new AccountException(AcctBusinessError.REFUND_ACCOUNT_AMT_MAX);
        }

        // 分账中交易，不允许进行退款
        if(StringUtils.equals(vAcctRechargeLog.getAllocationFlag(), AllocationFlagEnum.EXECUTE.getCode())){
            throw new AccountException(AcctBusinessError.REFUND_ACCOUNT_ALLOCATION_EXECUTE);
        }
        context.put("vAcctRechargeLog", vAcctRechargeLog);
        return vAcctRechargeLog;
    }


    /**
     * 校验担保下单订单
     * @param vAcctLog
     * @param reqDto
     * @param context
     */
    private VAcctConsumeLog verifyConsumeOrder(VAcctLog vAcctLog, RefundIssueReqDto reqDto, Map<String, Object> context) {
        VAcctConsumeLog vAcctConsumeLog = vAcctConsumeLogService.getOne(
                Wrappers.<VAcctConsumeLog>lambdaQuery()
                        .eq(VAcctConsumeLog::getBizSysId, reqDto.getBizSysId())
                        .eq(VAcctConsumeLog::getBizUsrId, reqDto.getBizUsrId())
                        .eq(VAcctConsumeLog::getAcctId, vAcctLog.getAcctId())
                        .eq(VAcctConsumeLog::getSrcTransId, reqDto.getSrcMchTransId()));
        if(null == vAcctConsumeLog){
            throw new AccountException(AcctBusinessError.ORIGINAL_ACCTRECHARGE_LOG_NO_EXIST);
        }
        if(StringUtils.equals(vAcctConsumeLog.getStatus(), TradeStatusEnum.FAIL.getCode())){
            // 支付失败
            throw new AccountException(AcctBusinessError.ORIGINAL_ACCT_LOG_NOT_REFUND);
        }
        if(vAcctConsumeLog.getAmount().compareTo(vAcctConsumeLog.getRefundAmount()) == 0){
            // 已退款，不允许退款
            throw new AccountException(AcctBusinessError.ORIGINAL_ACCT_LOG_ALREADY_REFUND);
        }
        // 退款金额，大于原支付金额
        if(reqDto.getAmount().compareTo(vAcctConsumeLog.getAmount())==1){
            throw new AccountException(AcctBusinessError.REFUND_ACCOUNT_AMT_MAX);
        }
        // 分账中交易，不允许进行退款
        if(StringUtils.equals(vAcctConsumeLog.getAllocationFlag(), AllocationFlagEnum.EXECUTE.getCode())){
            throw new AccountException(AcctBusinessError.REFUND_ACCOUNT_ALLOCATION_EXECUTE);
        }
        // 不支持部分退款
        /*if(vAcctConsumeLog.getAmount().compareTo(reqDto.getAmount())!=0){
            throw new AccountException(AcctBusinessError.PARTIAL_REFUND_NOT_SUPPORTED);
        }*/
        context.put("vAcctConsumeLog", vAcctConsumeLog);
        return vAcctConsumeLog;
    }

    /**
     * 校验平台当日支付金额是否满足退款
     * @param date
     * @param refundAmount
     */
    private void verifyPlatAmout(String date, BigDecimal refundAmount) {
        VAcctSumInfo vAcctSumInfo = vAcctSumInfoService.getOne(
                Wrappers.lambdaQuery(VAcctSumInfo.class).eq(VAcctSumInfo::getAcctDate, date));
        if(null == vAcctSumInfo){
            throw new AccountException(AcctBusinessError.PLAT_NOT_INCOME);
        }
        if(refundAmount.compareTo(vAcctSumInfo.getPayAmount()) == 1){
            throw new AccountException(AcctBusinessError.PLAT_NOT_INCOME);
        }
    }


//    /**
//     * 校验电子账簿资金是否可发起退款
//     * @param balanceId
//     * @param arrivalFlag
//     */
//    private void verifyBalance(String balanceId, String arrivalFlag) {
//        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
//                Wrappers.<VBalanceAcctInfo>lambdaQuery().eq(VBalanceAcctInfo::getSubBalanceAcctId, balanceId));
//        if(StringUtils.equals(arrivalFlag, ArrivalFlagEnum.YES.getCode())){
//            // 可用余额，是否
//            if(vBalanceAcctInfo.getPendingAmount().compareTo(BigDecimal.ZERO) == 0){
//                throw new AccountException(AcctBusinessError.BALANCE_AMT_NOT_ENOUGH);
//            }
//        } else {
//            // 不可用余额
//            if(vBalanceAcctInfo.getExpensingAmount().compareTo(BigDecimal.ZERO) == 0){
//                throw new AccountException(AcctBusinessError.BALANCE_AMT_NOT_ENOUGH);
//            }
//        }
//    }

}
