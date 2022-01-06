package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:授信额度通知资金方
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel
public class QuotaNotifyFunderReqDto implements ApiReqContentDto {
	@ApiModelProperty("商户编号")
	private String merchantId;

	@ApiModelProperty("客户编号")
	private String customerId;

	@ApiModelProperty("业务渠道")
	private String bizChannel;

	@ApiModelProperty("资方编号")
	private String funderId;

	@ApiModelProperty("资方名称")
	private String funderName;

	@ApiModelProperty("授信金额")
	private BigDecimal creditAmout;

	@Override
	public void validateParam() {

	}
}
