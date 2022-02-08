package com.sunyard.woopay.exchange.dto.staticdto;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 静态码订单预创建
 * @Author : hwx
 * @Date : 2022/01/13
 * @Version : 1.0
 */
@Data
@ApiModel(value = "静态码订单预创建响应业务参数")
public class PrecreateStaticPayOrderRespDto extends ApiRespContentDto {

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


	@ApiModelProperty("base64后的数据")
	private String data;

}
