package com.sunyard.woopay.api;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.annotation.SignField;
import com.sunyard.woopay.api.config.WoopayConfig;
import com.sunyard.woopay.api.enums.PaymentError;
import com.sunyard.woopay.api.exception.ApiException;
import com.sunyard.woopay.api.tool.SignService;
import com.sunyard.woopay.api.tool.SignServiceFactory;
import com.sunyard.woopay.api.util.AnnotationUtils;
import com.sunyard.woopay.api.util.DateUtil;
import com.sunyard.woopay.api.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.UnsupportedEncodingException;
import java.util.Base64;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/3/29 15:09
 */
@Slf4j
@AllArgsConstructor
public class DefaultWoopayClient implements WoopayClient {

    private final WoopayConfig woopayConfig;

    @Override
    public <T extends WoopayResponseContent> WoopayResponse<T> execute(WoopayRequestContent<T> content) throws Exception {
        // 校验参数
        content.validateParam();
        // 组装请求
        WoopayRequest request = pkRequest(content);
        // 获取签名处理服务
        SignService signService = SignServiceFactory.getService(request.getSignType());
        // 签名
        String sign = signService.sign(AnnotationUtils.read(request, SignField.class), woopayConfig);
        request.setSign(sign);
		log.info("SDK签名:{}", sign);
        log.info("请求参数:{}", JSONUtil.toJsonStr(request));
        log.info("请求地址：{}", woopayConfig.getServiceAddress() + content.getUrl());
        // 执行请求
        String respStr = HttpUtil.post(woopayConfig.getServiceAddress() + content.getUrl(), JSONUtil.toJsonStr(request));
        log.info("接收到的响应结果：{}", respStr);
        if (StringUtil.isEmpty(respStr)) {
            throw new ApiException(PaymentError.ABNORMAL_TRADING);
        }
        WoopayResponse response = JSONUtil.toBean(respStr, WoopayResponse.class);
        // 交易失败直接返回
        if (!response.isSuccess()) {
            // 转换类型
            return response;
        }
        // 交易成功验证签名
        boolean validateResult = signService.validateSign(AnnotationUtils.read(response, SignField.class),response.getSign(), woopayConfig);
        if (!validateResult) {
            throw new ApiException(PaymentError.AUTH_SIGN);
        }
        // 签名验证通过解密
        String ciphertext = response.getBizContent();
        String plaintext = null;
        if (StringUtil.isEmpty(woopayConfig.getEncryptType())) {
            plaintext = ciphertext;
        } else if (StringUtil.equalsIgnoreCase("base64", woopayConfig.getEncryptType())) {
            plaintext = new String(Base64.getDecoder().decode(ciphertext.getBytes("UTF-8")));
        }
        // 转换类型
        //response.setData(JsonUtil.jsonStrToBean(plaintext, content.getResponseClass()));
        response.setData(JSONUtil.toBean(plaintext, content.getResponseClass()));
        return response;
    }


    private WoopayRequest pkRequest(WoopayRequestContent content) throws UnsupportedEncodingException {
        WoopayRequest request = new WoopayRequest();
        request.setVersion(woopayConfig.getApiVersion());
        request.setSignType(woopayConfig.getSignType());
        request.setReqDate(DateUtil.getDate());
        request.setReqTime(DateUtil.getTime());
        request.setSourceType(woopayConfig.getSourceType());
        request.setSourceId(woopayConfig.getSourceId());
        request.setTransCode(content.getTxnCode());
        String plaintext = JSONUtil.toJsonStr(content);
        if (StringUtil.isEmpty(woopayConfig.getEncryptType())) {
            request.setBizContent(plaintext);
        } else if (StringUtil.equalsIgnoreCase("base64", woopayConfig.getEncryptType())) {
            request.setBizContent(Base64.getEncoder().encodeToString(plaintext.getBytes("UTF-8")));
        }
        return request;
    }
}
