package com.sunyard.woopay.common.core.util;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * @Description Json处理相关工具类
 * @Author wd
 * @Date 2021/5/01 16:41
 * @Version 1.0
 */
public class JsonUtil {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	/**
	 * @return java.lang.String
	 * @author wd
	 * @description 对象转JSONString
	 * @date 2021/5/21 13:29
	 * @params [bean]
	 **/
	public static final String beanToJsonAsStr(Object bean) {
		try {
			return MAPPER.writeValueAsString(bean);
		} catch (JsonProcessingException e) {
			throw new RuntimeException("bean to jsonStr error:", e);
		}
	}


	/**
	 * @return T
	 * @author wd
	 * @description JSONString转换为对象
	 * @date 2018/6/27 9:09
	 * @params [jsonStr, clazz]
	 **/
	public static final <T> T jsonStrToBean(String jsonStr, Class<T> clazz) {
		try {
			return MAPPER.readValue(jsonStr, clazz);
		} catch (Exception e) {
			throw new RuntimeException("jsonStr to bean error:", e);
		}
	}
}
