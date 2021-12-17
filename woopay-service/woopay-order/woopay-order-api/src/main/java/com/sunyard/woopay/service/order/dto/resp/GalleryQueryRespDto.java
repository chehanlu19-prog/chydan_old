package com.sunyard.woopay.service.order.dto.resp;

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
public class GalleryQueryRespDto {

	@ApiModelProperty("通道流水号")
	private String galleryOrderId;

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

	@ApiModelProperty("交易状态")
	private String  trxStatus;

}
