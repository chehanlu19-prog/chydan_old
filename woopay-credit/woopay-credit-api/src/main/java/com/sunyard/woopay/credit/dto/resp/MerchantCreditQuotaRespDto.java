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
public class MerchantCreditQuotaRespDto {

	@ApiModelProperty(value = "授信额度")
	private String creditQuota;

	@ApiModelProperty(value = "授信结果" , example = "1 通过 2 拒绝 3 人工")
	private String decisionResult;
}
