package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/17 10:26 上午
 **/
@Data
public class FunderInterDto {

	@ApiModelProperty(value="客户借款申请")
	public CustBorrowApply custBorrowApply;

	@ApiModelProperty(value="放款通知")
	public CustLoanNotify custLoanNotify;

	@ApiModelProperty(value="客户退款通知")
	public CustRefundNotify custRefundNotify;

	@ApiModelProperty(value="商户退款通知")
	public MchRefundNotify mchRefundNotify;

	@ApiModelProperty(value="客户退款申请")
	public CustRefundApply custRefundApply;

	@ApiModelProperty(value="客户还款通知")
	public RepaymentNotify repaymentNotify;

	@ApiModelProperty(value="借款申请取消通知")
	public CustBorrowCancel custBorrowCancel;

	@ApiModelProperty(value="拆蛋查询资方保证金信息")
	public DepositQueryReqDto depositQueryReqDto;
}
