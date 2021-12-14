package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description: 借款申请
 * @author: ali.lv
 * @create: 2021/11/22 3:11 下午
 **/
@Data
public class CustBorrowApplyReqDto implements ApiReqContentDto {

	@ApiModelProperty(value="用户id")
	private String customerId;

	@ApiModelProperty(value="商户id")
	private String merchantId;

	@ApiModelProperty(value="订单号")
	private String orderId;

	@ApiModelProperty(value="业务渠道")
	private String bizChannel;

	@ApiModelProperty(value="业务场景")
	private String bizScenes;

	@ApiModelProperty(value="ip及其他设备信息")
	private AntifraudDataDto devcInfo;

	@ApiModelProperty(value="订单信息")
	private OrderInfoDto orderInfo;

	@ApiModelProperty(value="借款金额")
	private String borrowAmt;

	@ApiModelProperty(value="币种")
	private String currency;

	@ApiModelProperty(value="场景信息")
	private String scenesInfo;

	@Override
	public void validateParam() {
		IntoException.isEmpty("业务渠道",bizChannel);
		IntoException.isEmpty("业务场景",bizScenes);
		IntoException.isEmpty("订单标题",orderInfo.getSubject());
		IntoException.isEmpty("商户ID",orderInfo.getMerchantId());
		IntoException.isEmpty("订单总金额",orderInfo.getSumAmt());
		IntoException.isEmpty("订单创建时间",orderInfo.getCreatedTime());
		IntoException.isEmpty("借款金额", borrowAmt);
	}
}
