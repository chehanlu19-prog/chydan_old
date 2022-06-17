package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.constant.enums.DepositNotifyEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ParamValidateError;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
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
		if (DepositNotifyEnum.RECHARGE.getCode().equals(this.getNoticeType())){

			if (StringUtils.isEmpty(this.getDepositAmtInfo().getUsableAmt())){
				throw new ParamValidateMissException(ParamValidateError.MISS_USABLE_AMT);
			}
			if (StringUtils.isEmpty(this.getDepositAmtInfo().getFrozenAmt())){
				throw new ParamValidateMissException(ParamValidateError.MISS_FROZEN_AMT);
			}
			if (StringUtils.isEmpty(this.getDepositAmtChgInfo().getDepositRatio())) {
				throw new ParamValidateMissException(ParamValidateError.MISS_DEPOSIT_RATIO);
			}
			if (StringUtils.isEmpty(this.getChangedTime())){
				throw new ParamValidateMissException(ParamValidateError.MISS_CHANGED_TIME);
			}
		}else if (DepositNotifyEnum.OVERDUE_DEDUCTION.getCode().equals(this.getNoticeType()) ||
				DepositNotifyEnum.BUY_OFF_DEDUCTION.getCode().equals(this.getNoticeType())){
			//通知类型为2 3
			if (StringUtils.isEmpty(this.getDepositAmtInfo().getUsableAmt())){
				throw new ParamValidateMissException(ParamValidateError.MISS_USABLE_AMT);
			}
			if (StringUtils.isEmpty(this.getDepositAmtInfo().getFrozenAmt())){
				throw new ParamValidateMissException(ParamValidateError.MISS_FROZEN_AMT);
			}
			if (StringUtils.isEmpty(this.getDepositAmtChgInfo().getDepositRatio())){
				throw new ParamValidateMissException(ParamValidateError.MISS_DEPOSIT_RATIO);
			}
			if (StringUtils.isEmpty(this.getDepositAmtChgInfo().getChangeFrozenAmt())){
				throw new ParamValidateMissException(ParamValidateError.MISS_CHANGE_FROZEN_AMT);
			}
			if (StringUtils.isEmpty(this.getDepositAmtChgInfo().getChangeUsableAmt())){
				throw new ParamValidateMissException(ParamValidateError.MISS_CHANGE_USABLE_AMT);
			}
			if (StringUtils.isEmpty(this.getOrderId())){
				throw new ParamValidateMissException(ParamValidateError.MISS_ORDER_ID);
			}
			if (StringUtils.isEmpty(this.getChangedTime())){
				throw new ParamValidateMissException(ParamValidateError.MISS_CHANGED_TIME);
			}
			if (CollectionUtils.isEmpty(this.getRepayPlanList())){
				throw new ParamValidateMissException(ParamValidateError.MISS_REPAY_PLAN_LIST);
			}

		}else {
			throw new ParamValidateMissException(ParamValidateError.WRONG_NOTICE_TYPE);
		}
	}
}
