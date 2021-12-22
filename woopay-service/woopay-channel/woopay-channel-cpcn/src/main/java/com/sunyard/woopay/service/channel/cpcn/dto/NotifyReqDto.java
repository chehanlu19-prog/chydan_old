package com.sunyard.woopay.service.channel.cpcn.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @ClassName: NotifyReqDto
 * @Deescription: TODO
 * @Author: guangw.dang
 * @Date: 2021/12/22 14:38
 * @Version: V1.0
 **/
@Data
@AllArgsConstructor
public class NotifyReqDto {

	/**
	 * 报文
	 */
	private String message;

	/**
	 * 签名
	 */
	private String signature;

	private String encryptSN;

	private String digitalEnvelope;

	private String isDgEnv;

	private String signAlgorithm;

	private String signSN;
}
