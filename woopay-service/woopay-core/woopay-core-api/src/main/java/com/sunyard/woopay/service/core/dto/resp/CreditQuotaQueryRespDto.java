package com.sunyard.woopay.service.core.dto.resp;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description:用户授信信息查询
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreditQuotaQueryRespDto extends ApiRespContentDto implements Serializable {

	@ApiModelProperty(value = "授信额度(两位小数)")
	private String defaultQuota;

	@ApiModelProperty(value = "可用额度(两位小数)")
	private String usableQuota;

	@ApiModelProperty(value = "是否可支付(是-Y,否-N) 有订单号时，该值必须返回")
	private String allowPay;

	@ApiModelProperty(value = "是否可分期(是-Y,否-N)")
	private String canStage;

}
