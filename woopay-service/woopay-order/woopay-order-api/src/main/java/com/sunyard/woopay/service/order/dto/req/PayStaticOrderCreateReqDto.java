package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @Description:静态码支付订单创建DTO
 * @Auther: hwx
 * @create: 2022/01/10
 */
@Slf4j
@Data
@ApiModel(value = "静态码支付订单创建")
public class PayStaticOrderCreateReqDto implements BaseReqContentDto {

	@ApiModelProperty("发起方源类型")
	private String sourceType;

	@ApiModelProperty("发起方源编号")
	private String sourceId;

	@ApiModelProperty("店员编号")
	private String staffId;

	@ApiModelProperty("外部订单号")
	private String outOrderId;

	@ApiModelProperty("业务渠道")
	private String bizChannel;

	@ApiModelProperty("支付场景")
	private String bizScenes;

	@ApiModelProperty("返回地址")
	private String returnUrl;

	@ApiModelProperty("中断地址")
	private String quitUrl;

	@ApiModelProperty("通知地址")
	private String notifyUrl;

	@ApiModelProperty("支付超时时间")
	private String overTime;

	@ApiModelProperty("客户编号")
	private String customerId;

	@ApiModelProperty("客户名称")
	private String customerName;

	@ApiModelProperty("ip及其他设备信息")
	private String devcInfo;

	@ApiModelProperty("订单信息")
	private StaticOrderInfoDto orderInfo;

	@ApiModelProperty("商品信息")
	private List goodInfoList;

	@ApiModelProperty("商户备用字段")
	private String merchantRemark;

	@ApiModelProperty("场景信息")
	private ScenesInfoDto scenesInfo;

	@ApiModelProperty("支付类型")
	private String bizType;

	@ApiModelProperty("分期描述")
	private String stageResult;

	@Override
	public void validateParam() {
		OrderException.isEmpty("外部订单号",outOrderId);
		OrderException.isEmpty("业务渠道",bizChannel);
		OrderException.isEmpty("发起方源编号",sourceId);
		OrderException.isEmpty("支付场景",bizScenes);
		if (this.orderInfo == null) {
			throw OrderException.ORDER_INFO_NO_DATA;
		}
	}
}
