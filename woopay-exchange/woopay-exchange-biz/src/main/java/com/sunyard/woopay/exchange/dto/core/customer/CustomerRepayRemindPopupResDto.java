package com.sunyard.woopay.exchange.dto.core.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 还款提醒
 * @Author : ali.lv
 * @Date : 2022/01/10 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "还款提醒")
public class CustomerRepayRemindPopupResDto {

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


}
