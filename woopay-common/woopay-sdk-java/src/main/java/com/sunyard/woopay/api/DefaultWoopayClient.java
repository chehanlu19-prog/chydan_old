package com.sunyard.woopay.api;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONNull;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.config.WoopayConfig;
import com.sunyard.woopay.api.enums.PaymentError;
import com.sunyard.woopay.api.exception.ApiException;
import com.sunyard.woopay.api.tool.SignTool;
import com.sunyard.woopay.api.util.DateUtil;
import com.sunyard.woopay.api.util.JsonNewUtils;
import com.sunyard.woopay.api.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/3/29 15:09
 */
@Slf4j
@Service
@AllArgsConstructor
public class DefaultWoopayClient implements WoopayClient {

    private final WoopayConfig woopayConfig;

    @Override
    public <T extends WoopayResponseContent> WoopayResponse<T> execute(WoopayRequestContent<T> content) {
        // 组装请求
        WoopayRequest request = pkRequest(content);
        // 执行签名
        String sign = SignTool.signRequest(JSONUtil.parseObj(request), "sign", woopayConfig.getMyPrivateKey());
        request.setSign(sign);
        log.info("请求参数:{}", JsonNewUtils.beanToJsonAsStr(request));
        // 执行请求
        String respStr = HttpUtil.post(woopayConfig.getServiceAddress() + content.getUrl(), JsonNewUtils.beanToJsonAsStr(request));
        log.info("接收到的响应结果：{}",respStr);
        // 验证签名
        JSONObject response = JSONUtil.parseObj(respStr);
        if (!StringUtil.equals(response.get("code").toString(), "10000")) {
			return JsonNewUtils.jsonStrToBean(respStr,WoopayResponse.class);
        }
        if (JSONNull.NULL.equals(response.get("sign")) || StringUtil.isEmpty((String) response.get("sign"))) {
			return JsonNewUtils.jsonStrToBean(respStr,WoopayResponse.class);
        }
        boolean validateResult = SignTool.validateSign(response, "sign", woopayConfig.getServicePublicKey());
        if (!validateResult) {
            throw new ApiException(PaymentError.AUTH_SIGN);
        }
        WoopayResponse woopayResponse = JSONUtil.toBean(response, WoopayResponse.class);
        if(!JSONNull.NULL.equals(woopayResponse.getData())){
			woopayResponse.setData(JSONUtil.toBean((JSONObject) woopayResponse.getData(), content.getResponseClass()));
		}
        return woopayResponse;
    }


    private WoopayRequest pkRequest(WoopayRequestContent content) {
        WoopayRequest request = new WoopayRequest();
        request.setVersion(woopayConfig.getApiVersion());
        request.setTransCode(content.getTxnCode());
        request.setBizSysId(woopayConfig.getBizSysId());
        request.setSignType(woopayConfig.getSignType());
        request.setReqDate(DateUtil.getDate());
        request.setReqTime(DateUtil.getTime());
        request.setBizContent(content);
        return request;
    }
}
