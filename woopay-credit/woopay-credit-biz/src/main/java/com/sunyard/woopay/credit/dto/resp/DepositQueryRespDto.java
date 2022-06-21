package com.sunyard.woopay.credit.dto.resp;

import com.sunyard.woopay.credit.sendFunder.FunderResponseContent;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/6/10 13:51
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepositQueryRespDto extends FunderResponseContent {

	@ApiModelProperty(value = "可用余额")
	private String usableAmt;

	@ApiModelProperty(value = "冻结额度")
	private String frozenAmt;

	@ApiModelProperty(value = "响应描述")
	private String resultMsg;

	@ApiModelProperty(value = "响应结果")
	private String result;
}
