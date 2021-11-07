package com.sunyard.woopay.service.channel.cpcn.dto.agScanPay2811;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 扫码支付响应体
 * @date 2021-07-26 17:43:57
 * @Version 1.0
 */
@Data
public class ScanPayResBody {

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
	 * 获取二维码状态
	 */
	@XStreamAlias("Status")
	private String status;

	/**
	 * 二维码代码
	 */
	@XStreamAlias("CodeUrl")
	private String codeUrl;

	/**
	 * 二维码图片链接
	 */
	@XStreamAlias("ImageUrl")
	private String imageUrl;

	/**
	 * 失效时间(yyyyMMddHHmmss)
	 */
	@XStreamAlias("ExpireTime")
	private String expireTime;

	/**
	 * 支付回单流水号
	 */
	@XStreamAlias("BankTraceNo")
	private String bankTraceNo;

	/**
	 * 响应码
	 */
	@XStreamAlias("ResponseCode")
	private String responseCode;

	/**
	 * 响应信息
	 */
	@XStreamAlias("ResponseMessage")
	private String responseMessage;


}
