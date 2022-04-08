package com.sunyard.woopay.service.order.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合同文件保存到oss上面，修改订单合同表文件下载状态等
 *
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/4/7 17:15
 */
@Data
@ApiModel
@NoArgsConstructor
public class OrderContractFileDto {

	//合同id
	@ApiModelProperty("contractId")
	private String contractId;

	//文件类型 TS AP
	@ApiModelProperty("contractType")
	private String contractType;

	//文件名
	@ApiModelProperty("contractFileName")
	private String contractFileName;

	//桶名
	@ApiModelProperty("BucketName")
	private String BucketName;

	//下载类型 01未下载,02已下载
	@ApiModelProperty("downloadType")
	private String downloadType;

	//下载错误描述
	@ApiModelProperty("downloadErrDesc")
	private String downloadErrDesc;
}
