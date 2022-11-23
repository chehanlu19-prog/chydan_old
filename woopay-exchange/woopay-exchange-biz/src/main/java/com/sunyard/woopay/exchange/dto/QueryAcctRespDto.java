package com.sunyard.woopay.exchange.dto;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;


/**
 * @Description 电子账簿查询
 * @Author : zyf
 * @Date : 2021/11/25 14:18
 * @Version : 1.0
 */
@Data
@ApiModel(value = "电子账簿查询响应业务参数")
public class QueryAcctRespDto extends ApiRespContentDto {

	/**
	 * 所属源类型
	 */
	@ApiModelProperty(value="所属源类型")
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	@ApiModelProperty(value="所属源编号")
	private String blngSrcId;

	/**
	 * 账户信息
	 */
	@ApiModelProperty(value="账户信息")
	private List<Map<String,Object>> acctInfo;


}
