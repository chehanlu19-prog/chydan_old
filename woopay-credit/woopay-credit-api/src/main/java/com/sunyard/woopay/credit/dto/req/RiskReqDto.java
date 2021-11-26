package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description:风控报文头
 * @Auther: li.xiang
 * @create: 2021/11/25
 */
@Data
@ApiModel
public class RiskReqDto<T> implements Serializable {

	/**
	 * 全局流水号
	 */
	@ApiModelProperty(value = "全局流水号", required = true)
	private String globalSerialNo;

	/**
	 * 交易时间
	 */
	@ApiModelProperty(value = "交易时间", example = "yyyy-MM-dd HH:ss:mm" ,required = true)
	private String transTradetime;

	/**
	 * 报文体
	 */
	@ApiModelProperty(value = "业务数据", required = true)
	private T data;


}
