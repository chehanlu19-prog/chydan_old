package com.sunyard.woopay.service.channel.cpcn.dto.jumpPay2101;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @description: 跳转支付响应体
 */
@Data
public class JumpPayResBody {

	/**
	 * 机构编号
	 */
	@XStreamAlias("InstitutionID")
	private String institutionID;

	/**
	 * 支付交易流水号
	 */
	@XStreamAlias("PaymentNo")
	private String paymentNo;

	/**
	 * 获取授权码状态态
	 */
	@XStreamAlias("Status")
	private String status;

	/**
	 * 授权码
	 */
	@XStreamAlias("AuthCode")
	private String authCode;

	/**
	 * 分账模式：
	 * 10=不分帐
	 * 20=按比例分账
	 * 30=按金额分账
	 * 注:只有当机构配置中 splitFlag=20（支持分账结
	 * 算）才展示该节点
	 */
	@XStreamAlias("SplitType")
	private String splitType;

	/**
	 * 分账结果
	 */
	@XStreamAlias("SplitResult")
	private String splitResult;

	/**
	 * 失效时间(yyyyMMddHHmmss)
	 */
	@XStreamAlias("ExpireTime")
	private String expireTime;

	/**
	 * 支付平台收到银行通知时间,格 式::yyyyMMddHHmmssSSS
	 */
	@XStreamAlias("BankTxTime")
	private String BankTxTime;

	/**
	 * 响应码
	 */
	@XStreamAlias("ResponseCode")
	private String responseCode;

	/**
	 * 响应信息
	 */
	@XStreamAlias("ResponseMessage")
	private String esponseMessage;


}
