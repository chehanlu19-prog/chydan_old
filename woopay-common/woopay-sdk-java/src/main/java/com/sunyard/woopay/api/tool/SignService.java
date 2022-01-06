package com.sunyard.woopay.api.tool;


import com.sunyard.woopay.api.config.WoopayConfig;
import com.sunyard.woopay.api.util.MapUtils;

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
     * @param config
     * @return
     */
    boolean validateSign(Map<String, String> parameters, String sign, WoopayConfig config);

    /**
     * 签名
     *
     * @param parameters
     * @param config
     * @return
     */
    String sign(Map<String, String> parameters, WoopayConfig config);

	default String packSignData(Map<String, String> parameters) {
		// 去空值
		MapUtils.trim(parameters);
		// 利用treeMap做ASCII正序排列
		TreeMap<String, String> treeMap = new TreeMap(parameters);
		// 拼接参数
		StringBuilder s1 = new StringBuilder();
		for (Map.Entry entry : treeMap.entrySet()) {
			s1.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
		}
		if (s1.length() == 0) {
			return null;
		}
		s1.deleteCharAt(s1.length() - 1);
		return s1.toString();
	}
}
