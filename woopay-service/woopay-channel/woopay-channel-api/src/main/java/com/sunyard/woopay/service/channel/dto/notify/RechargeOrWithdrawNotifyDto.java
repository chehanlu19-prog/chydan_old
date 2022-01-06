package com.sunyard.woopay.service.channel.dto.notify;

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
	 * 11=个人账户
	 * 12=企业账户
	 * 45=H5 支付
	 * 46=APP 支付
	 * 47=手机迷你付
	 * 48=手机 Pay
	 * 50=JSAPI
	 * 51=小程序支付
	 */
	@ApiModelProperty(value = "实际支付方式")
	private String actualPaymentWay;
	/**
     * 10=借记卡
	 * 10=借记卡
	 * 聚合支付字段：41=正扫，42=反扫，43=公众号，44=小程序，45=H5，46=APP
	 * 跳转支付字段：45=H5 支付，46=APP 支付，47=手机迷你付，48=手机 Pay，50=JSAPI，51=小程序支付
	 */
	@ApiModelProperty(value = "实际支付类型")
	private String actualPaymentType;
	@ApiModelProperty(value = "响应时间")
	private String responseTime;
	@ApiModelProperty(value = "响应代码")
	private String responseCode;
	@ApiModelProperty(value = "响应消息")
	private String responseMessage;
	@ApiModelProperty(value = "绑卡流水号")
	private String bindingTxSN;
	@ApiModelProperty(value = "提现方式；0-接口提现，1-商户服务系统提现，2-自动提现")
	private String withdrawalType;
	@ApiModelProperty(value = "备注")
	private String remark;
	@ApiModelProperty(value = "实际支付卡类型：10=余额,20=借记卡,40=未知")
	private String cardType;
	@ApiModelProperty(value = "付款人账户号码")
	private String payerBankAccountNumber;
	@ApiModelProperty(value = "付款人账户名称")
	private String payerBankAccountName;
	@ApiModelProperty(value = "收款人账户号码")
	private String payeeBankAccountNumber;
	@ApiModelProperty(value = "收款人账户名称")
	private String payeeBankAccountName;
}
