package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:还款通知 还款计划列表
 * @author: ali.lv
 * @create: 2021/12/9 5:21 下午
 **/
@Data
public class RepaymentPlanListDto implements ApiReqContentDto {

	@ApiModelProperty("还款计划编号")
	private String repayPlanId;

	@ApiModelProperty("借款日期")
	private String borrowDate;

	@ApiModelProperty("交易流水号")
	private String galleryOrderId;

	@ApiModelProperty("币种")
	private String currency;

	@ApiModelProperty("计划还款日期")
	private String planRepayDate;

	@ApiModelProperty("计划还款金额")
	private String planRepayAmt;

	@ApiModelProperty("当前期数")
	private String currentDay;

	@ApiModelProperty("逾期天数")
	private String overdueDay;

	@ApiModelProperty("逾期金额")
	private String overdueAmt;

	@ApiModelProperty("实际还款日期")
	private String actualRepayDate;

	@ApiModelProperty("实际还款金额")
	private String actualRepayAmt;

	//0-未还款 1-还款中 2-已还款 3-已退款 4-已逾期
	@ApiModelProperty("还款状态")
	private String repayStatus;

	@Override
	public void validateParam() {
		IntoException.isEmpty("还款计划编号",repayPlanId);
		IntoException.isEmpty("借款日期",borrowDate);
		IntoException.isEmpty("币种",currency);
		IntoException.isEmpty("计划还款日期",planRepayDate);
		IntoException.isEmpty("计划还款金额",planRepayAmt);
		IntoException.isEmpty("当前期数",currentDay);
	}
}
