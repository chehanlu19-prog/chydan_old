package com.sunyard.woopay.common.core.util;

import org.apache.commons.lang.time.FastDateFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

/**
 * @Description 日期相关工具类封装
 * @Author zhangxin
 * @Date 2018/6/26 14:24
 * @Version 1.0
 */
public final class DateUtils {

    private final static Logger log = LoggerFactory.getLogger(DateUtils.class);

    /**
     * 日期格式 'MMdd'.
     */
    public static final String STYLE_MMDD = "MMdd";

    /**
     * 日期格式 'HHmmss'.
     */
    public static final String STYLE_HHMMSS_24 = "HHmmss";


    /**
     * 日期格式 'MMddHHmmss'.
     */
    public static final String STYLE_MMDDHHMMSS_24 = "MMddHHmmss";

    /**
     * 日期格式 'yyyy-MM-dd HH:mm:ss.SSS'.
     */
    public static final String STYLE_TRANS_TIME = "yyyy-MM-dd HH:mm:ss.SSS";

    /**
     * 日期格式 'yyyy-MM-dd HH:mm:ss'.
     */
    public static final String STYLE_FULL = "yyyy-MM-dd HH:mm:ss";

    /**
     * 日期格式 'yyyy-MM-dd'.
     */
    public static final String STYLE_SIMPLE_DATE = "yyyy-MM-dd";

    /**
     * 日期格式 'yyyyMMdd'.
     */
    public static final String STYLE_YYYYMMDD = "yyyyMMdd";

    /**
     * 日期格式 'yyyy'.
     */
    public static final String STYLE_YYYY = "yyyy";

    /**
     * 日期格式 'yyyyMMddHHmmss'.
     */
    public static final String STYLE_YYYYMMDDHHMMSS_24 = "yyyyMMddHHmmss";

    public static final String STYLE_TRANS_TIME_NO_SEP = "yyyyMMddHHmmssSSS";

    /**
     * 日期格式 'MM'.
     */
    public static final String STYLE_MM = "MM";

    /**
     * 日期格式 'dd'.
     */
    public static final String STYLE_DD = "dd";

    /**
     * 'yyyyMMdd'格式的正则表达式.
     */
    public static final String REGEXP_YYYYMMDD = "^\\d{8}$";
    private static FastDateFormat fastDateFormat;
    public static final String FORMAT_YYYYMMDD = "yyyyMMdd";
	public static final String FORMAT_YYYYMM = "yyyyMM";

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
     * @description 获取系统日期时间
     * @date 2018/6/26 14:33
     * @params []
     **/
    public static final String getDateTime() {
        return format(new Date(), STYLE_YYYYMMDDHHMMSS_24);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 根据指定格式返回当前时间
     * @date 2018/6/26 14:35
     * @params [format]
     **/
    public static final String getDateTime(String format) {
        return format(new Date(), format);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 转换为日期格式字符串
     * @date 2018/6/26 14:42
     * @params [date]
     **/
    public static final String toDateStr(Date date) {
        return format(date, STYLE_YYYYMMDD);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 转换为时间格式字符串
     * @date 2018/6/26 14:42
     * @params [date]
     **/
    public static final String toTimeStr(Date date) {
        return format(date, STYLE_HHMMSS_24);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 转换为默认的日期时间格式字符串
     * @date 2018/6/26 14:43
     * @params [date]
     **/
    public static final String toDateTimeStr(Date date) {
        return format(date, STYLE_YYYYMMDDHHMMSS_24);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 转换为指定格式的字符串
     * @date 2018/6/26 14:45
     * @params [date, format]
     **/
    public static final String toStr(Date date, String format) {
        return format(date, format);
    }

    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 将日期字符串转换为日期对象
     * @date 2018/6/26 14:48
     * @params [dateStr, format]
     **/
    public static final Date parse(String dateStr, String format) {
        Assert.notNull(dateStr, "dateStr is required");
        Assert.notNull(format, "format is required");
        try {
            return new SimpleDateFormat(format).parse(dateStr);
        } catch (ParseException e) {
            throw new RuntimeException("string date value[" + dateStr + "] parsing using [" + format + "] parse error");
        }
    }

    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 将日期字符串转换为日期对象
     * @date 2018/6/26 15:20
     * @params [dateStr, format]
     **/
    public static final Date toDate(String dateStr, String format) {
        return parse(dateStr, format);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 转换日期字符串为指定格式
     * @date 2018/6/26 14:53
     * @params [dateStr, newFormat, oldFormat]
     **/
    public static String formatDateTime(String dateStr, String newFormat, String oldFormat) {
        if (isValidDate(dateStr, oldFormat)) {
            Date date = parse(dateStr, oldFormat);
            return format(date, newFormat);
        } else {
            return "";
        }
    }

    /**
     * @return boolean
     * @author zhangxin
     * @description 校验是否为指定格式的日期字符串
     * @date 2018/6/26 14:53
     * @params [strDate, format]
     **/
    public static boolean isValidDate(String strDate, String format) {
        String e = format(parse(strDate, format), format);
        return e.equals(strDate);
    }


    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 指定日期、指定字段的时间改变(负数为减)
     * @date 2018/6/26 15:02
     * @params [date, counts, dateField]
     **/
    public static final Date addDateTime(Date date, int counts, int dateField) {
        Assert.notNull(date, "date is required");
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(date);
        gc.add(dateField, counts);
        return gc.getTime();
    }


    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 日期增加指定天数
     * @date 2018/6/26 15:13
     * @params [date, days]
     **/
    public static final Date addDate(Date date, int days) {
        return addDateTime(date, days, Calendar.DATE);
    }

    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 日期减少指定天数
     * @date 2018/6/26 15:13
     * @params [date, days]
     **/
    public static final Date subtractDate(Date date, int days) {
        return addDateTime(date, 0 - days, Calendar.DATE);
    }

    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 增加月份
     * @date 2018/6/26 15:15
     * @params [date, months]
     **/
    public static final Date addMonth(Date date, int months) {
        return addDateTime(date, months, Calendar.MONTH);
    }

    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 增加年份
     * @date 2018/6/26 15:17
     * @params [date, years]
     **/
    public static final Date addYear(Date date, int years) {
        return addDateTime(date, years, Calendar.YEAR);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 字符串格式日期的调整方法
     * @date 2018/6/26 15:22
     * @params [dateStr, days, format]
     **/
    public static final String addDate(String dateStr, int days, String format) {
        Date date = toDate(dateStr, format);
        Date addDate = addDateTime(date, days, Calendar.DATE);
        return toStr(addDate, format);
    }

    /**
     * 获取之前若干天的字符串日期
     *
     * @param dateStr
     * @param days
     * @param format
     * @return
     */
    public static final String subtractDate(String dateStr, int days, String format) {
        Date date = toDate(dateStr, format);
        Date addDate = addDateTime(date, 0 - days, Calendar.DATE);
        return toStr(addDate, format);
    }


    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 字符串格式日期的月份调整方法
     * @date 2018/6/26 15:23
     * @params [dateStr, months, format]
     **/
    public static final String addMonth(String dateStr, int months, String format) {
        Date date = toDate(dateStr, format);
        Date addDate = addDateTime(date, months, Calendar.MONTH);
        return toStr(addDate, format);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 字符串格式日期的年份调整方法
     * @date 2018/6/26 15:24
     * @params [dateStr, years, format]
     **/
    public static final String addYear(String dateStr, int years, String format) {
        Date date = toDate(dateStr, format);
        Date addDate = addDateTime(date, years, Calendar.YEAR);
        return toStr(addDate, format);
    }

    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 获取指定月份最后一天
     * @date 2018/6/26 15:26
     * @params [date]
     **/
    public static final Date lastDateOfMonth(Date date) {
        Assert.notNull(date, "date is required");
        // 获取下个月第一天
        Date nextMonth = addMonth(firstDateOfMonth(date), 1);
        return subtractDate(nextMonth, 1);
    }


    /**
     * @return java.util.Date
     * @author zhangxin
     * @description 获取指定月份第一天
     * @date 2018/6/26 15:37
     * @params [date]
     **/
    public static final Date firstDateOfMonth(Date date) {
        // 获取当月第一天
        String dateStr = toDateStr(date);
        String firstDateStr = new StringBuilder().append(dateStr.substring(0, 6)).append("01").toString();
        return toDate(firstDateStr, STYLE_YYYYMMDD);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 获取当月最后一天
     * @date 2018/6/26 15:40
     * @params [dateStr, format]
     **/
    public static final String lastDateOfMonth(String dateStr, String format) {
        // 转换为日期
        Date date = toDate(dateStr, format);
        return toStr(lastDateOfMonth(date), format);
    }

    /**
     * @return java.lang.String
     * @author zhangxin
     * @description 获取指定月份第一天
     * @date 2018/6/26 15:43
     * @params [dateStr, format]
     **/
    public static final String firstDateOfMonth(String dateStr, String format) {
        // 获取当月第一天
        Date date = toDate(dateStr, format);
        return toStr(firstDateOfMonth(date), format);
    }

    /**
     * @return long
     * @author zhangxin
     * @description 计算日期差
     * @date 2018/6/26 15:45
     * @params [start, end]
     **/
    public static final long getTwoDateMinus(Date start, Date end) {
        long sec1 = start.getTime();
        long sec2 = end.getTime();
        long minus = sec2 - sec1;
        if (minus < 0L) {
            minus = 0L - minus;
        }
        long day = 86400000L;
        return minus / day;
    }

    /**
     * @return java.util.Calendar
     * @author zhangxin
     * @description 去除时分秒毫秒
     * @date 2018/6/26 15:47
     * @params [date]
     **/
    public static Calendar clearHHmmssSSS(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return clearHHmmssSSS(calendar);
    }

    /**
     * @return java.util.Calendar
     * @author zhangxin
     * @description 去除时分秒毫秒
     * @date 2018/6/26 15:47
     * @params [calendar]
     **/
    public static Calendar clearHHmmssSSS(Calendar calendar) {
        calendar.set(Calendar.HOUR, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar;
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

    /**
     * @return boolean
     * @author zhangxin
     * @description 判断两个日期是否同一天
     * @date 2018/6/26 16:04
     * @params [date1, date2]
     **/
    public static boolean isSameDate(Date date1, Date date2) {
        if (null == date1 || null == date2) {
            return false;
        }
        return StringUtils.equals(toDateStr(date1), toDateStr(date2));
    }

    /**
     * @return java.lang.String
     * @author caodaoqiang
     * @description 获取当前系统时间，根据超时时间（分钟），计算出时间节点
     * @date 2018/7/19 15:39
     * @params [m]
     **/
    public static final String addTimeMs(int outTime) {
        SimpleDateFormat date = new SimpleDateFormat(STYLE_YYYYMMDDHHMMSS_24);
        long curren = System.currentTimeMillis() + outTime * 1000 * 60;
        return date.format(new Date(curren));
    }

    /**
     * 将yyyy-MM-dd HH:mm:ss 格式转化为 yyyyMMddHHmmss格式
     *
     * @param date
     * @return
     */
    public static String yy_MM_ddToyyMMdd(String date) {
        if (!StringUtils.isEmpty(date)) {
            //如果date 是 yyyy-MM-dd HH:mm:ss格式
            if (date.length() == 19) {
                String yyyy = date.substring(0, 4);
                String MM = date.substring(5, 7);
                String dd = date.substring(8, 10);
                String hh = date.substring(11, 13);
                String mm = date.substring(14, 16);
                String ss = date.substring(17, 19);
                return yyyy + MM + dd + hh + mm + ss;
            } else {
                if (date.contains("_")) {
                    date.replace("_", "");
                } else if (date.contains(":")) {
                    date.replace(":", "");
                } else if (date.contains("-")) {
                    date.replace("-", "");
                }
                return date;
            }
        }
        return "";
    }


    /**
     * 将'yyyyMMdd'格式字符串，转换为'yyyy-MM-dd'
     *
     * @param date
     * @return
     */
    public static String yyMMddToyy_MM_dd(String date) {
        if (date != null && !StringUtils.isEmpty(date)) {
            String yyyy = date.substring(0, 4);
            String MM = date.substring(4, 6);
            String dd = date.substring(6, 8);
            if (date.length() > 8) {
                String hhss = date.substring(8, date.length());
                return yyyy + "-" + MM + "-" + dd + " " + hhss;
            }
            return yyyy + "-" + MM + "-" + dd;
        }
        return "";
    }

    public static String pollTime(String txnTime, String nextTime) {
        int hh = Integer.parseInt(txnTime.substring(0, 2));
        int mi = Integer.parseInt(txnTime.substring(2, 4));
        int ss = Integer.parseInt(txnTime.substring(4, 6));

        long count = hh * 60 * 60 + mi * 60 + ss + Long.valueOf(nextTime);

        int temp = 0;
        StringBuffer sb = new StringBuffer();
        temp = (int) count / 3600;
        sb.append((temp < 10) ? "0" + temp : "" + temp);

        temp = (int) count % 3600 / 60;
        sb.append((temp < 10) ? "0" + temp : "" + temp);

        temp = (int) count % 3600 % 60;
        sb.append((temp < 10) ? "0" + temp : "" + temp);

        return sb.toString();

    }

    public static String date2Str(Date date, String format) {
        fastDateFormat = FastDateFormat.getInstance(format);
        return fastDateFormat.format(date);
    }

    public static String date2Str(Date date) {
        String format = "yyyy-MM-dd HH:mm:ss";
        return date2Str(date, format);
    }

    /**
     * @return java.lang.String
     * @author caodaoqiang
     * @description 转换支付宝超时时间格式，例：5m
     * @date 2018/7/26 16:43
     * @params [outTime]
     **/
    public static final String toMinute(int outTime) {
        return String.valueOf(outTime + "m");
    }

    /*public static void main(String[] args) {
        String timeScope = "080000235959";
        int startTime = Integer.valueOf(timeScope.substring(0, 6));
        int endTime = Integer.valueOf(timeScope.substring(6));
        // 获取当前系统时间
        String sysTime = DateUtils.getTime();
        if(startTime <= Integer.valueOf(timeScope) && endTime >= Integer.valueOf(timeScope)){
            System.out.println("ok");
        }else {
            System.out.println("no");
        }
    }*/

    /*
     * 将时间转换为时间戳
     */
    public static Long dateToStamp(String dateStr) {
        Long times = null;
        try {
            SimpleDateFormat oldFormat = new SimpleDateFormat("yyyyMMddHHmmss");
            times = oldFormat.parse(dateStr).getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return times;
    }

    /*
     * 将时间戳转换为时间
     */
    public static String stampToDate(String s) {
        String res;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long lt = new Long(s);
        Date date = new Date(lt);
        res = simpleDateFormat.format(date);
        return res;
    }

    /**
     * Offset日期时间转换
     *
     * @param text
     * @return
     */
    public static OffsetDateTime parseByYmdhms(String text) {
        String text1 = toDateStr(text);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime localDateTime = LocalDateTime.parse(text1, formatter);
        OffsetDateTime dateTime = OffsetDateTime.of(localDateTime, ZoneOffset.of("+08:00"));
        return dateTime;
    }


    public static void main(String[] args) {
        try {
            //        System.out.println(parseByYmdhms("20210625150100"));
            System.out.println(OffsetDateTime.now());
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//            LocalDateTime localDateTime = LocalDateTime.parse("2021-06-25 15:00:00", formatter);
//            OffsetDateTime dateTime = OffsetDateTime.of(localDateTime, ZoneOffset.of("+08:00"));
//            System.out.println(dateTime);
//
//            OffsetDateTime dateTime1 = OffsetDateTime.of(2021, 6, 25, 16 , 7, 0, 0, ZoneOffset.of("+08:00"));
//            System.out.println(dateTime1);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String toDateStr(String date) {
        if (date != null && !StringUtils.isEmpty(date)) {
            String yyyy = date.substring(0, 4);
            String MM = date.substring(4, 6);
            String dd = date.substring(6, 8);
            String HH = date.substring(8, 10);
            String mm = date.substring(10, 12);
            String ss = date.substring(12, 14);
            return yyyy + "-" + MM + "-" + dd + " " + HH + ":" + mm + ":" + ss;
        }
        return "";
    }

    public static String toDateYmdStr(String date) {
        if (date != null && !StringUtils.isEmpty(date)) {
            String yyyy = date.substring(0, 4);
            String MM = date.substring(4, 6);
            String dd = date.substring(6, 8);
            return yyyy + "-" + MM + "-" + dd;
        }
        return "";
    }

    /**
     * 将日期中的斜线（或横线）去掉
     */
    public static String cutDateStr(String date) {
        if (date != null && date.length() == 10) {
            return date.substring(0, 4) + date.substring(5, 7) + date.substring(8, 10);
        } else {
            return date;
        }
    }

    public static String getSymDate(String date) {
        if (date == null || date.length() != 8) {
            return date;
        }
        return date.substring(0, 4) + "/"
                + date.substring(4, 6) + "/"
                + date.substring(6, 8);
    }

    public static String getSymTime(String date) {
        if (date == null || date.length() != 6) {
            return date;
        }

        return date.substring(0, 2) + ":"
                + date.substring(2, 4) + ":"
                + date.substring(4, 6);
    }

    /**
     * 判断是否是过去的日期
     *
     * @param orgCutDate 输入的日期
     * @return
     */
    public static boolean isPastDate(String orgCutDate) {

        boolean flag = false;

        //格式化日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.CHINA);

        //在日期字符串非空时执行
        if (orgCutDate != null && !"".equals(orgCutDate)) {
            try {

                //将字符串转为日期格式，如果此处字符串为非合法日期就会抛出异常。
                Date pastDate = sdf.parse(orgCutDate);

                if (pastDate.after(new Date())) {
                    flag = true;
                }

            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return flag;
    }


	/**
	 * Str转localDateTime
	 * @param str
	 * @param patten
	 * @return
	 */
	public static LocalDateTime toLocalDateStr(String str, String patten) {

		try {
			if( STYLE_TRANS_TIME_NO_SEP.equals(patten)){
				DateTimeFormatter formatter = new DateTimeFormatterBuilder().appendPattern("yyyyMMddHHmmss")
						.appendValue(ChronoField.MILLI_OF_SECOND, 3).toFormatter();
				return LocalDateTime.parse( str ,formatter);
			}else if( STYLE_TRANS_TIME.equals(patten) ){
				DateTimeFormatter formatter = new DateTimeFormatterBuilder().appendPattern("yyyy-MM-dd HH:mm:ss")
						.appendValue(ChronoField.MILLI_OF_SECOND, 3).toFormatter();
				return LocalDateTime.parse( str ,formatter);
			}else {
				return LocalDateTime.parse(str, DateTimeFormatter.ofPattern(patten));
			}
		}catch (DateTimeParseException ex){
			return null;
		}catch (RuntimeException ex){
			return null;
		}
	}





    /*public static void main(String[] args) {
        System.out.println(isPastDate("20191014"));
    }*/

}
