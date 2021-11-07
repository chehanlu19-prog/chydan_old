package com.sunyard.woopay.credit.dto.open.entity;

import lombok.Data;
/**
 *
 * @author hongfu
 * @date 2021-03-18 20:21:53
 */
@Data
public class ContactIdCard {

	/**
	 *  联系人姓名
	 */
	private String name;

	/**
     * 联系人证件类型
	 */
	private String type;

	/**
     * 联系人证件人像面照片
	 */
	private String copy;

    /**
     * 联系人证件国徽面照片
	 */
	private String national;

    /**
     * 联系人证件号码
	 */
	private String number;

	/**
     * 联系人证件有效期
	 */
	private String validTime;
}
