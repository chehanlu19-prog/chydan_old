package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @Description:额度变更
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel
public class QuotaChangeReqDto {

	@NotNull(message = "商户编号不能为空")
	@ApiModelProperty("商户编号")
	private String merchantId;

	@NotNull(message = "客户编号不能为空")
	@ApiModelProperty("客户编号")
	private String customerId;

	@NotNull(message = "变更类型不能为空")
	@ApiModelProperty("变更类型")
	private String changeType;

	@NotNull(message = "变更金额不能为空")
	@ApiModelProperty("变更金额")
	private BigDecimal changeAmout;

}
