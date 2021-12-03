package com.sunyard.woopay.common.core.util;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/3 18:29
 */
public class AnnotationUtils {

    /**
     * 根据指定注解读取对象中的属性并转化为map
     *
     * @param obj
     * @param annotation
     * @return
     */
    public static Map<String, String> read(Object obj, Class annotation) {
        Map<String, String> result = new HashMap<>();
        Field[] fields = obj.getClass().getDeclaredFields();
        for (Field field : fields) {
            // 判断属性上是否存在注解
            boolean is = field.isAnnotationPresent(annotation);
            if (!is) {
                continue;
            }
            // 读取value
            field.setAccessible(true);
            String value = null;
            try {
                value = (String) field.get(obj);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
            String name = field.getName();
            result.put(name, value);
        }
        return result;
    }
}
