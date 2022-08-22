package com.sunyard.woopay.service.core.sendFunder.config;

import com.sunyard.woopay.service.core.sendFunder.enums.PaymentError;
import com.sunyard.woopay.service.core.sendFunder.exception.ApiException;
import com.sunyard.woopay.service.core.sendFunder.util.StringUtil;
import com.sunyard.woopay.service.core.sendFunder.util.Validate;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Service;

/**
 * @author zhangxin
 * @description
 * @createTime 2021/3/26 9:27
 */
@Data
@ConfigurationProperties(prefix = "funderhead")
@Service
public class FunderConfig implements Validate {

    /**
     * 接口版本
     */
    private String apiVersion;

    /**
     * 签名类型
     */
    private String signType;

    /**
     * 源类型
     */
    private String sourceType;

    /**
     * 源编号
     */
    private String sourceId;

    /**
     * 我方公钥
     */
    private String myPublicKey;

    /**
     * 我方私钥
     */
    private String myPrivateKey;

    /**
     * md5签名key值
     */
    private String md5Key;


    /**
     * 服务方公钥
     */
    private String servicePublicKey;

    /**
     * api地址
     */
    private String serviceAddress;

    /**
     * 加密方式
     */
    private String encryptType;


	@Override
	public void validateParam() throws ApiException {
		// 版本号不能为空
		if (StringUtil.isEmpty(this.apiVersion)) {
			throw new ApiException(PaymentError.LACK_VERSION);
		}
		// 签名类型不能为空
		if (StringUtil.isEmpty(this.signType)) {
			throw new ApiException(PaymentError.LACK_SIGN_TYPE);
		}
		// 签名类型是否非法
		if (!(StringUtil.equalsIgnoreCase(this.signType, "RSA") ||
				StringUtil.equalsIgnoreCase(this.signType, "MD5") ||
				StringUtil.equalsIgnoreCase(this.signType, "NA"))) {
			throw new ApiException(PaymentError.ILLEGAL_SIGN_TYPE);
		}
		// 请求源类型必输
		if (StringUtil.isEmpty(this.sourceType)) {
			throw new ApiException(PaymentError.LACK_SOURCE_TYPE);
		}
		// 请求源类型必须合法
		if (!(StringUtil.equalsIgnoreCase(this.sourceType, "M") ||
				StringUtil.equalsIgnoreCase(this.sourceType, "P") ||
				StringUtil.equalsIgnoreCase(this.sourceType, "F"))) {
			throw new ApiException(PaymentError.ILLEGAL_SOURCE_TYPE);
		}
		if (StringUtil.isEmpty(this.serviceAddress)) {
			throw new ApiException(PaymentError.LACK_SERVICE_ADDRESS);
		}
	}
}
