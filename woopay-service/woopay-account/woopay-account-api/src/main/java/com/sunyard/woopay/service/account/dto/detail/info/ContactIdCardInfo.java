package com.sunyard.woopay.service.account.dto.detail.info;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 *  联系人证件信息
 */
@Getter
@Setter
@ApiModel(value = "联系人证件信息")
public class ContactIdCardInfo {

	/**
	 *  联系人姓名
	 */
	@ApiModelProperty(value = "联系人姓名")
	private String name;

	/**
     * 联系人证件类型
	 */
	@ApiModelProperty(value = "联系人证件类型")
	private String type;

	/**
     * 联系人证件人像面照片
	 */
	@ApiModelProperty(value = "联系人证件人像面照片")
	private String copy;

    /**
     * 联系人证件国徽面照片
	 */
	@ApiModelProperty(value = "联系人证件国徽面照片")
	private String national;

    /**
     * 联系人证件号码
	 */
	@ApiModelProperty(value = "联系人证件号码")
	private String number;

	/**
     * 联系人证件有效期
	 */
	@ApiModelProperty(value = "联系人证件有效期")
	private String validTime;
}
