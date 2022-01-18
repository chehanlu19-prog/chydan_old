package com.sunyard.woopay.service.message.service;


import com.sunyard.woopay.common.core.util.MapUtils;
import com.sunyard.woopay.service.message.constant.enums.OrderRuleTypeEnum;
import com.sunyard.woopay.service.message.dto.SignKeys;

import java.util.Map;
import java.util.TreeMap;

/**
 * @Description 签名服务
 * @Author zhangxin
 * @Date 2020/3/31 16:44
 * @Version 1.0
 */
public interface SignService {

    /**
     * 验证签名
     *
     * @param parameters
     * @param keys
     * @return
     */
    boolean validateSign(Map<String, String> parameters, String sign, SignKeys keys);

    /**
     * 签名
     *
     * @param parameters
     * @param keys
     * @return
     */
    String sign(Map<String, String> parameters, SignKeys keys);

    default String packSignData(Map<String, String> parameters,SignKeys keys) {
        // 去空值
        MapUtils.trim(parameters);
        // 利用treeMap做ASCII正序排列
        TreeMap<String, String> treeMap = new TreeMap(parameters);
        // 拼接参数
        StringBuilder s1 = new StringBuilder();
        for (Map.Entry entry : treeMap.entrySet()) {
            if(OrderRuleTypeEnum.KEY_VALUE.getCode().equals(keys.getOrderRule())){
				s1.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
			}else if(OrderRuleTypeEnum.VALUE_VALUE.getCode().equals(keys.getOrderRule())){
				s1.append(entry.getKey()).append(entry.getValue());
			}
        }
        if (s1.length() == 0) {
            return null;
        }
        if(OrderRuleTypeEnum.KEY_VALUE.getCode().equals(keys.getOrderRule())){
			s1.deleteCharAt(s1.length()-1);
		}
        return s1.toString();
    }
}
