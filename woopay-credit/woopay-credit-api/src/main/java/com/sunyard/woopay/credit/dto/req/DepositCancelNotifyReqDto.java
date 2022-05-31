package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author taoye
 * @version 1.0
 * @desc 资方保证金
 * @date 2022/5/30 15:49
 */
@Data
public class DepositCancelNotifyReqDto implements ApiReqContentDto {

	/**
	 * 订单号
	 */
	@NotNull
	@ApiModelProperty(value = "订单号")
	private String orderId;

	/**
	 * 客户id
	 */
	@NotNull
	@ApiModelProperty(value = "客户id")
	private String customerId;


	/**
	 * 需退款给资金方的金额
	 */
	@NotNull
	@ApiModelProperty(value = "需退款给资金方的金额")
	private String refundAmt;

	/**
	 * 未还款计划列表
	 */
	@NotNull
	@ApiModelProperty(value = "未还款计划列表")
	private List<String> repayPlanList;

	/**
	 * 变动时间
	 */
	@NotNull
	@ApiModelProperty(value = "变动时间")
	private String changedTime;

	/**
	 * 通知内容
	 */
	@ApiModelProperty(value = "通知内容")
	private String content;

	/**
	 * 保留字段
	 */
	@ApiModelProperty(value = "保留字段")
	private Object reserved;

	@Override
	public void validateParam() {

		//必输性校验
		ParamValidateUtils.validate(this);
	}
}
