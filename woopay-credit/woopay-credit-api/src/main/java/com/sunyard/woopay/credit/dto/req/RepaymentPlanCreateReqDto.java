package com.sunyard.woopay.credit.dto.req;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @description:放款通知
 * @author: ali.lv
 * @create: 2021/12/12 11:14 上午
 **/
@Data
public class RepaymentPlanCreateReqDto implements ApiReqContentDto {

	@ApiModelProperty("订单号")
	private String orderId;

	@ApiModelProperty("支付交易流水")
	private String galleryOrderId;

	@ApiModelProperty("商户号")
	private String merchantId;

	@ApiModelProperty(value="商户名称")
	private String merchantName;

	@ApiModelProperty("客户号")
	private String customerId;

	@ApiModelProperty(value="客户名称")
	private String customerName;

	@ApiModelProperty(value="资方编号")
	private String funderId;

	@ApiModelProperty(value="资方名称")
	private String funderName;

	@ApiModelProperty(value="收单通道编号")
	private String galleryId;

	@ApiModelProperty(value="收单通道名称")
	private String galleryName;

	@ApiModelProperty(value="借款日期")
	private String borrowDate;

	@ApiModelProperty("放款金额")
	private String loanAmt;

	@ApiModelProperty(value="币种")
	private String currency;

	@ApiModelProperty(value = "分期信息")
	private List<CaclStageRuleRespDto.RepayListDto> repayList;

	@Override
	public void validateParam() {
		IntoException.isEmpty("订单号",orderId);
		IntoException.isEmpty("支付交易流水",galleryOrderId);
		IntoException.isEmpty("放款金额",loanAmt);
		IntoException.isEmpty("商户号",merchantId);
		IntoException.isEmpty("客户号",customerId);
	}
}
