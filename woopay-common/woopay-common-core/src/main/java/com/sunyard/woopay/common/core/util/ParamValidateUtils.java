package com.sunyard.woopay.common.core.util;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.exception.UnknownException;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author xin.zh
 * @description 统一参数校验
 * @createTime 2021/12/8 9:19
 */
@Slf4j
public class ParamValidateUtils {


    /**
     * 根据注解完成参数校验
     *
     * @param obj
     * @return
     */
    public static void validate(Object obj) {
        Field[] fields = obj.getClass().getDeclaredFields();
        for (Field field : fields) {
            // 设置可读权限
            field.setAccessible(true);
            // 读取参数名称
            String name = field.getName();
            // 读取参数值
            Object value = null;
            try {
                value = field.get(obj);
            } catch (IllegalAccessException e) {
                log.error("系统异常", e);
                throw new UnknownException(SystemError.UNKNOWN_ERROR);
            }
            validate(field, name, value);
        }
    }

    /**
     * 判断注解分发, 一个属性可能存在多个注解
     *
     * @param field
     * @param name
     * @param value
     */
    private static void validate(Field field, String name, Object value) {
        // 属性存在NotNull注解
        if (field.isAnnotationPresent(NotNull.class)) {
            notNull(name, value);
        }
        // 属性存在Null注解
        if (field.isAnnotationPresent(Null.class)) {
            isNull(name, value);
        }
        // 属性存在MaxLength注解
        if (field.isAnnotationPresent(MaxLength.class)) {
            maxLength(field, name, value);
        }
        // 属性存在MinLength注解
        if (field.isAnnotationPresent(MinLength.class)) {
            minLength(field, name, value);
        }
        // 属性存在MinLength注解
        if (field.isAnnotationPresent(RangeLength.class)) {
            rangeLength(field, name, value);
        }
        // 属性存在NotContainChinese注解
        if (field.isAnnotationPresent(NotContainChinese.class)) {
            notContainChinese(name, value);
        }
        // 属性存在NotContainSpecialChar注解
        if (field.isAnnotationPresent(NotContainSpecialChar.class)) {
            notContainSpecialChar(field, name, value);
        }
        // 属性存在Pattern注解
        if (field.isAnnotationPresent(Pattern.class)) {
            pattern(field, name, value);
        }
        // 属性存在PatternList注解
        if (field.isAnnotationPresent(MatchPatternList.class)) {
            patternList(field, name, value);
        }
        // 属性存在RangeValues注解
        if (field.isAnnotationPresent(RangeValues.class)) {
            rangeValues(field, name, value);
        }
        // 属性存在RangeValues注解
        if (field.isAnnotationPresent(Amount.class)) {
            amount(name, value);
        }
        // 属性存在IsInteger注解
        if (field.isAnnotationPresent(IsInteger.class)) {
            isInteger(field, name, value);
        }
        // 属性存在IsDate注解
        if (field.isAnnotationPresent(IsDate.class)) {
            isDate(field, name, value);
        }
        // 属性存在Validated注解
        if (field.isAnnotationPresent(Validated.class) && value != null) {
            if (value instanceof List) {
                for (Object detail : (List) value) {
                    validate(detail);
                }
            } else {
                validate(value);
            }
        }
    }

    private static void isDate(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        if (value instanceof String) {
            IsDate isDate = field.getAnnotation(IsDate.class);
            boolean result = false;
            try {
                result = DateUtils.isValidDate((String) value, isDate.format());
            } catch (Exception e) {
                log.error("日期格式错误", e);
            }
            if (!result) {
                throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_DATE_FORMAT, name);
            }
        }

    }

    private static void isInteger(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        if (value instanceof String && !RegularUtil.regularEx(Regulars.regEx1, (String) value)) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_NOT_INTEGER, name);
        }
        IsInteger isInteger = field.getAnnotation(IsInteger.class);
        if (isInteger.min() < 0 && isInteger.max() < 0) {
            return;
        }
        int intValue = -1;
        if (value instanceof String) {
            intValue = Integer.valueOf((String) value);
        } else if (value instanceof Integer) {
            intValue = (Integer) value;
        }

        if (intValue > isInteger.max() && isInteger.max() > -1) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_INT_VALUE, name);
        }
        if (intValue < isInteger.min() && isInteger.min() > -1) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_INT_VALUE, name);
        }
    }

    private static void patternList(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        // 无匹配规则不处理
        MatchPatternList pattern = field.getAnnotation(MatchPatternList.class);
        if (pattern.regexp().length == 0) {
            return;
        }

        if (pattern.matchAll()) {
            // 匹配所有, 找到一个不匹配的就不通过
            for (String regexp : pattern.regexp()) {
                boolean result = RegularUtil.regularEx(regexp, (String) value);
                if (!result) {
                    throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_FORMAT, name);
                }
            }
        } else {
            // 匹配一个通过就ok
            for (String regexp : pattern.regexp()) {
                boolean result = RegularUtil.regularEx(regexp, (String) value);
                if (result) {
                    return;
                }
            }
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_FORMAT, name);
        }

        /*if (!StringUtils.isMeetReg((String) value, pattern.regexp())) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_CHARACTER, name);
        }*/
    }

    private static void amount(String name, Object value) {
        if (value == null) {
            return;
        }
        if (value instanceof String) {
            boolean isAmt = RegularUtil.regularEx(Regulars.regEx11, (String) value);
            if (!isAmt) {
                throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_NOT_AMT, name);
            }
        } else if (value instanceof BigDecimal) {
            BigDecimal amt = (BigDecimal) value;
            if (amt == null || amt.scale() > 2) {
                throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_NOT_AMT, name);
            }
        }
    }

    private static void rangeValues(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        RangeValues rangeValues = field.getAnnotation(RangeValues.class);
        if (rangeValues.value().length == 0) {
            return;
        }
        boolean matchResult = false;
        for (String a : rangeValues.value()) {
            if (StringUtils.equals(a, (String) value)) {
                matchResult = true;
                break;
            }
        }
        if (!matchResult) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_NOT_IN_RANGE, name);
        }
    }

    private static void rangeLength(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        // 读取注解中的最大值
        RangeLength rangeLength = field.getAnnotation(RangeLength.class);
        if (StringUtils.outLengthRange((String) value, rangeLength.min(), rangeLength.max())) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_LENGTH_ERROR, name);
        }
    }

    private static void pattern(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        // 读取注解中的最大值
        Pattern pattern = field.getAnnotation(Pattern.class);
        if (!StringUtils.isMeetReg((String) value, pattern.regexp())) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_CHARACTER, name);
        }
    }

    private static void notContainSpecialChar(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        NotContainSpecialChar notContainSpecialChar = field.getAnnotation(NotContainSpecialChar.class);
        if (!notContainSpecialChar.isCpcn() && StringUtils.isContainSpecialChar((String) value)) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_CHARACTER, name);
        }
        if (StringUtils.isContainSpecialCharCpcn((String) value)) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_CHARACTER, name);
        }
    }

    private static void notContainChinese(String name, Object value) {
        if (value == null) {
            return;
        }
        if (StringUtils.isContainChinese((String) value)) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL_CHARACTER, name);
        }
    }

    private static void minLength(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        // 读取注解中的最大值
        MinLength minLength = field.getAnnotation(MinLength.class);
        if (((String) value).length() < minLength.value()) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_LENGTH_ERROR, name);
        }
    }

    private static void maxLength(Field field, String name, Object value) {
        if (value == null) {
            return;
        }
        // 读取注解中的最大值
        MaxLength maxLength = field.getAnnotation(MaxLength.class);
        if (((String) value).length() > maxLength.value()) {
            throw new ParamValidateIllegalException(ParamValidateError.PARAM_LENGTH_ERROR, name);
        }
    }

    /**
     * 参数必输校验
     *
     * @param name
     * @param value
     */
    private static void notNull(String name, Object value) {
        if (value == null) {
            throwMissParamException(name);
        }
        if (value instanceof String && StringUtils.isEmpty((String) value)) {
            throwMissParamException(name);
        }
        if (value instanceof List && CollectionUtils.isEmpty((List) value)) {
            throwMissParamException(name);
        }
    }

    /**
     * 参数必须为空校验
     *
     * @param name
     * @param value
     */
    private static void isNull(String name, Object value) {
        if (value != null) {
            throwMissParamException(name);
        }
    }

    public static void throwIllegalParamException(String columnName) {
        throw new ParamValidateIllegalException(ParamValidateError.PARAM_ILLEGAL, columnName);
    }

    public static void throwMissParamException(String columnName) {
        throw new ParamValidateMissException(ParamValidateError.PARAM_MISS_ERROR, columnName);
    }
}
