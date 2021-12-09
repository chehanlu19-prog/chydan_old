package com.sunyard.woopay.common.core.annotation;

import javax.validation.Constraint;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 暂时支持String属性
 */
@Constraint(validatedBy = {})
@Target({METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE})
@Retention(RUNTIME)
public @interface RangeLength {

    /**
     * 最大长度
     * @return
     */
    int max() default 9999;

    /**
     * 最小长度
     * @return
     */
    int min() default 0;
}
