package com.sunyard.woopay.common.core.util;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * @ClassName ConvertUtils
 * @Description 用于解决Feign返回对象时候, 返回的是一个LinkedHashMap的问题
 * @Author zhans
 * @Date 2019/8/23 15:29
 */
public class ConvertUtils {

    public static <T>T convertData(Object bean, Class<T> clazz) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.convertValue(bean, clazz);
    }

//	public static <T> List<T> convertDataList(List<Object> list, Class<T> clazz) {
//		ObjectMapper mapper = new ObjectMapper();
//		List<T> objectList = null;
//		for(Object ob : list){
//			objectList.add(mapper.convertValue(ob, clazz));
//		}
//
//		return objectList;
//	}
}
