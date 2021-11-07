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
public @interface ApiSign {
    String value() default "";

    /**
     * 是否验签
     *
     * @return
     */
    boolean inSign() default true;

    /**
     * 签名字段
     * @return
     */
    String signKey() default "sign";

    /**
     * 业务字段
     * @return
     */
    String bizKey() default "bizContent";

    /**
     * 是否签名
     *
     * @return
     */
    boolean outSign() default true;
}
