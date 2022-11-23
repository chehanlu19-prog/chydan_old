package com.sunyard.woopay.data.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:额度变更dto
 * @Auther: li.xiang
 * @create: 2022/1/15
 */
@Data
@ApiModel
public class QuotaChangeDto {

	@ApiModelProperty("用户授信编号")
	private String userCreditId;

	@ApiModelProperty("变更金额")
	private BigDecimal changeAmout;
}
