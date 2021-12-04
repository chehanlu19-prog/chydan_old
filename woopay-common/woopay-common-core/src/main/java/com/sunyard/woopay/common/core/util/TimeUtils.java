package com.sunyard.woopay.common.core.util;

import java.util.concurrent.TimeUnit;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/4 15:39
 */
public class TimeUtils {

    /**
     * 分钟向上转换
     *
     * @param minutes
     * @param destinationUnit
     * @return
     */
    public static double minutesToUpUnit(double minutes, TimeUnit destinationUnit) {
        switch (destinationUnit) {
            case HOURS:
                return minutes / 60.0D;
            case DAYS:
                return minutes / 1440.0D;
            default:
                return minutes;
        }
    }

    /**
     * 分钟往下转换
     *
     * @param minutes
     * @param destinationUnit
     * @return
     */
    public static long minutesToLowUnit(int minutes, TimeUnit destinationUnit) {
        switch (destinationUnit) {
            case NANOSECONDS:
                return minutes * 60 * 1000000000L;
            case MICROSECONDS:
                return minutes * 60 * 1000000L;
            case MILLISECONDS:
                return minutes * 60000;
            case SECONDS:
                return minutes * 60;
            default:
                return minutes;
        }
    }

    /**
     * 分转秒
     * @param minutes
     * @return
     */
    public static int minutesToMilliseconds(int minutes) {
        return minutes * 60000;
    }
}
