package com.sunyard.woopay.service.core.entity;

import lombok.Data;

//影印件dto
@Data
public class PhotoCopyPo {

	/**
	 * 统一社会代码证
	 */
	private PhotoCopyInfo unifiedSocialCreditImage;

	/**
	 * 开户证明
	 */
	private PhotoCopyInfo approvalImage;

	/**
	 * 身份证人像面
	 */
	private PhotoCopyInfo idCardFace;

	/**
	 * 身份证国徽面
	 */
	private PhotoCopyInfo idCardTna;

	/**
	 * 个体工商营业执照
	 */
	private PhotoCopyInfo retailerLicenseImg;

	/**
	 * 身份证人像面
	 */
	private PhotoCopyInfo consigneeFace;

	/**
	 * 身份证国徽面
	 */
	private PhotoCopyInfo consigneeTna;
}
