package com.sunyard.woopay.common.core.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;

/**
 * @Description 有关数字操作的常用函数.
 * @Author zhangxin
 * @Date 2018/6/26 10:22
 * @Version 1.0
 */
public class NumberUtils {
    public static final String BYTE = "byte";

    public static final String SHORT = "short";

    public static final String INTEGER = "int";

    public static final String LONG = "long";

    public static final String BIGINT = "bigint";

    public static final String FLOAT = "float";

    public static final String DOUBLE = "double";

    public static final String DECIMAL = "decimal";

    /**
     * @author zhangxin
     * @description 判断一个字符串是否为有效的java语言表达的数字.
     * 有效的数字包含16进制表示的0x开头的或者指定某种类型的例如(123L)
     * Null and 空字符串会返回false
     * @date 2018/6/26 10:24
     * @params [str]
     * @return boolean
     **/
    public static final boolean isNumber(final String str) {
        return org.apache.commons.lang.math.NumberUtils.isNumber(str);
    }

    /**
     * @author zhangxin
     * @description 解析字符串转换为指定类型的数字
     * <p>
     * <ul>
     * <li>'byte'对应{@link Byte}</li>
     * <li>'short'对应{@link Short}</li>
     * <li>'int'对应{@link Integer}</li>
     * <li>'long'对应{@link Long}</li>
     * <li>'bigint'对应{@link BigInteger}</li>
     * <li>'float'对应{@link Float}</li>
     * <li>'double'对应{@link Double}</li>
     * <li>'decimal'对应{@link BigDecimal}</li>
     * </ul>
     * @date 2018/6/26 10:49
     * @params [text, type]
     * @return T
     **/
    public static final <T extends Number> T parse(String text, String type) {
        return ((T) org.springframework.util.NumberUtils.parseNumber(text, getType(type)));
    }

    private static final Class<? extends Number> getType(String type) {
        if (BYTE.equals(type)) {
            return Byte.class;
        }

        if (SHORT.equals(type)) {
            return Short.class;
        }

        if (INTEGER.equals(type)) {
            return Integer.class;
        }
        if (LONG.equals(type)) {
            return Long.class;
        }
        if (BIGINT.equals(type)) {
            return BigInteger.class;
        }
        if (FLOAT.equals(type)) {
            return Float.class;
        }
        if (DOUBLE.equals(type)) {
            return Double.class;
        }

        if (DECIMAL.equals(type)) {
            return BigDecimal.class;
        }
        throw new IllegalArgumentException("Illegal number type [" + type + "].");
    }

    /**
     * @author zhangxin
     * @description 解析字符串转换为BigDecimal
     * @date 2018/6/26 10:51
     * @params [text]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal parse(String text) {
        return (BigDecimal) org.springframework.util.NumberUtils.parseNumber(text, getType(DECIMAL));
    }

    /**
     * @author zhangxin
     * @description 通过指定的格式对指定的数字进行格式化处理.
     * @date 2018/6/26 10:53
     * @params [number, pattern]
     * pattern 用法：
     * 取一位整数：0
     * 取一位整数和两位小数：0.00
     * 取两位整数和三位小数，整数不足部分以0填补：00.000
     * 取所有整数部分：#
     * 以百分比方式计数，并取两位小数：#.##%
     * 显示为科学计数法，并取五位小数：#.#####E0
     * 显示为科学计数法，并取四位小数：00.####E0
     * 每三位以逗号进行分隔：,###
     * 将格式嵌入文本：(自定义)光速大小为每秒,###米
     * 依靠0和#占位符来指定数字的长度，0表示位数不足以0填充，#则不会补充
     * @return java.lang.String
     **/
    public static final String fmt(Number number, String pattern) {
        DecimalFormat format = new DecimalFormat(pattern);
        return format.format(number);
    }

    /**
     * @author zhangxin
     * @description 金额元转为分
     * @date 2018/6/26 11:09
     * @params [yuanObject]
     * @return long
     **/
    public static final long yuanToCent(Object yuanObject) {
        BigDecimal yuan = toDecimal(yuanObject);
        yuan = yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal bg = yuan.multiply(new BigDecimal(100));
        return bg.longValue();
    }

    /**
     * @author zhangxin
     * @description 金额元转为分,并且分以字符串表示
     * @date 2018/6/26 11:13
     * @params [yuanObject]
     * @return java.lang.String
     **/
    public static final String yuanToCentString(Object yuanObject) {
        return String.valueOf(yuanToCent(yuanObject));
    }
    /**
     * @author zhangxin
     * @description 金额分转为元
     * @date 2018/6/26 11:10
     * @params [cent]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal centToYuan(String cent) {
        BigDecimal yuan = new BigDecimal(cent).divide(new BigDecimal(100));
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * @author zhangxin
     * @description 金额分转为元
     * @date 2018/6/26 11:11
     * @params [cent]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal centToYuan(Object cent) {
        if(cent == null){
            throw new IllegalArgumentException("cent should not be null.");
        }
        return centToYuan(cent.toString());
    }

    /**
     * @author zhangxin
     * @description 金额分转为元
     * @date 2018/6/26 11:11
     * @params [cent]
     * @return java.lang.String
     **/
    public static final String centToYuanAsString(String cent) {
        return centToYuan(cent).toString();
    }

    /**
     * @author zhangxin
     * @description 将一个指定的对象转换为Bigdecimal
     * @date 2018/6/26 11:08
     * @params [o]
     * @return java.math.BigDecimal
     **/
    public static BigDecimal toDecimal(Object o){
        BigDecimal result = null;
        if (o instanceof String) {
            result = org.springframework.util.NumberUtils.parseNumber((String) o, BigDecimal.class);
        } else if (o instanceof Number) {
            result = org.springframework.util.NumberUtils.convertNumberToTargetClass((Number) o, BigDecimal.class);
        } else {
            throw new IllegalArgumentException("Substract param a  type illegal [" + o + "].");
        }
        return result;
    }

    /**
     * @author zhangxin
     * @description 加法运算
     * @date 2018/6/26 11:16
     * @params [mathContext, a, b]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal add(MathContext mathContext, Object a, Object... b) {
        if (mathContext == null) {
            mathContext = new MathContext(2, RoundingMode.HALF_UP);
        }
        BigDecimal aDecimal = toDecimal(a);
        for (Object num : b) {
            BigDecimal tmp = toDecimal(num);
            aDecimal = aDecimal.add(tmp);
        }
        return aDecimal.setScale(mathContext.getPrecision(), mathContext.getRoundingMode());
    }

    /**
     * @author zhangxin
     * @description 加法运算
     * @date 2018/6/26 11:15
     * @params [a, b]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal add(Object a,Object... b) {
        return add(new MathContext(2, RoundingMode.HALF_UP), a, b);
    }

    /**
     * @author zhangxin
     * @description 减法运算
     * @date 2018/6/26 11:19
     * @params [mathContext, a, b]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal subtract(MathContext mathContext, Object a, Object... b) {
        if (mathContext == null) {
            mathContext = new MathContext(2, RoundingMode.HALF_UP);
        }
        BigDecimal aDecimal = toDecimal(a);
        for (Object num : b) {
            BigDecimal tmp = toDecimal(num);
            aDecimal = aDecimal.subtract(tmp);
        }
        return aDecimal.setScale(mathContext.getPrecision(), mathContext.getRoundingMode());

    }

    /**
     * @author zhangxin
     * @description 减法运算
     * @date 2018/6/26 11:19
     * @params [a, b]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal subtract(Object a, Object... b) {
        return subtract(new MathContext(2, RoundingMode.HALF_UP), a, b);
    }

    /**
     * @author zhangxin
     * @description 乘法运算
     * @date 2018/6/26 11:20
     * @params [mathContext, a, b]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal multiply(MathContext mathContext, Object a, Object... b) {
        if (mathContext == null) {
            mathContext = new MathContext(2, RoundingMode.HALF_UP);
        }
        BigDecimal aDecimal = toDecimal(a);
        for (Object num : b) {
            BigDecimal tmp = toDecimal(num);
            aDecimal = aDecimal.multiply(tmp);
        }
        return aDecimal.setScale(mathContext.getPrecision(), mathContext.getRoundingMode());
    }

    /**
     * @author zhangxin
     * @description 乘法运算
     * @date 2018/6/26 11:20
     * @params [a, b]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal multiply(Object a, Object... b) {
        return multiply(new MathContext(2, RoundingMode.HALF_UP), a, b);
    }

    /**
     * @author zhangxin
     * @description 除法运算
     * @date 2018/6/26 11:16
     * @params [mathContext, a, b]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal divide(MathContext mathContext, Object a, Object ...b) {
        if (mathContext == null) {
            mathContext = new MathContext(2, RoundingMode.HALF_UP);
        }
        BigDecimal aDecimal = toDecimal(a);
        for (Object num : b) {
            BigDecimal tmp = toDecimal(num);
            aDecimal = aDecimal.divide(tmp);
        }
        return aDecimal.setScale(mathContext.getPrecision(), mathContext.getRoundingMode());
    }

    /**
     * @author zhangxin
     * @description 除法运算
     * @date 2018/6/26 11:21
     * @params [a, b]
     * @return java.math.BigDecimal
     **/
    public static final BigDecimal divide(Object a, Object... b) {
        return divide(new MathContext(2, RoundingMode.HALF_UP), a, b);
    }

    public static boolean compareTo(Integer a, int b){
        return a != null && a > b ? true : false ;
    }
}
