package com.sunyard.woopay.common.core.util;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description bean相关工具类封装
 * @Author zhangxin
 * @Date 2018/6/26 11:22
 * @Version 1.0
 */
public class BeanUtils {

    private static final String JAVA_CLASS_PROPERTY = "class";
    
    /**
     * @author zhangxin
     * @description 复制bean属性至目标类型
     * @date 2018/6/26 11:23
     * @params [source, clazz]
     * @return T
     **/
    public static final <T> T copyProperties(Object source, Class<T> clazz) {
        T target = null;
        try {
            target = clazz.newInstance();
            copyProperties(source, target);
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        return target;
    }

    /**
     * @author zhangxin
     * @description 复制bean属性至目标bean
     * @date 2018/6/26 11:31
     * @params [source, target]
     * @return void
     **/
    public static void copyProperties(Object source, Object target){
        org.springframework.beans.BeanUtils.copyProperties(source, target);
    }

    /**
     * @author zhangxin
     * @description 从指定的源bean copy property至目标bean,忽略掉指定的ignoreProperties
     * @date 2018/6/26 11:32
     * @params [source, target, ignoreProperties]
     * @return void
     **/
    public static void copyProperties(Object source, Object target, String[] ignoreProperties){
        org.springframework.beans.BeanUtils.copyProperties(source, target, ignoreProperties);
    }

    /**
     * @author zhangxin
     * @description JavaBean转Map
     * @date 2018/6/26 14:12
     * @params [javaBean]
     * @return java.util.Map<java.lang.String,java.lang.Object>
     **/
    public static Map<String, Object> toMap(Object bean) throws Exception {
        if(bean == null){
            return null;
        }
        Map<String, Object> map = new HashMap<String, Object>(16);
        Field[] declaredFields = bean.getClass().getDeclaredFields();
        for (Field field : declaredFields) {
            field.setAccessible(true);
            map.put(field.getName(), field.get(bean));
        }
        return map;
    }

}
