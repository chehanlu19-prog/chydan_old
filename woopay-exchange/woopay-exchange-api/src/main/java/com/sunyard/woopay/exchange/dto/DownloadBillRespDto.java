package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 对账单下载
 * @Author : zyf
 * @Date : 2021/11/28 10:04
 * @Version : 1.0
 */
@Data
@ApiModel(value = "对账单下载响应业务参数")
public class DownloadBillRespDto {

	/**
	 * 对账单文件名
	 */
	@ApiModelProperty(value="对账单文件名")
	private String fileName;
	/**
	 * 对账数据
	 */
	@ApiModelProperty(value="对账数据")
	private String fileData;

}
