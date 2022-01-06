package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description:额度变更通知资金方
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel
public class QuotaChangeNotifyFunderReqDto implements ApiReqContentDto {

	@ApiModelProperty("商户编号")
	private String merchantId;

	@ApiModelProperty("客户编号")
	private String customerId;

	@ApiModelProperty("资方编号")
	private String funder_id;

	@ApiModelProperty("资方名称")
	private String funder_name;

	@ApiModelProperty("支付订单编号")
	private String payOrderId;

	@ApiModelProperty("还款订单编号")
	private String repayOrderId;

	@ApiModelProperty("退款订单编号")
	private String refundOrderId;

	@ApiModelProperty("变动类型")
	private String changeType;

	@ApiModelProperty("变动金额")
	private String changeAmout;

	@Override
	public void validateParam() {

	}
}
