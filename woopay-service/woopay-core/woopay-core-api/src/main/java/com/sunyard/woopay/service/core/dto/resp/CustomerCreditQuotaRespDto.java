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
public class CustomerCreditQuotaRespDto {

	@ApiModelProperty(value = "可用额度")
	private String usableQuota;

	@ApiModelProperty(value = "授信额度")
	private String defaultQuota;

	@ApiModelProperty(value = "是否可以分期")
	private String canStage;

}
