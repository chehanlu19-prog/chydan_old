package com.sunyard.woopay.common.core.constant.regEx;

/**
 * @author wd
 * @program: woopay
 * @description: 正则表达类
 * @date 2021-04-14 13:54:50
 * @Version 1.0
 */
public final class Regulars {

    /**
     * 非零正整数
     */
    public static String regEx1 = "^[1-9]\\d*$";
    /**
     * 数字，字母，下划线
     */
    public final static String regEx2 = "^[0-9a-zA-Z_]{1,}$";
    /**
     * 网址  (匹配完整域名的正则表达式:例如：baidu.com)
     */
    public final static String regEx3 = "^(?=^.{3,255}$)[a-zA-Z0-9][-a-zA-Z0-9]{0,62}(\\.[a-zA-Z0-9][-a-zA-Z0-9]{0,62})+$";
    /**
     * Email地址
     */
    public static String regEx4 = "^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*$";
    /**
     * 手机号码
     */
    public final static String regEx5 = "^(13[0-9]|14[5|7]|15[0|1|2|3|5|6|7|8|9]|18[0|1|2|3|5|6|7|8|9])\\d{8}$";
    /**
     * 座机电话号码（国内）
     */
    public final static String regEx6 = "\\d{3}-\\d{8}|\\d{4}-\\d{7}";
    /**
     * 金额的输入格式
     */
    public static String regEx7 = "^[1-9][0-9]*$";
    /**
     * IP地址
     */
    public static String regEx8 = "((?:(?:25[0-5]|2[0-4]\\\\d|[01]?\\\\d?\\\\d)\\\\.){3}(?:25[0-5]|2[0-4]\\\\d|[01]?\\\\d?\\\\d)) ";
    /**
     * 汉字
     */
    public static String regEx9 = "^[\\u4e00-\\u9fa5]{0,}$";
    /**
     * 英文和数字
     */
    public static String regEx10 = "^[A-Za-z0-9]+$";
    /**
     * 金额正则,可以没有小数，小数最多不超过两位
     */
    public static String regEx11 = "\\d+(\\.\\d{1,2})?";
    /**
     * 网址 （例如：http://www.baidu.com）
     */
    public final static String regEx12 = "^(http|https|ftp)\\://([a-zA-Z0-9\\.\\-]+(\\:[a-zA-Z0-9\\.&%\\$\\-]+)*@)?((25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9])\\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9]|0)\\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[1-9]|0)\\.(25[0-5]|2[0-4][0-9]|[0-1]{1}[0-9]{2}|[1-9]{1}[0-9]{1}|[0-9])|([a-zA-Z0-9\\-]+\\.)*[a-zA-Z0-9\\-]+\\.[a-zA-Z]{2,4})(\\:[0-9]+)?(/[^/][a-zA-Z0-9\\.\\,\\?\\'\\\\/\\+&%\\$#\\=~_\\-@]*)*$\n";
    /**
     *
     */
    public final static String regEx13 = "((http|ftp|https):\\/\\/[\\w\\-_]+(\\.[\\w\\-_]+)+([\\w\\-\\.,@?^=%&:/~\\+#]*[\\w\\-\\@?^=%&/~\\+#])?)";
    /**
     * http url （例如：http://www.tetet.com/index.html?q=1&m=test）
     */
    public final static String regEx14 = "^(?=^.{3,255}$)(http(s)?:\\/\\/)?(www\\.)?[a-zA-Z0-9][-a-zA-Z0-9]{0,62}(\\.[a-zA-Z0-9][-a-zA-Z0-9]{0,62})+(:\\d+)*(\\/\\w+\\.\\w+)*([\\?&]\\w+=\\w*)*$";
    /**
     *
     */
    public final static String regEx15 = "^[0-9a-zA-Z_-]{1,}$";


}
