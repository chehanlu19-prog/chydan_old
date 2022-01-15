package com.sunyard.woopay.data.po;

import lombok.Data;

@Data
public class StoreStaticCodeDto {
	/**
	 * 门店号
	 */
	private String storeId;

	/**
	 * 商户号
	 */
	private String organId;


	/**
	 * 文件名
	 */
	private String fileName;

	/**
	 * 桶名
	 */
	private String bucketName;
}
