package com.sunyard.woopay.service.order.dto.order;

import com.sunyard.woopay.data.entity.OrderLogSplit;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Description:退款分账dto
 * User: li.xiang
 * Date:2022/6/22 15:06
 */
@Data
@ApiModel
public class RefundSplitDto {

	@ApiModelProperty("冻结账簿分账列表")
	List<OrderLogSplit> freeBookSplitList;

	@ApiModelProperty("通道分账列表")
	List<OrderLogSplit> gallerySplitList;

	@ApiModelProperty("账户记账列表")
	List<OrderLogSplit> bookSplitList;

	@ApiModelProperty("退资方放款列表")
	OrderLogSplit funderRefundSplit;

}
