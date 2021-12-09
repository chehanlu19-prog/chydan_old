package com.sunyard.woopay.service.channel.cpcn.dto.notify;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName RechargeOrWithdrawNotifyDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.notify
 * @Description: 充值/提现结果通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/9 9:54
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "充值/提现结果通知")
public class RechargeOrWithdrawNotifyDto {

	@ApiModelProperty(value = "原业务流水号")
	private String sourceTxSN;
	@ApiModelProperty(value = "原业务交易编码：4641=充值，4643=提现")
	private String sourceTxCode;
	@ApiModelProperty(value = "交易金额，单位：分")
	private String amount;
	@ApiModelProperty(value = "交易状态：30=成功，40=失败")
	private String status;
	@ApiModelProperty(value = "用户 ID")
	private String userID;
	@ApiModelProperty(value = "支付方式:10=快捷支付，20=网银支付，80=跳转支付")
	private String paymentWay;
	/**
	 * 快捷支付：11=个人
	 * 网银支付字段：<BankAccountType>
	 * 聚合支付字段：<QRPaymentType>
	 * 跳转支付字段：<PayWay>
	 */
	@ApiModelProperty(value = "实际支付方式")
	private String actualPaymentWay;
	@ApiModelProperty(value = "原业务流水号")
	private String actualPaymentType;
	@ApiModelProperty(value = "原业务流水号")
	private String responseTime;
	@ApiModelProperty(value = "原业务流水号")
	private String responseCode;
	@ApiModelProperty(value = "原业务流水号")
	private String responseMessage;
	@ApiModelProperty(value = "原业务流水号")
	private String bindingTxSN;
	@ApiModelProperty(value = "原业务流水号")
	private String withdrawalType;
	@ApiModelProperty(value = "原业务流水号")
	private String remark;
	@ApiModelProperty(value = "原业务流水号")
	private String cardType;
	@ApiModelProperty(value = "原业务流水号")
	private String payerBankAccountNumber;
	@ApiModelProperty(value = "原业务流水号")
	private String payerBankAccountName;
	@ApiModelProperty(value = "原业务流水号")
	private String payeeBankAccountNumber;
	@ApiModelProperty(value = "原业务流水号")
	private String payeeBankAccountName;
}
