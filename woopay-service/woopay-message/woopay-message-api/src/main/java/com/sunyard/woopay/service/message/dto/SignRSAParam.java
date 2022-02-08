package com.sunyard.woopay.service.message.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wd
 * @program: woopay
 * @description: RSA签名参数
 * @date 2022-01-10 13:48:26
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "RSA签名参数")
public class SignRSAParam implements Serializable {

	@ApiModelProperty(value="我方私钥")
	private String ourPriKey;

	@ApiModelProperty(value="我方公钥")
	private String ourPubKey;

	@ApiModelProperty(value="接收方公钥")
	private String receiverPubKey;
}
