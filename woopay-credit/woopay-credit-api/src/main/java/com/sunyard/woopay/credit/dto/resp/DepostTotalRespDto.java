package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金汇总
 * @date 2022/5/9 14:37
 */
@Data
public class DepostTotalRespDto  {

	@ApiModelProperty(value="保证金金额")
	private BigDecimal totalAmt;

	@ApiModelProperty(value="可用余额")
	private BigDecimal usableAmt;

	@ApiModelProperty(value="冻结余额")
	private BigDecimal frozenAmt;

	@ApiModelProperty(value="更新时间")
	private LocalDateTime updatedTime;

}
