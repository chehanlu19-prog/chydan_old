package com.sunyard.woopay.exchange.dto;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 营销账簿信息查询
 * @Author : zyf
 * @Date : 2022/01/06 15:15
 * @Version : 1.0
 */
@Data
@ApiModel(value = "电子账簿查询响应业务参数")
public class QueryMktAcctRespDto extends ApiRespContentDto {

	/**
	 * 账户号
	 */
	@ApiModelProperty(value="账户号")
	private String acctNo;

	/**
	 * 账户名称
	 */
	@ApiModelProperty(value="账户名称")
	private String acctName;

	/**
	 * 账户营销余额
	 */
	@ApiModelProperty(value="账户营销余额")
	private String mktUsableAmt;

	/**
	 * 账户状态
	 */
	@ApiModelProperty(value="账户状态")
	private String acctStatus;



}
