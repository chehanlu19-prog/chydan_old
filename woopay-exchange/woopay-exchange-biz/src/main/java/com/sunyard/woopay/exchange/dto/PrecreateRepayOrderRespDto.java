package com.sunyard.woopay.exchange.dto;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 还款订单预创建
 * @Author : zyf
 * @Date : 2021/12/02 19:53
 * @Version : 1.0
 */
@Data
@ApiModel(value = "还款订单预创建响应业务参数")
public class PrecreateRepayOrderRespDto extends ApiRespContentDto {

	/**
	 * 处理结果
	 */
	@ApiModelProperty(value="处理结果")
	private String result;

	/**
	 * 结果描述
	 */
	@ApiModelProperty(value="结果描述")
	private String resultMsg;

	/**
	 * woopay的appId
	 */
	@ApiModelProperty(value="woopay的appId")
	private String appId;

	/**
	 * 收银台地址
	 */
	@ApiModelProperty(value="收银台地址")
	private String url;


}
