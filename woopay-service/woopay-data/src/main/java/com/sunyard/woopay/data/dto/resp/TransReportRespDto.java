package com.sunyard.woopay.data.dto.resp;

import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 交易统计响应参数
 * @date 2022-03-09 14:54:48
 * @Version 1.0
 */
@Data
public class TransReportRespDto {

	/**
	 * 账单唯一编号
	 */
	private String billId;

	/**
	 * 账单日期
	 */
	private String billDate;

	/**
	 * 收款汇总笔数
	 */
	private String payCnt;

	/**
	 * 收款汇总金额
	 */
	private String payAmt;

	/**
	 * 退款汇总笔数
	 */
	private String refundCnt;

	/**
	 * 退款汇总金额
	 */
	private String refundAmt;

	/**
	 * 营销汇总笔数
	 */
	private String mktCnt;

	/**
	 * 营销汇总金额
	 */
	private String mktAmt;

	/**
	 * 商户实收汇总金额
	 */
	private String actualAmt;

	/**
	 * 平台服务费金额
	 */
	private String platFeeAmt;

	/**
	 * 通道手续费金额
	 */
	private String galleryFeeAmt;

	/**
	 * 实收净额
	 */
	private String actualNetAmt;

}
