package com.sunyard.woopay.common.core.util;

import cn.hutool.json.JSONUtil;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.*;

/**
 * @Description map相关工具类
 * @Author zhangxin
 * @Date 2018/6/26 14:22
 * @Version 1.0
 */
public class MapUtils {

    /**
     * @return T
     * @author zhangxin
     * @description map转bean
     * @date 2018/6/26 14:17
     * @params [map, beanClass]
     **/
    public static <T> T toBean(Map<String, Object> map, Class<T> beanClass)
            throws Exception {
        if (map == null) {
            return null;
        }
        T t = beanClass.newInstance();

        Field[] fields = t.getClass().getDeclaredFields();
        for (Field field : fields) {
            int mod = field.getModifiers();
            if (Modifier.isStatic(mod) || Modifier.isFinal(mod)) {
                continue;
            }
            field.setAccessible(true);
            field.set(t, map.get(field.getName()));
        }

        return t;
    }

    /**
     * @return T
     * @author zhangxin
     * @description map转bean
     * @date 2018/6/26 14:17
     * @params [map, beanClass]
     **/
    public static <T> T toBeanString(Map<String, String> map, Class<T> beanClass)
            throws Exception {
        if (map == null) {
            return null;
        }
        T t = beanClass.newInstance();

        Field[] fields = t.getClass().getDeclaredFields();
        for (Field field : fields) {
            int mod = field.getModifiers();
            if (Modifier.isStatic(mod) || Modifier.isFinal(mod)) {
                continue;
            }
            field.setAccessible(true);
            field.set(t, map.get(field.getName()));
        }

        return t;
    }

    /**
     * @return boolean
     * @author zhangxin
     * @description 判定map为空
     * @date 2018/6/27 16:54
     * @params [map]
     **/
    @SuppressWarnings("rawtypes")
    public static boolean isEmpty(Map map) {
        if (map == null || map.size() == 0) {
            return true;
        }
        return false;
    }

    /**
     * @return boolean
     * @author zhangxin
     * @description 判定map非空
     * @date 2018/6/27 16:54
     * @params [map]
     **/
    @SuppressWarnings("rawtypes")
    public static boolean isNotEmpty(Map map) {
        return !isEmpty(map);
    }

    /**
     * 实体类转map
     *
     * @param obj
     * @return
     * @throws Exception
     */
    public static Map<String, Object> toMap(Object obj) throws Exception {
        if (obj == null) {
            return null;
        }
        Map<String, Object> map = new HashMap<String, Object>(16);
        Field[] declaredFields = obj.getClass().getDeclaredFields();
        for (Field field : declaredFields) {
            field.setAccessible(true);
            map.put(field.getName(), field.get(obj));
        }
        return map;
    }

    /**
     * 转换map，value值为string类型
     *
     * @param obj
     * @return
     * @throws Exception
     */
    public static Map<String, String> toMapString(Object obj) throws Exception {
        if (obj == null) {
            return null;
        }
        Map<String, String> map = new HashMap<String, String>(16);
        Field[] declaredFields = obj.getClass().getDeclaredFields();
        for (Field field : declaredFields) {
            field.setAccessible(true);
            Object value = field.get(obj);
            String val = null;
            if (value == null) {
                val = null;
            } else if (value instanceof Integer) {
                val = value.toString();
            } else if (value instanceof Date) {
                val = DateUtils.toDateStr((Date) value);
            } else if (value instanceof BigDecimal) {
                val = value.toString();
            } else {
                val = (String) value;
            }
            map.put(field.getName(), val);
        }
        return map;
    }

    /**
     * 获取map所有的key
     *
     * @param map
     * @return
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static List<Object> getKeys(Map map) {
        Set<Object> keys = map.keySet();
        return new ArrayList<Object>(keys);
    }

    /**
     * 清理map中value值为空的键值对
     * @param parameters
     */
    public static void trim(Map<String, String> parameters) {
        Set<Map.Entry<String, String>> set = parameters.entrySet();
        for (Iterator iterator = set.iterator(); iterator.hasNext(); ) {
            Map.Entry<String, String> entry = (Map.Entry<String, String>) iterator.next();
            if (StringUtils.isEmpty(JSONUtil.toJsonStr(entry.getValue()))) {
				iterator.remove();
            }
        }
    }
}
