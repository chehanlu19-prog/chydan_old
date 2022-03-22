package com.sunyard.woopay.service.recon.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description 对账单下载
 * @Author : diao.w
 * @Date : 2022/03/21 10:04
 * @Version : 1.0
 */
@Data
@ApiModel(value = "对账单下载响应业务参数")
public class DownloadBillRespDto {

	/**
	 * 对账单下载链接
	 */
	@ApiModelProperty(value="对账单下载链接")
	private String fileDownload;

	public DownloadBillRespDto(String fileDownload) {
		this.fileDownload = fileDownload;
	}
}
