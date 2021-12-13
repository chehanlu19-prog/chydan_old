package com.sunyard.woopay.credit.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCreditQuotaRespDto {

	@ApiModelProperty(value = "可用额度")
	private String usableAmt;

//	@ApiModelProperty(value = "授信结果")
//	private String decisionResult;


}
