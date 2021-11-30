package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description:创建订单调整表dto
 * @Auther: li.xiang
 * @create: 2021/11/29
 */
@Data
@ApiModel
public class AdjustCreateReqDto implements BaseReqContentDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("调整列表")
	private List<AdjustDto> adjustList;

	@Override
	public void validateParam() {
		OrderException.isEmpty("订单号",orderId);
		if(adjustList.size()<=0){
			throw OrderException.ADJUST_NO_DATA;
		}
	}
}
