package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 *  法人证件信息
 */
@Getter
@Setter
@ApiModel(value = "法人证件信息")
public class LegalPersonIdCardInfo {

	/**
	 *  法人姓名
	 */
	@ApiModelProperty(value = "法人姓名")
	private String name;

	/**
	 * 法人证件类型
	 */
	@ApiModelProperty(value = "法人证件类型")
	private String type;

	/**
	 * 法人证件人像面照片
	 */
	@ApiModelProperty(value = "法人证件人像面照片")
	private String copy;

	/**
	 * 法人证件国徽面照片
	 */
	@ApiModelProperty(value = "法人证件国徽面照片")
	private String national;

	/**
	 * 法人证件号码
	 */
	@ApiModelProperty(value = "法人证件号码")
	private String number;

	/**
	 * 法人证件有效期
	 */
	@ApiModelProperty(value = "法人证件有效期")
	private String validTime;
}
