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
 * @desc 资方保证金变动通知
 * @date 2022/5/5 10:51
 */
@Data
public class DepositNotifyReqDto implements ApiReqContentDto {

	/**
	 * 通知类型
	 */
	@NotNull
	@ApiModelProperty(value = "通知类型")
	private String noticeType;

	/**
	 * 保证金信息
	 */
	@NotNull
	@ApiModelProperty(value = "保证金信息")
	private DepositAmtInfo depositAmtInfo;

	/**
	 * 保证金变动信息
	 */
	@NotNull
	@ApiModelProperty(value = "保证金变动信息")
	private DepositAmtChgInfo depositAmtChgInfo;

	/**
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	private String orderId;

	/**
	 * 还款计划列表
	 */
	@ApiModelProperty(value = "还款计划列表")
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
