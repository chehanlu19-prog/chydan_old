package com.sunyard.woopay.common.log.annotation;

import com.sunyard.woopay.common.core.constant.enums.RiskManageTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.TransTypeEnum;

import java.lang.annotation.*;

/**
 * @author wd
 * @program: woopay
 * @description: 风控日志记录
 * @date 2021-07-22 14:29:01
 * @Version 1.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RiskLog {

	/**
	 * 风控管理类型
	 * @return
	 */
	RiskManageTypeEnum riskType() default RiskManageTypeEnum.BLACKLIST;

	/**
	 * 交易类型枚举
	 * @return
	 */
	TransTypeEnum transType();

	/**
	 * 业务系统字段名
	 * @return
	 */
	String bizSysId() default "bizSysId";

	/**
	 * 付款方用户号
	 * @return
	 */
	String userId() default "payerId";
}
