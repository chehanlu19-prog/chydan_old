package com.sunyard.woopay.service.account.service.impl.trade;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.detail.info.BankAcctInfo;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.WithdrawalsIssueRespDto;
import com.sunyard.woopay.service.account.entity.VAcctWithdrawalsLog;
import com.sunyard.woopay.service.account.entity.VBalanceAcctInfo;
import com.sunyard.woopay.service.account.entity.VSettleAcctInfo;
import com.sunyard.woopay.service.account.enums.AcctAuthError;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.handler.WithdrawalHandler;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.service.VAcctWithdrawalsLogService;
import com.sunyard.woopay.service.account.service.VBalanceAcctInfoService;
import com.sunyard.woopay.service.account.service.VSettleAcctInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 账户余额提现
 */
@Slf4j
@Service("withdrawalService")
public class WithdrawalServiceImpl extends AbstractCommonReqService<WithdrawalsIssueReqDto>{

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private WithdrawalHandler withdrawalHandler;

    @Autowired
    private VBalanceAcctInfoService vBalanceAcctInfoService;

    @Autowired
    private VSettleAcctInfoService vSettleAcctInfoService;

    @Autowired
    private VAcctWithdrawalsLogService vAcctWithdrawalsLogService;

    @Override
    public void bizValidate(WithdrawalsIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始进行业务校验");
        // 校验提现记录
        verifyWithdrawals(reqDto, context);
        // 校验业务系统
        verifyBizSys(reqDto.getBizSysId(), context);
        // 校验用户电子账簿，以及电子账簿余额是否可发起本次提现
        VBalanceAcctInfo vBalanceAcctInfo = verifyBalanceAcctAmt(reqDto, context);
        // 校验外部账户系统
        verifyAccountSystem(vBalanceAcctInfo.getRefSysId(), context);
    }

    @Override
    public ResponseDto doBiz(WithdrawalsIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始进行处理业务");
        // 缓存数据
        VBalanceAcctInfo vBalanceAcctInfo = (VBalanceAcctInfo)context.get("vBalanceAcctInfo");
        VAcctWithdrawalsLog vAcctWithdrawalsLog = (VAcctWithdrawalsLog)context.get("vAcctWithdrawalsLog");
        if(null == vAcctWithdrawalsLog){
            log.info("保存提现记账流水");
            try {
                vAcctWithdrawalsLog = buildVwithdrawalsLog(reqDto, vBalanceAcctInfo);
                // 预创建担保交易记账流水
                vAcctWithdrawalsLogService.record(vAcctWithdrawalsLog);
            } catch (Exception e) {
                log.error("提现记账流水创建失败", e);
                throw new AccountException(AcctBusinessError.ACCT_LOG_INSERT_FAILD);
            }
        }
        log.info("执行发送提现请求");
        ResponseDto responseDto = withdrawalHandler.withdrawalCreate(vAcctWithdrawalsLog, vBalanceAcctInfo);

        log.info("更新提现结果");
        withdrawalHandler.updateWithdrawalsResult(responseDto, vAcctWithdrawalsLog);

        // 返回结果
        return buildResponse(responseDto, reqDto, vAcctWithdrawalsLog);
    }

    /**
     * 封装响应
     * @param result
     * @param reqDto
     * @param vAcctWithdrawalsLog
     * @return
     */
    private ResponseDto buildResponse(ResponseDto result, WithdrawalsIssueReqDto reqDto, VAcctWithdrawalsLog vAcctWithdrawalsLog) {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setCode(result.getCode());
        responseDto.setMsg(result.getMsg());
        responseDto.setSubCode(result.getSubCode());
        responseDto.setSubMsg(result.getSubMsg());
        if(StringUtils.equals(result.getCode(), RespCode.SUCCESS.code())){
            // 解析结果
            /*WithdrawalsProvideRespDto provideRespDto = ConvertUtils
                    .convertData(responseDto.getBizContent(), WithdrawalsProvideRespDto.class);*/
            WithdrawalsIssueRespDto issueRespDto = new WithdrawalsIssueRespDto();
            issueRespDto.setReqWithdrawalsId(reqDto.getReqWithdrawalsId());
            issueRespDto.setWithdrawalsId(vAcctWithdrawalsLog.getWithdrawalsId());
            issueRespDto.setAmount(reqDto.getAmount());
            issueRespDto.setStatus(vAcctWithdrawalsLog.getStatus());
            responseDto.setBizContent(issueRespDto);
        }
        return responseDto;
    }


    /**
     * 校验电子账簿，及可提现资金
     * @param reqDto
     * @param context
     * @return
     */
    public VBalanceAcctInfo verifyBalanceAcctAmt(WithdrawalsIssueReqDto reqDto, Map<String, Object> context) {
        VBalanceAcctInfo vBalanceAcctInfo = vBalanceAcctInfoService.getOne(
                Wrappers.<VBalanceAcctInfo>lambdaQuery()
                        .eq(VBalanceAcctInfo::getBizUserId, reqDto.getBizUsrId())
                        .eq(VBalanceAcctInfo::getSubBalanceAcctId, reqDto.getBalanceId()));
        if(null == vBalanceAcctInfo){
            // 未找到电子账簿
            throw new AuthValidateException(AcctAuthError.BALANCE_NOT_EXIST);
        }
        if(StringUtils.equals(vBalanceAcctInfo.getStatus(), "C")){
            // 电子账簿不可用
            throw new AuthValidateException(AcctAuthError.BALANCE_STATE_CLOSE);
        }
        if(reqDto.getAmount().compareTo(vBalanceAcctInfo.getSettledAmount()) > -1){
            // 提现金额大于电子账簿可提现金额大小
            throw new AccountException(AcctBusinessError.WITHDRAWALS_AMT_EXCEED_BOUNDS);
        }
        context.put("vBalanceAcctInfo", vBalanceAcctInfo);
        return vBalanceAcctInfo;
    }

    /**
     * 组装提现流水数据
     * @param reqDto
     * @param vBalanceAcctInfo
     * @return
     */
    private VAcctWithdrawalsLog buildVwithdrawalsLog(WithdrawalsIssueReqDto reqDto, VBalanceAcctInfo vBalanceAcctInfo) {
        VAcctWithdrawalsLog vAcctWithdrawalsLog = new VAcctWithdrawalsLog();
        BeanUtils.copyProperties(reqDto, VAcctWithdrawalsLog.class);
        vAcctWithdrawalsLog.setReqWithdrawalsId(reqDto.getReqWithdrawalsId());
        vAcctWithdrawalsLog.setWithdrawalsId(sequence.nextNo());
        vAcctWithdrawalsLog.setBizSysId(reqDto.getBizSysId());
        vAcctWithdrawalsLog.setBizUsrId(reqDto.getBizUsrId());
        vAcctWithdrawalsLog.setAmount(reqDto.getAmount());
        vAcctWithdrawalsLog.setFeeAmount(reqDto.getFeeAmount());
        // 业务类型：1-提现 2-转账
        vAcctWithdrawalsLog.setBusinessType("1");
        vAcctWithdrawalsLog.setBalanceAcctId(reqDto.getBalanceId());
        if (StringUtils.equals(reqDto.getUseDafultBank(), "0")){
            // 使用电子账簿默认绑定账户
            VSettleAcctInfo vSettleAcctInfo = vSettleAcctInfoService.getOne(
                    Wrappers.<VSettleAcctInfo>lambdaQuery()
                            .eq(VSettleAcctInfo::getRefSysId, vBalanceAcctInfo.getRefSysId())
                            .eq(VSettleAcctInfo::getRefSysUserId, vBalanceAcctInfo.getRefSysUserId()));
            log.info("查询绑定账户信息：{}", JSONObject.toJSON(vSettleAcctInfo));
            if(null == vSettleAcctInfo){
                // 绑定银行账户不存在
                throw new AccountException(AcctBusinessError.SEETLEACCT_NO_EXIST);
            }
            BankAcctInfo bankAcctInfo = new BankAcctInfo();
            bankAcctInfo.setBankAcctNo(vSettleAcctInfo.getBankAcctNo());
            bankAcctInfo.setBankAcctType(vSettleAcctInfo.getBankAcctType());
            bankAcctInfo.setBankBranchCode(vSettleAcctInfo.getBankBranchCode());
            bankAcctInfo.setBankCode(vSettleAcctInfo.getBankCode());
            bankAcctInfo.setName(vSettleAcctInfo.getBankAcctName());
            vAcctWithdrawalsLog.setBankAcctInfo(JSONObject.toJSONString(bankAcctInfo));
        } else {
            // 使用非默认绑定账户
            vAcctWithdrawalsLog.setBankAcctInfo(JSONObject.toJSONString(reqDto.getBankAcctInfo()));
        }
        return vAcctWithdrawalsLog;
    }


    /**
     * 校验提现记录
     * @param reqDto
     * @param context
     */
    private void verifyWithdrawals(WithdrawalsIssueReqDto reqDto, Map<String, Object> context){
        VAcctWithdrawalsLog vAcctWithdrawalsLog = vAcctWithdrawalsLogService.getOne(
                Wrappers.<VAcctWithdrawalsLog>lambdaQuery()
                        .eq(VAcctWithdrawalsLog::getReqWithdrawalsId, reqDto.getReqWithdrawalsId()));
        if(null != vAcctWithdrawalsLog){
            throw new AccountException(AcctBusinessError.WITHDRAWALS_REQID_IS_REPEAT);
        }
        /*// 提现已成功，返回告知
        if(StringUtils.equals(AcctStatusEnum.SUCCESS.getCode(), vAcctWithdrawalsLog.getStatus())){
            throw new AccountException(AcctBusinessError.WITHDRAWALS_ALREADY_SUCCESS);
        }

        if(reqDto.getAmount().compareTo(vAcctWithdrawalsLog.getAmount())!=0){
            // 两次提现金额不一致
            throw new AccountException(AcctBusinessError.WITHDRAWALS_AMT_NOT_EQUALS);
        }*/
        /*// 校验提现银行账户，同一笔提现，不允许二次修改提现银行账户
        JSON json = (JSON) JSON.toJSON(vAcctWithdrawalsLog.getBankAcctInfo());
        BankAcctInfo bankAcctInfo = JSONObject.toJavaObject(json, BankAcctInfo.class);
        if(StringUtils.equals(reqDto.getBankAcctInfo().getBankAcctNo(), bankAcctInfo.getBankAcctNo())){
            throw new AccountException(AcctBusinessError.IDCARD_COPY_EMPTY);
        }*/
        context.put("vWithdrawalsLog", vAcctWithdrawalsLog);
    }
}
