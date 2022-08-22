package com.sunyard.woopay.exchange.aspect;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.core.api.feign.ChydanCoreFeign;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.ApiException;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.common.log.annotation.EventLog;
import com.sunyard.woopay.common.log.annotation.RiskLog;
import com.sunyard.woopay.common.log.dto.MajorEventLogDto;
import com.sunyard.woopay.common.log.dto.RiskManageErrorLogDto;
import com.sunyard.woopay.common.log.service.LogService;
import com.sunyard.woopay.common.log.service.impl.LogServiceImpl;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
/*import com.sunyard.woopay.service.calc.entity.MajorEventLog;
import com.sunyard.woopay.service.calc.entity.RiskManageErrorLog;*/
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description: 重要事件日志切面
 * @date 2021-07-19 19:30:09
 * @Version 1.0
 */
@Aspect
@Component
@Slf4j
@Import(LogServiceImpl.class)
public class LogAspect {

    @Autowired
    private LogService logService;

    @Autowired
    private ChydanCoreFeign coreFeign;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Pointcut("@annotation(com.sunyard.woopay.common.log.annotation.EventLog)")
    public void eventLog() {
    }

    @Pointcut("@annotation(com.sunyard.woopay.common.log.annotation.RiskLog)")
    public void riskLog() {
    }

    @Around("eventLog()")
    public Object aroundEventLog(ProceedingJoinPoint point) throws Throwable {
        try {
            EventLog eventLog = ((MethodSignature) point.getSignature()).getMethod().getAnnotation(EventLog.class);
            String strClassName = point.getTarget().getClass().getName();
            String strMethodName = point.getSignature().getName();
            log.debug("[类名]:{},[方法]:{}", strClassName, strMethodName);

            MajorEventLogDto majorEventLog = new MajorEventLogDto();
            majorEventLog.setId(sequence.nextNo());
            majorEventLog.setEventCode(eventLog.value().getCode());
            majorEventLog.setEventName(eventLog.value().getMsg());
            majorEventLog.setStartTime(LocalDateTime.now());
            Object obj = point.proceed();
            majorEventLog.setEndTime(LocalDateTime.now());
//			logService.save(majorEventLog);
            return obj;
        } catch (Exception e) {
            log.error("重要日志记录出现异常了，异常原因：", e);
            return point.proceed();
        }
    }


    @Around("riskLog()")
    public Object aroundRiskLog(ProceedingJoinPoint point) throws Throwable {
        ApiRespDto response = new ApiRespDto();
        RiskManageErrorLogDto riskManageErrorLog = null;
        try {
            RiskLog riskLog = ((MethodSignature) point.getSignature()).getMethod().getAnnotation(RiskLog.class);
            String strClassName = point.getTarget().getClass().getName();
            String strMethodName = point.getSignature().getName();
            log.debug("[类名]:{},[方法]:{}", strClassName, strMethodName);
            Object reqObject = point.getArgs()[0];
            // 转换数据为JSON
            JSONObject reqData = JSONUtil.parseObj(reqObject);
            String bizSysId = getParam(reqData, riskLog.bizSysId());
            String userId = getParam(reqData, riskLog.userId());
            riskManageErrorLog = initRiskManageErrorLog(reqData, riskLog, bizSysId, userId);
            validateBlacklist(bizSysId, userId);
            response = (ApiRespDto) point.proceed();
        } catch (Exception e) {
            log.error("业务异常：", e);
            if (e instanceof OrderPayDealException) {
                response.setCode(ApiRespCode.DEAL_BIZ_ERROR.code());
                response.setMsg(ApiRespCode.DEAL_BIZ_ERROR.msg());
                response.setSubCode(((OrderPayDealException) e).getErrCode());
                response.setSubMsg(e.getMessage());
            } else if (e instanceof ParamValidateMissException) {
                response.setCode(ApiRespCode.MISS_PARAM.code());
                response.setMsg(ApiRespCode.MISS_PARAM.msg());
                response.setSubCode(((ParamValidateMissException) e).getErrCode());
                response.setSubMsg(e.getMessage());
            } else if (e instanceof ParamValidateIllegalException) {
                response.setCode(ApiRespCode.ILLEGAL_PARAM.code());
                response.setMsg(ApiRespCode.ILLEGAL_PARAM.msg());
                response.setSubCode(((ParamValidateIllegalException) e).getErrCode());
                response.setSubMsg(e.getMessage());
            } else if (e instanceof ApiException) {
                response.setCode(ApiRespCode.MISS_PARAM.code());
                response.setMsg(ApiRespCode.MISS_PARAM.msg());
                response.setSubCode(((ApiException) e).getErrCode());
                response.setSubMsg(e.getMessage());
            } else {
                log.error("系统错误：", e);
                response.setCode(ApiRespCode.FAIL.code());
                response.setMsg(ApiRespCode.FAIL.msg());
                response.setSubCode("20000999");
                response.setSubMsg(e.getMessage());
            }
        }
        riskManageErrorLog.setRespParams(JSONUtil.toJsonStr(response));
//		logService.saveRiskManageErrorLog(riskManageErrorLog);
        return response;
    }

    private void validateBlacklist(String bizSysId, String userId) {
        R result = coreFeign.selectBlacklistByBizSysIdAndBizUsrId(bizSysId, userId);
        if (result == null) {
            throw new OrderPayDealException(OrderPayDealError.BASE_TEX_SERVICE_ERROR);
        }
        if (result.getData() != null) {
            throw new OrderPayDealException(OrderPayDealError.USER_IS_BLACKLIST_ERROR);
        }
    }

    /**
     * 加载记录风控日志信息
     *
     * @param reqData
     * @param riskLog
     * @return
     */
    private RiskManageErrorLogDto initRiskManageErrorLog(JSONObject reqData, RiskLog riskLog, String bizSysId, String userId) {
        RiskManageErrorLogDto riskManageErrorLog = new RiskManageErrorLogDto();
        riskManageErrorLog.setId(sequence.nextNo());
        riskManageErrorLog.setBizSysId(bizSysId);
        riskManageErrorLog.setBizUsrId(userId);
        riskManageErrorLog.setRiskManageType(riskLog.riskType().getCode());
        riskManageErrorLog.setTransType(riskLog.transType().getCode());
        riskManageErrorLog.setTransTime(LocalDateTime.now());
        riskManageErrorLog.setReqParams(JSONUtil.toJsonStr(reqData));
        return riskManageErrorLog;
    }

    /**
     * 检索出要记录的字段值
     *
     * @param reqData
     * @param param
     * @return
     */
    private String getParam(JSONObject reqData, String param) {
        if (reqData.containsKey(param)) {
            return reqData == null ? "" : reqData.get(param).toString();
        } else {
            for (Map.Entry entry : reqData.entrySet()) {
                if (entry.getValue() instanceof JSONObject) {
                    return getParam((JSONObject) entry.getValue(), param);
                } else {
                    continue;
                }
            }
        }
        return "";
    }
}
