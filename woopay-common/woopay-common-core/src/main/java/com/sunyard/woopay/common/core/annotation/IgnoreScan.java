package com.sunyard.woopay.common.core.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @author Nemo
 * @description 排除扫描注解
 * @createTime 2021/12/3 13:55
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface IgnoreScan {
}
