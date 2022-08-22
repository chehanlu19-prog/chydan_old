package com.sunyard.woopay.exchange.dto;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 二维码信息查询
 * @Author : zyf
 * @Date : 2022/01/10
 * @Version : 1.0
 */
@Data
@ApiModel(value = "二维码信息查询响应业务参数")
public class QueryCodeStoreRespDto extends ApiRespContentDto {

	/**
	 * 机构编号
	 */
	@ApiModelProperty(value="机构编号")
	private String organId;

	/**
	 * 门店名称
	 */
	@ApiModelProperty(value="门店名称")
	private String storeName;

	/**
	 * 门店编号
	 */
	@ApiModelProperty(value="门店编号")
	private String storeId;


}
