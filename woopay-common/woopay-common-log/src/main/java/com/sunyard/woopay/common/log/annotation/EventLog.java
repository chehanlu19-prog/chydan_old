package com.sunyard.woopay.common.log.annotation;

import com.sunyard.woopay.common.core.constant.enums.MajorEventEnum;

import java.lang.annotation.*;

/**
 * @author wd
 * @program: woopay
 * @description: 重要事件日志
 * @date 2021-07-19 19:27:18
 * @Version 1.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EventLog {
	/**
	 * 重要事件名称枚举
	 * @return
	 */
	MajorEventEnum value();
}
