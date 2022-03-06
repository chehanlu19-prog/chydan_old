package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:额度变更
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@ApiModel
public class QuotaChangeReqDto implements BaseReqContentDto {

	@ApiModelProperty("商户编号")
	private String merchantId;

	@ApiModelProperty("客户编号")
	private String customerId;

	@ApiModelProperty("变更类型")
	private String changeType;

	@ApiModelProperty("变更金额")
	private BigDecimal changeAmout;

	@ApiModelProperty("订单编号")
	private String orderId;

	@ApiModelProperty("支付场景")
	private String payScenes;

	@Override
	public void validateParam() {
		IntoException.isEmpty("变更类型",changeType);
		if(this.changeAmout.compareTo(new BigDecimal(0))<=0){
			throw IntoException.CHANGE_AMT_ILLEGAL;
		}
	}
}
