package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:支付通道流水表dto
 * @Auther: li.xiang
 * @create: 2021/11/30
 */
@Data
@ApiModel
public class GalleryCreateReqDto implements BaseReqContentDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty(value="订单类别 00-支付、01-退款、02-充值、03-提现、04分账、05放款")
	private String orderType;

	@ApiModelProperty("付款方编号")
	private String  pyerNo;

	@ApiModelProperty("付款方账号")
	private String  pyerId;

	@ApiModelProperty("付款方名称")
	private String  pyerName;

	@ApiModelProperty("收款方编号")
	private String  pyeeNo;

	@ApiModelProperty("收款方账号")
	private String  pyeeId;

	@ApiModelProperty("收款方名称")
	private String  pyeeName;

	@ApiModelProperty("交易金额")
	private BigDecimal amt;

	@ApiModelProperty("渠道手续费")
	private BigDecimal galleryFeeAmt;

	@Override
	public void validateParam() {
		OrderException.isEmpty("订单号",orderId);
		OrderException.isEmpty("订单类别",orderType);
		OrderException.isEmpty("付款方编号",pyerNo);
		OrderException.isEmpty("付款方账号",pyerId);
		OrderException.isEmpty("付款方名称",pyerName);
		OrderException.isEmpty("收款方编号",pyeeNo);
		OrderException.isEmpty("收款方账号",pyeeId);
		OrderException.isEmpty("收款方名称",pyeeName);
		if(amt.compareTo(new BigDecimal(0))<=0){
			throw OrderException.AMT_ILLEGAL;
		}
	}
}
