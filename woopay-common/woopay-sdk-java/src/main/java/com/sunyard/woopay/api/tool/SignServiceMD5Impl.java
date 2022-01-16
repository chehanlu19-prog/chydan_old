package com.sunyard.woopay.api.tool;

import com.sunyard.woopay.api.config.WoopayConfig;
import com.sunyard.woopay.api.util.MD5Utils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Description 签名服务实现
 * @Author zhangxin
 * @Date 2020/3/31 16:47
 * @Version 1.0
 */
@Slf4j
@Service("signServiceMD5")
public class SignServiceMD5Impl implements SignService {

    @Override
    public boolean validateSign(Map<String, String> parameters, String sign, WoopayConfig config) {
		// 根据上送参数+md5密钥值计算签名
		String ourSign = this.sign(parameters, config);
		// 比较签名
		return StringUtils.equals(ourSign, sign);
    }

    @Override
    public String sign(Map<String, String> parameters, WoopayConfig config) {
		// 加入机构md5密钥
		parameters.put("key", config.getMd5Key());
		// 获取加密字符串
		String signData = packSignData(parameters);
		log.info("签名数据:{}", signData);
		// 生成签名
		return MD5Utils.MD5(signData);
    }
}
