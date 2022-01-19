package com.sunyard.woopay.service.message.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/4 10:50
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignKeys {

	/**
	 * 加密密钥
	 */
    private String key;

	/**
	 * 加密排序规则
	 */
	private String orderRule;

	/**
	 * 签名字段
	 */
	private String signColumn;

	/**
	 * 对手私钥
	 */
	private String organPrivateKey;

	/**
	 * 对手公钥
	 */
    private String organPublicKey;

	/**
	 * 我方私钥
	 */
	private String sysPrivateKey;

	/**
	 * 我方公钥
	 */
    private String sysPublicKey;
}
