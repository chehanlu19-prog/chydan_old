package com.sunyard.woopay.service.order.dto.resp;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @ClassName: RepayOrderCreateRespDto
 * @Deescription: 还款订单预创建响应参数
 * @Author: guangw.dang
 * @Date: 2022/1/10 14:56
 * @Version: V1.0
 **/
@Data
@ApiModel(value = "还款订单预创建响应参数")
public class RepayOrderCreateRespDto extends ApiRespContentDto {

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="订单编号")
	private String orderId;

	/**
	 * 外部订单编号
	 */
	@ApiModelProperty(value="外部订单编号")
	private String outOrderId;

	@ApiModelProperty(value = "支付方式列表")
	List<CorePayMethInfo> payMethList;
}
