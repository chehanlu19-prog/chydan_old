package com.sunyard.woopay.common.core.util;

import java.util.Collection;
import java.util.List;

/**
 * @Description 集合相关工具类
 * @Author zhangxin
 * @Date 2018/6/26 16:35
 * @Version 1.0
 */
public class CollectionUtils {

	/**
	 * @return boolean
	 * @author zhangxin
	 * @description 判断集合是否为空
	 * @date 2018/6/26 16:36
	 * @params [coll]
	 **/
	public static boolean isEmpty(final Collection<?> coll) {
		return coll == null || coll.isEmpty();
	}

	/**
	 * @return boolean
	 * @author zhangxin
	 * @description 判断集合是否不为空
	 * @date 2018/6/26 16:36
	 * @params [coll]
	 **/
	public static boolean isNotEmpty(final Collection<?> coll) {
		return !isEmpty(coll);
	}

	/**
	 * 将集合中数据以qqq;;;分隔拼接字符串
	 *
	 * @param stringList
	 * @return
	 */
	public static String splitJoint(List<String> stringList) {
		StringBuilder stringBuilder = null;
		for (String str : stringList) {
			if (stringBuilder == null) {
				stringBuilder = new StringBuilder();
				stringBuilder.append(str);
				continue;
			}
			stringBuilder.append(";;;qqq");
			stringBuilder.append(str);
		}
		return stringBuilder == null ? null : stringBuilder.toString();
	}
}
