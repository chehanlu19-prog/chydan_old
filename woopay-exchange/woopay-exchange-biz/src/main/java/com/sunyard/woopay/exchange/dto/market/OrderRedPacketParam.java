package com.sunyard.woopay.exchange.dto.market;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @version 1.0
 * @Description
 * @Author lvzhen
 * @Date 2023/02/22 11:21:32
 */
@Data
@ApiModel("查询用户")
public class OrderRedPacketParam implements ApiReqContentDto {
	@NotNull
	private String customerId;
	@NotNull
	@ApiModelProperty("订单ID")
	private String orderId;
	@NotNull
	@ApiModelProperty("订单金额")
	private String orderAmt;
	@NotNull
	@ApiModelProperty("商户ID")
	private String merchantId;
	private String storeId;
	private List<String> goodsIds;
	private String phoneNumber;

	@Override
	public void validateParam() {
		ParamValidateUtils.validate(this);
	}
}
