package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 资金方账户信息查询
 * @Author : zyf
 * @Date : 2021/11/26 16:59
 * @Version : 1.0
 */
@Data
@ApiModel(value = "资金方账户信息查询响应业务参数")
public class QueryFunderAccountRespDto {

	/**
	 * 余额
	 */
	@ApiModelProperty(value="余额")
	private String totalAmt;

	/**
	 * 可用余额
	 */
	@ApiModelProperty(value="可用余额")
	private String usableAmt;

	/**
	 * 在途余额
	 */
	@ApiModelProperty(value="在途余额")
	private String pendAmt;

	/**
	 * 账户状态
	 */
	@ApiModelProperty(value="账户状态")
	private String status;

	/**
	 * 账户创建时间
	 */
	@ApiModelProperty(value="账户创建时间")
	private String createdTime;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;

	/**
	 * 币种
	 */
	@ApiModelProperty(value="币种")
	private String currency;


}
