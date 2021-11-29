package com.sunyard.woopay.service.recon.aspect;

import com.sunyard.woopay.common.log.annotation.EventLog;
import com.sunyard.woopay.common.log.service.LogService;
import com.sunyard.woopay.common.log.service.impl.LogServiceImpl;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.calc.api.feign.TxnBaseFeign;
import com.sunyard.woopay.service.calc.entity.MajorEventLog;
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
	private TxnBaseFeign txnBaseFeign;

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
		try{
			EventLog eventLog = ((MethodSignature) point.getSignature()).getMethod().getAnnotation(EventLog.class);
			String strClassName = point.getTarget().getClass().getName();
			String strMethodName = point.getSignature().getName();
			log.debug("[类名]:{},[方法]:{}", strClassName, strMethodName);

			MajorEventLog majorEventLog = new MajorEventLog();
			majorEventLog.setId(sequence.nextNo());
			majorEventLog.setEventCode(eventLog.value().getCode());
			majorEventLog.setEventName(eventLog.value().getMsg());
			majorEventLog.setStartTime(LocalDateTime.now());
			Object obj = point.proceed();
			majorEventLog.setEndTime(LocalDateTime.now());
//			logService.save(majorEventLog);
			return obj;
		}catch (Exception e){
			log.error("重要日志记录出现异常了，异常原因：",e);
			return point.proceed();
		}
	}
}
