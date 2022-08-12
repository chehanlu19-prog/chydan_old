package com.sunyard.woopay.service.core.dto.resp;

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

	@ApiModelProperty(value = "可用额度")
	private String defaultQuota;

	@ApiModelProperty(value = "默认额度")
	private String usableQuota;

	@ApiModelProperty(value="失效时间")
	private String invalidTime;

	@ApiModelProperty(value = "是否可以分期")
	private String canStage;

	@ApiModelProperty(value = "授信结果" , example = "1 通过 2 拒绝 3 人工")
	private String decisionResult;
}
