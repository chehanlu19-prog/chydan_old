package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:风控（准入）
 * @Auther: li.xiang
 * @create: 2021/11/24
 */
@Data
@ApiModel
public class AccessReqDto{

	@ApiModelProperty("渠道编号")
	private String channelNo;

	@ApiModelProperty(value = "产品编号", required = true)
	private String prodCode;

	@ApiModelProperty(value = "交易类型", required = true)
	private String scene;

	@ApiModelProperty(value = "业务流水号", required = true)
	private String requestNo;

	@ApiModelProperty(value = "通用数据", required = true)
	private Object commonData;

	@ApiModelProperty(value = "反欺诈数据")
	private Object antifraudData;

}
