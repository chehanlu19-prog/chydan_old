package com.sunyard.woopay.service.account.service.impl.trade;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.ConfirmFlagEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.exception.AccountException;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeConfirmIssueReqDto;
import com.sunyard.woopay.service.account.dto.issue.trade.GuaranteeConfirmIssueRespDto;
import com.sunyard.woopay.service.account.dto.provide.trade.CombinedDepositsConfirmProvideRespDto;
import com.sunyard.woopay.service.account.entity.VAccountRouteInfo;
import com.sunyard.woopay.service.account.entity.VAccountSystemInfo;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VGuaranteeConfirmLog;
import com.sunyard.woopay.service.account.enums.AcctBusinessError;
import com.sunyard.woopay.service.account.handler.GuaranteeConfirmHandler;
import com.sunyard.woopay.service.account.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.service.VAcctConsumeLogService;
import com.sunyard.woopay.service.account.service.VGuaranteeConfirmLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 担保确认
 */
@Slf4j
@Service("confirmGuaranteeService")
public class ConfirmGuaranteeServiceImpl extends AbstractCommonReqService<GuaranteeConfirmIssueReqDto>{

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VGuaranteeConfirmLogService vGuaranteeConfirmLogService;

    @Autowired
    private GuaranteeConfirmHandler guaranteeConfirmHandler;

    /**
     * 业务校验
     * @param reqDto
     * @param context
     */
    @Override
    public void bizValidate(GuaranteeConfirmIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始进行业务校验");
        // 校验是否已确认
        verifyIsConfirm(reqDto, context);
        // 校验担保订单
        VAcctConsumeLog vAcctConsumeLog = checkGuaranteeOrder(reqDto, context);
        // 查询账户路由
        VAccountRouteInfo vAccountRouteInfo = verifyAccountRoute(vAcctConsumeLog.getAcctRouteId(), context);
        // 查询校验外部账户系统
        verifyAccountSystem(vAccountRouteInfo.getAccountSysId(), context);
    }

    /**
     * 业务处理
     * @param reqDto
     * @param context
     * @return
     */
    @Override
    public ResponseDto doBiz(GuaranteeConfirmIssueReqDto reqDto, Map<String, Object> context) {
        log.info("开始进行业务处理");
        // 缓存数据
        VAcctConsumeLog vAcctConsumeLog = (VAcctConsumeLog)context.get("vAcctConsumeLog");
        VGuaranteeConfirmLog vGuaranteeConfirmLog = (VGuaranteeConfirmLog)context.get("vGuaranteeConfirmLog");
        VAccountSystemInfo vAccountSystemInfo = (VAccountSystemInfo)context.get("vAccountSystemInfo");
        if(null == vGuaranteeConfirmLog){
            log.info("记录担保确认流水");
            vGuaranteeConfirmLog = BeanUtils.copyProperties(reqDto, VGuaranteeConfirmLog.class);
            vGuaranteeConfirmLog.setConfirmId(sequence.nextNo());
            // 确认金额，暂只支持整笔确认
            vGuaranteeConfirmLog.setAmount(vAcctConsumeLog.getAmount());
            vGuaranteeConfirmLogService.record(vGuaranteeConfirmLog);
        }
        log.info("开始担保确认，发送请求");
        ResponseDto result = guaranteeConfirmHandler.sendConfirmRequest(vGuaranteeConfirmLog, vAcctConsumeLog);

        log.info("处理担保确认响应结果：{}", JSONObject.toJSON(result));
        handlerConfirmResult(result, vGuaranteeConfirmLog, vAcctConsumeLog, vAccountSystemInfo);

        // 返回结果
        return buildResponse(result, reqDto, vGuaranteeConfirmLog);
    }

    /**
     * 处理担保确认结果
     * @param result
     * @param vGuaranteeConfirmLog
     * @param vAcctConsumeLog
     * @param vAccountSystemInfo
     */
    private void handlerConfirmResult(ResponseDto result, VGuaranteeConfirmLog vGuaranteeConfirmLog, VAcctConsumeLog vAcctConsumeLog, VAccountSystemInfo vAccountSystemInfo) {
        if (result.isSuccess() && null!=result.getBizContent()) {
            // 解析结果
            CombinedDepositsConfirmProvideRespDto provideRespDto = ConvertUtils
                    .convertData(result.getBizContent(), CombinedDepositsConfirmProvideRespDto.class);
            vGuaranteeConfirmLog.setRefBackData(JSONObject.toJSONString(provideRespDto.getOutbackData()));
            switch (AcctStatusEnum.get(provideRespDto.getStatus())){
                case SUCCESS:
                    // 确认成功
                    vGuaranteeConfirmLog.setRefBackId(provideRespDto.getCombinedDepositConfirmId());
                    vGuaranteeConfirmLog.setRefBackData(JSONObject.toJSONString(provideRespDto));
                    guaranteeConfirmHandler.dealConfirmSuccess(vAcctConsumeLog, vGuaranteeConfirmLog);
                    break;
                case FAIL:
                    // 确认失败
                    vGuaranteeConfirmLog.setStatus(provideRespDto.getStatus());
                    vGuaranteeConfirmLog.setErrMessage(provideRespDto.getReason());
                    vGuaranteeConfirmLogService.updateById(vGuaranteeConfirmLog);
                    break;
                default:
                    break;
            }
        }  else if(result.isFail()){
            // 明确失败
            vGuaranteeConfirmLog.setStatus(AcctStatusEnum.FAIL.getCode());
            vGuaranteeConfirmLog.setErrCode(result.getSubCode());
            vGuaranteeConfirmLog.setErrMessage(result.getSubMsg());
            vGuaranteeConfirmLogService.updateById(vGuaranteeConfirmLog);
        }
    }

    /**
     * 封装响应
     * @param result
     * @param reqDto
     * @param vGuaranteeConfirmLog
     * @return
     */
    private ResponseDto buildResponse(ResponseDto result, GuaranteeConfirmIssueReqDto reqDto, VGuaranteeConfirmLog vGuaranteeConfirmLog) {
        ResponseDto responseDto = new ResponseDto();
        responseDto.setCode(result.getCode());
        responseDto.setMsg(result.getMsg());
        responseDto.setSubCode(result.getSubCode());
        responseDto.setSubMsg(result.getSubMsg());
        if(StringUtils.equals(result.getCode(), RespCode.SUCCESS.code())){
            // 解析结果
            CombinedDepositsConfirmProvideRespDto provideRespDto = ConvertUtils
                    .convertData(result.getBizContent(), CombinedDepositsConfirmProvideRespDto.class);
            GuaranteeConfirmIssueRespDto issueRespDto = new GuaranteeConfirmIssueRespDto();
            issueRespDto.setConfirmOrderId(reqDto.getConfirmOrderId());
            issueRespDto.setBizSysId(reqDto.getBizSysId());
            issueRespDto.setReqConfirmId(reqDto.getReqConfirmId());
            issueRespDto.setAmount(vGuaranteeConfirmLog.getAmount());
            issueRespDto.setConfirmId(vGuaranteeConfirmLog.getConfirmId());
            issueRespDto.setStatus(provideRespDto.getStatus());
            responseDto.setBizContent(issueRespDto);
        }
        return responseDto;
    }


    /**
     * 校验担保订单
     * @param reqDto
     * @param context
     */
    private VAcctConsumeLog checkGuaranteeOrder(GuaranteeConfirmIssueReqDto reqDto, Map<String, Object> context) {
        VAcctConsumeLog vAcctConsumeLog = vAcctConsumeLogService.getOne(
                Wrappers.<VAcctConsumeLog>lambdaQuery()
                        .eq(VAcctConsumeLog::getBizSysId, reqDto.getBizSysId())
                        .eq(VAcctConsumeLog::getBizUsrId, reqDto.getBizUsrId())
                        .eq(VAcctConsumeLog::getSrcTransId, reqDto.getConfirmOrderId()));
        if(null == vAcctConsumeLog){
            // 订单流水不存在
            throw new AccountException(AcctBusinessError.ORIGINAL_ACCT_LOG_NO_EXIST);
        }
        if(!StringUtils.equals(vAcctConsumeLog.getStatus(), AcctStatusEnum.SUCCESS.getCode())){
            // 订单流水状态不成功，不能进行确认操作
            throw new AccountException(AcctBusinessError.ORIGINAL_ACCT_LOG_NOT_CONGFIRM);
        }
        if(StringUtils.equals(ConfirmFlagEnum.YES.getCode(), vAcctConsumeLog.getConfirmFlag())){
            // 订单已经完成确认
            throw new AccountException(AcctBusinessError.ACCT_LOG_IS_CONGFIRM);
        }
        context.put("vAcctConsumeLog", vAcctConsumeLog);
        return vAcctConsumeLog;
    }
}
