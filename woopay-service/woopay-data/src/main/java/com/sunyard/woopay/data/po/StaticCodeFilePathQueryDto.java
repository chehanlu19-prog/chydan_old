package com.sunyard.woopay.data.po;

import lombok.Data;

/**
 * @description: 查询系统文件路径返回
 * @author: Kevin
 * @create: 2022-01-15 17:02
 */
@Data
public class StaticCodeFilePathQueryDto {

	/**
	 * 文件名
	 */
	private String fileName;

	/**
	 * 桶名称
	 */
	private String bucketName;

	/**
     * 门店主键号
	 */
	private String storeId;

	/**
	 * 文件表主键
	 */
	private String id;

	/**
	 * 二维码表主键
	 */
	private String codeId;
}
