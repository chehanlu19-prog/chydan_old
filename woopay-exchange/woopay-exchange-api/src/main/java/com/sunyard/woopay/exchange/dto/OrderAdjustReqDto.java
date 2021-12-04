package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import com.sunyard.woopay.service.order.dto.req.AdjustDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 订单调整
 * @Author : zyf
 * @Date : 2021/11/26 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单调整请求业务参数")
public class OrderAdjustReqDto implements ApiReqContentDto {

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="订单编号")
	private String orderId;

	/**
	 * 调整列表
	 */
	@ApiModelProperty(value="调整列表")
	private List<AdjustDto> adjustList;

	@Override
	public void validateParam() {
		//必输性校验
		//订单编号
		if( StringUtils.isEmpty(orderId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_NO_ERROR);
		}
	}

}
