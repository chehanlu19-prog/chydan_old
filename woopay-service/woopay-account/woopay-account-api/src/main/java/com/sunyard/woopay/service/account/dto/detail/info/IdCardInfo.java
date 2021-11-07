package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 个人用户证件信息
 */
@Getter
@Setter
@ApiModel(value = "个人用户证件信息")
public class IdCardInfo {
	/**
	 *  姓名
	 */
	@ApiModelProperty(value = "姓名")
	private String name;

	/**
	 * 证件人像面照片
	 */
	@ApiModelProperty(value = "证件人像面照片")
	private String copy;

	/**
	 * 证件国徽面照片
	 */
	@ApiModelProperty(value = "证件国徽面照片")
	private String national;

	/**
	 * 证件号码
	 */
	@ApiModelProperty(value = "证件号码")
	private String number;

	/**
	 * 证件有效期
	 */
	@ApiModelProperty(value = "证件有效期")
	private String validTime;
}
