package com.sunyard.woopay.service.channel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description H5/手机网站支付应答DTO
 * @Author daoq.c
 * @Date 2018/6/25 17:24
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class H5PayRespDto {

	/**
	 * 支付订单号
	 */
    private String payOrdId;
	/**
	 * 订单金额
	 */
	private BigDecimal ordAmt;
	/**
	 * 返回信息内容
	 */
    private String payInfo;
	/**
	 * 中金支付返回信息
	 */
	private String message;

	/**
	 * 中金支付返回密钥
	 */
	private String signature;

	private String status;

	/**
	 * 授权码
	 */
	private String authCode;

	/**
	 * 分账模式：
	 * 10=不分帐
	 * 20=按比例分账
	 * 30=按金额分账
	 * 注:只有当机构配置中 splitFlag=20（支持分账结
	 * 算）才展示该节点
	 */
	private String splitType;

	/**
	 * 分账结果
	 */
	private String splitResult;

	/**
	 * 失效时间(yyyyMMddHHmmss)
	 */
	private String expireTime;

	/**
	 * 支付平台收到银行通知时间,格 式::yyyyMMddHHmmssSSS
	 */
	private String bankTxTime;

	/**
	 * 响应码
	 */
	private String responseCode;

	/**
	 * 响应消息
	 */
	private String responseMessage;

}
