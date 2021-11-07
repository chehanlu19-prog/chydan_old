package com.sunyard.woopay.common.security.annotation;

import java.lang.annotation.*;

/**
 * @Description 安全控制注解
 * @Author zhangxin
 * @Date 2019/1/16 22:59
 * @Version 1.0
 */

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ParamVerify {
    String value() default "";
}
