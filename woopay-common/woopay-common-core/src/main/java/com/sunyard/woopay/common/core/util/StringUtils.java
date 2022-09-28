package com.sunyard.woopay.common.core.util;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @Description <ul>
 * <li><b>createId</b> - 利用UUID生成唯一编号</li>
 * <li><b>isEmpty</b> - 判断字符串是否为空</li>
 * <li><b>isNotEmpty</b> - 判断字符串是否不为空</li>
 * <li><b>equals</b> - 判断两个字符串是否相等(null-safe)</li>
 * <li><b>startsWith</b> - 判断字符串是否以指定开头( null-safe)</li>
 * <li><b>endsWith</b> - 判断字符串是否以指定的结尾( null-safe)</li>
 * <li><b>upperCase</b> - 字符都转换为大写( null-safe)</li>
 * <li><b>lowerCase</b> - 字符串转换为小写( null-safe)</li>
 * <li><b>swapCase</b> - 大小写字符互转( null-safe)</li>
 * <li><b>capitalize</b> - 首字母转大写( null-safe)</li>
 * <li><b>uncapitalize</b> - 首字母转小写( null-safe)</li>
 * <li><b>countMatches</b> - 匹配计数( null-safe)</li>
 * <li><b>trim</b> - 去空( null-safe)</li>
 * <li><b>isAlpha</b> - 判断是否字符( null-safe)</li>
 * <li><b>isNumeric</b> - 判断是否数字( null-safe)</li>
 * <li><b>isWhitespace</b> - 判断是否空白( null-safe)</li>
 * <li><b>isAsciiPrintable</b> - 判断是否Ascii可见字符( null-safe)</li>
 * <li><b>defaultString</b> - 避免为null</li>
 * <li><b>reverse</b> - 反转字符串( null-safe)</li>
 * <li><b>reverseDelimited</b> - 分隔字符反转字符串( null-safe)</li>
 * </ul>
 * @Author zhangxin
 * @Date 2018/6/25 15:44
 * @Version 1.0
 */
public class StringUtils {

    /**
     * 使用UUID生成序号
     *
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 16:59
     */
    public static String createId() {
        String result = UUID.randomUUID().toString().replace("-", "");
        int len = 32;
        if (result.length() > len) {
            result = result.substring(0, 31);
        }
        return result;
    }

    /**
     * 判断字符串为空
     *
     * @param str 需校验的字符串
     * @return boolean 字符串为空返回true
     * @author zhangxin
     * @date 2018/8/2 16:59
     */
    public static boolean isEmpty(final String str) {
        boolean result = false;
        if (null == str) {
            result = true;
        } else {
            result = org.springframework.util.StringUtils.isEmpty(str);
        }
        return result;
    }

    /**
     * 判断所有值都不为空
     *
     * @param str 需校验的字符串
     * @return boolean 字符串为空返回true
     * @author zhangxin
     * @date 2018/8/2 16:59
     */
    public static boolean isNotEmpty(String... str) {
        for (String a : str) {
            if (isEmpty(a)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断字符串不为空
     *
     * @param str 被校验字符串
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:00
     */
    public static boolean isNotEmpty(final String str) {
        return !isEmpty(str);
    }

    /**
     * 判断两个字符串是否相等
     *
     * @param str1
     * @param str2
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:00
     */
    public static boolean equals(final String str1, final String str2) {
        return str1 == null ? str2 == null : str1.equals(str2);
    }

    /**
     * 判断字符串是否以指定开头
     *
     * @param str
     * @param prefix
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:01
     */
    public static boolean startsWith(final String str, final String prefix) {
        if (str == null || prefix == null) {
            return str == null && prefix == null;
        }
        return str.startsWith(prefix);
    }

    /**
     * 判断字符串是否以指定的结尾
     *
     * @param str
     * @param suffix
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:01
     */
    public static boolean endsWith(final String str, final String suffix) {
        if (str == null || suffix == null) {
            return str == null && suffix == null;
        }
        return str.endsWith(suffix);
    }

    /**
     * 使用默认语言环境的规则将此 String 中的所有字符都转换为大写
     *
     * @param str
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:01
     */
    public static String upperCase(final String str) {
        if (str == null) {
            return null;
        }
        return str.toUpperCase();
    }

    /**
     * 使用给定 Locale 的规则将此 String 中的所有字符都转换为大写
     *
     * @param str
     * @param locale
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:02
     */
    public static String upperCase(final String str, final Locale locale) {
        if (str == null) {
            return null;
        }
        return str.toUpperCase(locale);
    }

    /**
     * 使用默认语言环境的规则将此 String 中的所有字符都转换为小写
     *
     * @param str
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:02
     */
    public static String lowerCase(final String str) {
        if (str == null) {
            return null;
        }
        return str.toLowerCase();
    }

    /**
     * 使用给定 Locale 的规则将此 String 中的所有字符都转换为小写
     *
     * @param str
     * @param locale
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:02
     */
    public static String lowerCase(final String str, final Locale locale) {
        if (str == null) {
            return null;
        }
        return str.toLowerCase(locale);
    }

    /**
     * 大小写互转
     *
     * @param str
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:02
     */
    public static String swapCase(final String str) {
        if (StringUtils.isEmpty(str)) {
            return str;
        }
        final char[] buffer = str.toCharArray();
        for (int i = 0; i < buffer.length; i++) {
            final char ch = buffer[i];
            if (Character.isUpperCase(ch)) {
                buffer[i] = Character.toLowerCase(ch);
            } else if (Character.isLowerCase(ch)) {
                buffer[i] = Character.toUpperCase(ch);
            }
        }
        return new String(buffer);
    }

    /**
     * 首字母转大写
     *
     * @param str
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:03
     */
    public static String capitalize(final String str) {
        int strLen;
        if (str == null || (strLen = str.length()) == 0) {
            return str;
        }
        char firstChar = str.charAt(0);
        if (Character.isTitleCase(firstChar)) {
            return str;
        }
        return new StringBuilder(strLen)
                .append(Character.toTitleCase(firstChar))
                .append(str.substring(1))
                .toString();
    }

    /**
     * 首字母转小写
     *
     * @param str
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:03
     */
    public static String uncapitalize(final String str) {
        int strLen;
        if (str == null || (strLen = str.length()) == 0) {
            return str;
        }
        char firstChar = str.charAt(0);
        if (Character.isLowerCase(firstChar)) {
            return str;
        }
        return new StringBuilder(strLen)
                .append(Character.toLowerCase(firstChar))
                .append(str.substring(1))
                .toString();
    }

    /**
     * 匹配计数
     *
     * @param str
     * @param sub
     * @return int
     * @author zhangxin
     * @date 2018/8/2 17:03
     */
    public static int countMatches(final String str, final String sub) {
        if (isEmpty(str) || isEmpty(sub)) {
            return 0;
        }
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    /**
     * 去空
     *
     * @param str
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:04
     */
    public static String trim(final String str) {
        return str == null ? null : str.trim();
    }

    /**
     * 判断是否字符
     *
     * @param str
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:04
     */
    public static boolean isAlpha(final String str) {
        if (isEmpty(str)) {
            return false;
        }
        final int sz = str.length();
        for (int i = 0; i < sz; i++) {
            if (Character.isLetter(str.charAt(i)) == false) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否数字
     *
     * @param str
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:04
     */
    public static boolean isNumeric(final String str) {
        if (isEmpty(str)) {
            return false;
        }
        final int sz = str.length();
        for (int i = 0; i < sz; i++) {
            if (Character.isDigit(str.charAt(i)) == false) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否空白
     *
     * @param str
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:04
     */
    public static boolean isWhitespace(final String str) {
        if (str == null) {
            return false;
        }
        final int sz = str.length();
        for (int i = 0; i < sz; i++) {
            if (Character.isWhitespace(str.charAt(i)) == false) {
                return false;
            }
        }
        return true;
    }

    /**
     * 是否Ascii可见字符
     *
     * @param str
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:04
     */
    public static boolean isAsciiPrintable(final String str) {
        if (str == null) {
            return false;
        }
        final int sz = str.length();
        for (int i = 0; i < sz; i++) {
            if (isAsciiPrintable(str.charAt(i)) == false) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否Ascii
     *
     * @param ch
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:05
     */
    public static boolean isAsciiPrintable(final char ch) {
        return ch >= 32 && ch < 127;
    }

    /**
     * 默认避免为null，字符处理
     *
     * @param str
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:05
     */
    public static String defaultString(final String str) {
        return str == null ? "" : str;
    }

    /**
     * 翻转字符串
     *
     * @param str
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:05
     */
    public static String reverse(final String str) {
        if (str == null) {
            return null;
        }
        return new StringBuilder(str).reverse().toString();
    }

    /**
     * 分隔字符串反转
     *
     * @param str
     * @param separatorChar
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:06
     */
    public static String reverseDelimited(final String str, final char separatorChar) {
        if (str == null) {
            return null;
        }
        final String[] strs = split(str, separatorChar);
        reverse(strs);
        return join(strs, separatorChar);
    }

    public static String[] split(final String str, final char separatorChar) {
        return splitWorker(str, separatorChar, false);
    }

    /**
     * 分隔字符串
     *
     * @param str
     * @param separator
     * @return java.lang.String[]
     * @author zhangxin
     * @date 2018/8/2 17:06
     */
    public static String[] split(final String str, final String separator) {
        if (isEmpty(str)) {
            return null;
        }
        if (isEmpty(separator)) {
            String[] result = {str};
            return result;
        }
        return str.split(separator);
    }

    public static String join(final Object[] array, final char separator) {
        if (array == null) {
            return null;
        }
        return join(array, separator, 0, array.length);
    }

    public static String join(final Object[] array, final char separator, final int startIndex, final int endIndex) {
        if (array == null) {
            return null;
        }
        final int noOfItems = endIndex - startIndex;
        if (noOfItems <= 0) {
            return "";
        }
        final StringBuilder buf = new StringBuilder(noOfItems * 16);
        for (int i = startIndex; i < endIndex; i++) {
            if (i > startIndex) {
                buf.append(separator);
            }
            if (array[i] != null) {
                buf.append(array[i]);
            }
        }
        return buf.toString();
    }

    private static String[] splitWorker(final String str, final char separatorChar, final boolean preserveAllTokens) {
        if (str == null) {
            return null;
        }
        final int len = str.length();
        if (len == 0) {
            return new String[0];
        }
        final List<String> list = new ArrayList();
        int i = 0, start = 0;
        boolean match = false;
        boolean lastMatch = false;
        while (i < len) {
            if (str.charAt(i) == separatorChar) {
                if (match || preserveAllTokens) {
                    list.add(str.substring(start, i));
                    match = false;
                    lastMatch = true;
                }
                start = ++i;
                continue;
            }
            lastMatch = false;
            match = true;
            i++;
        }
        boolean findLast = match || preserveAllTokens && lastMatch;
        if (findLast) {
            list.add(str.substring(start, i));
        }
        return list.toArray(new String[list.size()]);
    }

    public static void reverse(final Object[] array) {
        if (array == null) {
            return;
        }
        reverse(array, 0, array.length);
    }

    public static void reverse(final Object[] array, int startIndexInclusive, int endIndexExclusive) {
        if (array == null) {
            return;
        }
        int i = startIndexInclusive < 0 ? 0 : startIndexInclusive;
        int j = Math.min(array.length, endIndexExclusive) - 1;
        Object tmp;
        while (j > i) {
            tmp = array[j];
            array[j] = array[i];
            array[i] = tmp;
            j--;
            i++;
        }
    }

    /**
     * 查找字符在字符串中的位置
     *
     * @param str
     * @param searchStr
     * @return int
     * @author zhangxin
     * @date 2018/8/2 17:06
     */
    public static int indexOf(String str, String searchStr) {
        return org.apache.commons.lang.StringUtils.indexOf(str, searchStr);
    }

    /**
     * 截取字符串
     *
     * @param str
     * @param start
     * @param end
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:07
     */
    public static String substring(String str, int start, int end) {
        return org.apache.commons.lang.StringUtils.substring(str, start, end);
    }

    /**
     * 截取字符串
     *
     * @param str
     * @param start
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:07
     */
    public static String substring(String str, int start) {
        return org.apache.commons.lang.StringUtils.substring(str, start);
    }

    /**
     * 字符替换
     *
     * @param text
     * @param searchString
     * @param replacement
     * @return java.lang.String
     * @author zhangxin
     * @date 2018/8/2 17:07
     */
    public static String replace(String text, String searchString, String replacement) {
        return org.apache.commons.lang.StringUtils.replace(text, searchString, replacement);
    }

    /**
     * 忽略大小写判断是否相等
     *
     * @param str1
     * @param str2
     * @return boolean
     * @author zhangxin
     * @date 2018/8/2 17:08
     */
    public static boolean equalsIgnoreCase(String str1, String str2) {
        return org.apache.commons.lang.StringUtils.equalsIgnoreCase(str1, str2);
    }

    /**
     * 获取字符串的字节长度
     *
     * @param str
     * @return int
     * @author zhangxin
     * @date 2018/9/10 14:27
     */
    public static int getByteLength(String str) {
        if (isEmpty(str)) {
            return 0;
        }
        // 该正则表达式表示双字节字符，用来匹配汉字
        String regex = "[^\\x00-\\xff]";
        // 遇到汉字替换为
        String replaceTo = "**";
        return str.replaceAll(regex, replaceTo).length();
    }

    /**
     * 获取字符串的字节长度
     *
     * @param str
     * @return int
     * @author zhangxin
     * @date 2018/9/10 14:27
     */
    public static int getByteLength(String str, int length) {
        if (isEmpty(str)) {
            return 0;
        }
        // 该正则表达式表示双字节字符，用来匹配汉字
        String regex = "[^\\x00-\\xff]";
        // 遇到汉字替换为
        String replaceTo = "**";
        return str.replaceAll(regex, replaceTo).length();
    }

    public static String getCardSeqId(String num) {
        int i = 1;
        if (num == null || num == "") {
            num = String.format("%06d", i);
        } else {
            int b = Integer.valueOf(num);
            if (b < 100000) {
                b++;
                num = String.format("%06d", b);
            }
        }
        return num;
    }

    public static String getOperSeqId(String num) {
        int i = 1;
        if (num == null || num == "") {
            num = String.format("%04d", i);
        } else {
            int b = Integer.valueOf(num);
            if (b < 100000) {
                b++;
                num = String.format("%06d", b);
            }
        }
        return num;
    }

    /**
     * 判断字符串中是否包含中文
     *
     * @param str 待校验字符串
     * @return 是否为中文
     * @warn 不能校验是否为中文标点符号
     */
    public static boolean isContainChinese(String str) {
        Pattern p = Pattern.compile("[\u4e00-\u9fa5]");
        Matcher m = p.matcher(str);
        return m.find();
    }

    /**
     * 判断是否包含特殊字符
     *
     * @param str
     * @return
     */
    public static boolean isContainSpecialChar(String str) {
        String regEx = "[ __`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]|\n|\r|\t";
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(str);
        return m.find();
    }

    /**
     * 判断是否包含特殊字符
     *
     * @param str
     * @return
     */
    public static boolean isContainSpecialCharCpcn(String str) {
        String regEx = "[~@#$%^&*+';'<>/~！”\"‘]|\n|\r|\t";
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(str);
        return m.find();
    }

    public static void main(String[] args) {
        String str = "开课";
        boolean result = isContainSpecialCharCpcn(str);
        System.out.println(result);
    }

    /**
     * 判断是否符合正则要求
     *
     * @param str
     * @return
     */
    public static boolean isMeetReg(String str, String regEx) {
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(str);
        return m.find();
    }

    /**
     * 判断字符串是否在长度范围内
     *
     * @param param
     * @param minLength
     * @param maxLength
     * @return
     */
    public static boolean inLengthRange(String param, int minLength, int maxLength) {
        return !outLengthRange(param, minLength, maxLength);
    }

    /**
     * 判断字符串是否不在长度范围内
     *
     * @param param
     * @param minLength
     * @param maxLength
     * @return
     */
    public static boolean outLengthRange(String param, int minLength, int maxLength) {
        return isEmpty(param) || param.length() < minLength || param.length() > maxLength;
    }


    /**
     * 根据map替换处理模板中的字段
     *
     * @param content
     * @param contentParamMap
     * @return
     */
    public static String dealTemplate(String content, Map contentParamMap) {
    	if(StringUtils.isEmpty(content) || StringUtils.getStrCount(content,"[$]")<2){
    		return content;
		}
        Scanner sc = new Scanner(content);
        StringBuffer buf = new StringBuffer();
        try {
            Pattern p = Pattern.compile("[$]([^$]*?)[$]");
            while (sc.hasNext()) {
//                System.out.println(sc.toString());
                Matcher m = p.matcher(sc.nextLine());
                while (m.find()) {
                    //查找并替换参数
//                    System.out.println(m.group(1));
                    //从map中根据key获取值
                    m.appendReplacement(buf, contentParamMap.get(m.group(1)) != null ? contentParamMap.get(m.group(1)).toString() : "");
                }
                m.appendTail(buf);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sc.close();
        }
        return buf.toString();
    }

	/**
	 * 查询字符串中出现指定字符的次数
	 * @param str1 原字符串
	 * @param str2 要检索的字符串或字符 $
	 * @return cnt 返回的所检索的字符串或字符在原字符串str1中出现的次数
	 */
    public static int getStrCount(String str1,String str2){
    	int cnt = 0;
		if(str1.contains("$")){
			cnt = str1.length() - str1.replaceAll(str2,"").length();
		}
		return cnt;
	}

	/**
	 * 过滤掉指定的特殊字符：
	 * @param str
	 * @return
	 */
	public static Matcher filterSpecialCharCpcn(String str) {
		if (StringUtils.isNotEmpty(str)) {
			String regEx = "[~@#$%^&*+';'<>/~！“”\"'’]";
			return Pattern.compile(regEx).matcher(str);
		}
		return null;
	}

	/**
	 * 去除特殊字符
	 *
	 * @param str
	 * @return
	 */
	public static String splitSpecialChar(String str) {
		if (StringUtils.isNotEmpty(str)) {
			Matcher matcher = StringUtils.filterSpecialCharCpcn(str);
			if (matcher != null && matcher.find()) {
				str = matcher.replaceAll("").trim();
			}
			int subjectByteLength = StringUtils.getByteLength(str);
			if (subjectByteLength > 64) {
				return str.substring(0, 32);
			} else {
				return str;
			}
		}
		return str;
	}
}
