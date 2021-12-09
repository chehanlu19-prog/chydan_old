package com.sunyard.woopay.service.channel.dto.notify;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName PayNotifyDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.cpcn.dto.notify
 * @Description: 支付结果通知
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/9 14:21
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "支付结果通知")
public class PayNotifyDto {

	@ApiModelProperty(value = "订单号")
	private String orderNo;
	@ApiModelProperty(value = "支付流水号")
	private String txSN;
	@ApiModelProperty(value = "支付金额，单位：分")
	private String amount;
	@ApiModelProperty(value = "可用分账金额，单位：分")
	private String availableSplitAmount;
	/**
	 * 10=未支付
	 * 20=支付处理中
	 * 30=支付成功
	 * 40=支付失败
	 * 50=订单关闭
	 */
	@ApiModelProperty(value = "支付状态")
	private String status;
	/**
	 * 00=余额支付
	 * 10=快捷支付
	 * 80=跳转支付
	 */
	@ApiModelProperty(value = "支付方式")
	private String paymentWay;
	@ApiModelProperty(value = "收款用户手续费总金额,单位:分")
	private String payeeUserFee;
	@ApiModelProperty(value = "付款人手续费总金额,单位:分")
	private String payerUserFee;
	@ApiModelProperty(value = "支付类型:21-B2C,22-B2B")
	private String orderType;
	@ApiModelProperty(value = "收款人名称")
	private String payeeName;
	@ApiModelProperty(value = "收款人账号(收款人为机构户时非空)")
	private String payeeAccountNumber;
	@ApiModelProperty(value = "支付回单流水号")
	private String bankTraceNo;
	@ApiModelProperty(value = "平台订单号")
	private String traceNo;
	@ApiModelProperty(value = "失效时间,格式：yyyyMMddHHmmssSSS")
	private String expireTime;
	@ApiModelProperty(value = "银行处理时间,Status=30 时非空，格式：yyyyMMddHHmmssSSS")
	private String responseTime;
	@ApiModelProperty(value = "响应代码")
	private String responseCode;
	@ApiModelProperty(value = "响应消息")
	private String responseMessage;
}
