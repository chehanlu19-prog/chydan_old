package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/28
 */
@Slf4j
@Data
@ApiModel(value = "支付订单创建")
public class PayOrderCreateReqDto implements BaseReqContentDto {

	@NotNull(message = "外部订单号不能为空")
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
	private Map devcInfo;

	@NotNull(message = "订单信息不能为空")
	@ApiModelProperty("订单信息")
	private OrderInfoDto orderInfo;

	@ApiModelProperty("商户备用字段")
	private Object merchantRemark;

	@NotNull(message = "场景信息不能为空")
	@ApiModelProperty("场景信息")
	private Map scenesInfo;

	@ApiModelProperty("支付类型")
	private String bizType;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(outOrderId)){
			throw OrderException.OUT_ORDER_ID_NO_DATA;
		}
		if(StringUtils.isEmpty(bizChannel)){
			throw OrderException.BIZ_CHANNEL_NO_DATA;
		}
		if(StringUtils.isEmpty(bizScenes)){
			throw OrderException.BIZ_SCENES_NO_DATA;
		}

	}
}
