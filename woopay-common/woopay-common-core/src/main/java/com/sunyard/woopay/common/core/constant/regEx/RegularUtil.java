package com.sunyard.woopay.common.core.constant.regEx;

import java.util.regex.Pattern;

/**
 * @author wd
 * @program: woopay
 * @description: 正则校验工具类
 * @date 2021-04-14 20:06:14
 * @Version 1.0
 */
public class RegularUtil {

	/**
	 * @param regular  规则
	 * @param verifieData  待校验数据
	 * @return
	 */
	public static boolean regularEx(String regular,String verifieData){
		return Pattern.compile(regular).matcher(verifieData).matches();
	}
}
