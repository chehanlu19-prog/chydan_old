package com.sunyard.woopay.service.order.sendMerchant;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.csp.sentinel.util.StringUtil;
import com.sunyard.woopay.common.core.annotation.SignField;
import com.sunyard.woopay.common.core.util.AnnotationUtils;
import com.sunyard.woopay.common.sign.dto.SignKeys;
import com.sunyard.woopay.common.sign.service.SignService;
import com.sunyard.woopay.common.sign.service.impl.SignServiceMD5Impl;
import com.sunyard.woopay.service.order.sendMerchant.config.FunderConfig;
import com.sunyard.woopay.service.order.sendMerchant.enums.PaymentError;
import com.sunyard.woopay.service.order.sendMerchant.exception.ApiException;
import com.sunyard.woopay.service.order.sendMerchant.util.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.util.Base64;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/3/29 15:09
 */
@Slf4j
@Service
@AllArgsConstructor
public class DefaultFunderClient implements FunderClient {

	private final FunderConfig funderConfig;

	@Override
	public <T extends FunderResponseContent> FunderResponse<T> funderExecute(FunderRequestContent<T> content) throws Exception {

		funderConfig.validateParam();
		// 校验参数
		content.validateParam();
		// 组装请求
		FunderRequest request = pkRequest(content);

		// 获取签名处理服务
		SignKeys signKeys = new SignKeys();
		signKeys.setKey(funderConfig.getMd5Key());
		SignService signService = new SignServiceMD5Impl();
		// 生成签名

		log.info("data:{}",AnnotationUtils.read(request, SignField.class));
		String sign = signService.sign(AnnotationUtils.read(request, SignField.class),signKeys);
		log.info("sign:{}",sign);
		// 签名
		request.setSign(sign);
		log.info("MD5签名:{}", sign);
		log.info("请求参数:{}", JSONUtil.toJsonStr(request));
		log.info("请求地址：{}", funderConfig.getServiceAddress() + content.getUrl());
		// 执行请求
		String respStr = HttpUtil.post(funderConfig.getServiceAddress() + content.getUrl(), JSONUtil.toJsonStr(request));
		log.info("接收到的响应结果：{}", respStr);
		if (StringUtil.isEmpty(respStr)) {
			throw new ApiException(PaymentError.ABNORMAL_TRADING);
		}
		FunderResponse response = JSONUtil.toBean(respStr, FunderResponse.class);
		// 交易失败直接返回
		if (!response.isSuccess()) {
			// 转换类型
			return response;
		}
		// 交易成功验证签名
		boolean validateResult = signService.validateSign(AnnotationUtils.read(response, SignField.class),response.getSign(), signKeys);
		if (!validateResult) {
			throw new ApiException(PaymentError.AUTH_SIGN);
		}
		// 签名验证通过解密
		String ciphertext = response.getBizContent();
		String plaintext = null;
		if (StringUtil.isEmpty(funderConfig.getEncryptType())) {
			plaintext = ciphertext;
		} else if (StringUtil.equalsIgnoreCase("base64", funderConfig.getEncryptType())) {
			plaintext = new String(Base64.getDecoder().decode(ciphertext.getBytes("UTF-8")));
		}
		log.info("解密后的应答数据:{}", plaintext);
		// 转换类型
		response.setData(JSONUtil.toBean(plaintext, content.getResponseClass()));
		return response;
	}

	private FunderRequest pkRequest(FunderRequestContent content) throws UnsupportedEncodingException {
		FunderRequest request = new FunderRequest();
		request.setVersion(funderConfig.getApiVersion());
		request.setSignType(funderConfig.getSignType());
		request.setReqDate(DateUtil.getDate());
		request.setReqTime(DateUtil.getTime());
		request.setSourceType(funderConfig.getSourceType());
		request.setSourceId(funderConfig.getSourceId());
		request.setTransCode(content.getTxnCode());
		String plaintext = JSONUtil.toJsonStr(content);
		if (StringUtil.isEmpty(funderConfig.getEncryptType())) {
			request.setBizContent(plaintext);
		}else if (StringUtil.equalsIgnoreCase("base64", funderConfig.getEncryptType())) {
			request.setBizContent(Base64.getEncoder().encodeToString(plaintext.getBytes("UTF-8")));
		}
		return request;
	}


}
