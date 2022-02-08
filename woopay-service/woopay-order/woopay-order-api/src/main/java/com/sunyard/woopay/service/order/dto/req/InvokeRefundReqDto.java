package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 订单退款
 * @author: ali.lv
 * @create: 2021/11/30 10:18 上午
 **/
@Slf4j
@Data
@ApiModel(value = "订单退款")
public class InvokeRefundReqDto implements BaseReqContentDto {

	@ApiModelProperty("原支付订单号")
	private String orderId;

	@ApiModelProperty("原外部支付订单号")
	private String outOrderId;

	@ApiModelProperty("外部退款订单号")
	private String outRefundId;

	@ApiModelProperty("退款来源 01 商户系统  02 商户管理控制台")
	private String source;

	@ApiModelProperty("操作者编号")
	private String operatorId;

	@ApiModelProperty("操作者名称")
	private String operatorName;

	@ApiModelProperty("退款原因")
	private String reason;

	@ApiModelProperty("通知地址")
	private String notifyUrl;

	@ApiModelProperty(value="门店编号")
	private String storeId;

	@ApiModelProperty(value="门店名称")
	private String storeName;

	@Override
	public void validateParam() {
		OrderException.isEmpty("退款来源",source);
		OrderException.isEmpty("操作者编号",operatorId);
		OrderException.isEmpty("退款原因",reason);
		if(StringUtils.equals("01", this.source) ){
			OrderException.isEmpty("外部退款订单号",outRefundId);
		}
		if(StringUtils.isEmpty(this.orderId) && StringUtils.isEmpty(this.outOrderId)){
			throw OrderException.ORDER_OR_OUT_ORDER_NO_DATA;
		}
	}
}
