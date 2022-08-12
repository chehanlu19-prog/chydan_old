package com.sunyard.woopay.common.rpc.service;

import com.alibaba.fastjson.JSONObject;

/**
 * @Description 上上签
 * @Author ali.lv
 * @Date 2022/07/05 16:44
 * @Version 1.0
 */
public interface BestSignService {
	JSONObject bestSign(String requestUrl, JSONObject requestBody);

	boolean signatureImageDownload(String account);
}
