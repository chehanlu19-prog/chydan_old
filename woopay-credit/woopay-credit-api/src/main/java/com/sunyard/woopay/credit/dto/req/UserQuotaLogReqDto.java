package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description:额度变更日志请求参数
 * @Auther: ali.lv
 * @create: 2021/11/22
 */
@Data
@ApiModel
public class UserQuotaLogReqDto implements BaseReqContentDto {

	@ApiModelProperty("商户编号")
	private String merchantId;

	@ApiModelProperty("商户名称")
	private String merchantName;

	@ApiModelProperty("客户编号")
	private String customerId;

	@ApiModelProperty("客户名称")
	private String customerName;

	@ApiModelProperty("变更方向")
	private String changeDrctn;

	@ApiModelProperty("变更金额")
	private BigDecimal changeAmt;

	@ApiModelProperty("订单编号")
	private String orderId;

	@ApiModelProperty("支付场景")
	private String payScenes;

	@ApiModelProperty("币种")
	private String currency;

	@Override
	public void validateParam() {
		IntoException.isEmpty("商户编号",merchantId);
		IntoException.isEmpty("客户编号",customerId);
		IntoException.isEmpty("订单编号",orderId);
		IntoException.isEmpty("变更方向",changeDrctn);
		if(this.changeAmt.compareTo(new BigDecimal(0))<=0){
			throw IntoException.CHANGE_AMT_ILLEGAL;
		}
	}
}
