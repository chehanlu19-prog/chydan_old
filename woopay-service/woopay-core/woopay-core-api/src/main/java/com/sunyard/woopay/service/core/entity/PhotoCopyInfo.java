package com.sunyard.woopay.service.core.entity;

import lombok.Data;

@Data
public class PhotoCopyInfo {
	/**
	 * 图片类型
	 */
	private String imageType;

	/**
	 * 主要存放图片id
	 */
	private String imageContent;

	/**
	 * oss桶名
	 */
	private String bucketName;

	/**
	 * 文件名
	 */
	private String fileName;

	/**
	 * 图片在oss的地址
	 */
	private String url;
}
