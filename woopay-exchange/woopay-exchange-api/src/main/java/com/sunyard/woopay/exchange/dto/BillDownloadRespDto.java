package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单下载响应业务参数
 * @date 2021-06-01 10:36:38
 * @Version 1.0
 */
@Data
@ApiModel(value = "对账单下载响应业务参数")
public class BillDownloadRespDto {

	/**
	 * 对账单文件数据的字节数组通过BASE64转成加密字符串
	 */
	@ApiModelProperty(value="对账单文件数据")
	private String fileData;

	/**
	 * 文件名称
	 */
	@ApiModelProperty(value="文件名称")
	private String fileName;

	@ApiModelProperty(value="加解密工具包")
	private String enTool;

	@ApiModelProperty(value="解密方法")
	private String deMethod;



}