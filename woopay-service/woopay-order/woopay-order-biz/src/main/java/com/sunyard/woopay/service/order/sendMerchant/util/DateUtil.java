package com.sunyard.woopay.service.order.sendMerchant.util;

import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Description 日期相关工具类封装
 * @Author zhangxin
 * @Date 2018/6/26 14:24
 * @Version 1.0
 */
@Slf4j
public final class DateUtil {

    /**
     * 日期格式 'HHmmss'.
     */
    public static final String STYLE_HHMMSS_24 = "HHmmss";


    /**
     * 日期格式 'yyyyMMdd'.
     */
    public static final String STYLE_YYYYMMDD = "yyyyMMdd";


    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 获取系统机器日期
     * @date 2018/6/26 14:26
     * @params []
     **/
    public static final String getDate() {
        return format(new Date(), STYLE_YYYYMMDD);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 获取系统机器时间hhmmss
     * @date 2018/6/26 14:26
     * @params []
     **/
    public static final String getTime() {
        return format(new Date(), STYLE_HHMMSS_24);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 使用指定的格式对指定的日期进行格式化.
     * @date 2018/6/26 14:28
     * @params [date, pattern]
     **/
    public static final String format(Date date, String pattern) {
        return new SimpleDateFormat(pattern).format(date);
    }
}
