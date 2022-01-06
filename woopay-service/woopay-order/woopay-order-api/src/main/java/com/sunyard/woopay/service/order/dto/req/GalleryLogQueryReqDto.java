package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/12
 */
@Data
@ApiModel
public class GalleryLogQueryReqDto implements BaseReqContentDto {

	@ApiModelProperty("通道流水号")
	private String galleryOrderId;

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty(value="订单类别 00-支付、01-退款、02-充值、03-提现、04分账、05放款")
	private String orderType;

	@Override
	public void validateParam() {
	}
}
