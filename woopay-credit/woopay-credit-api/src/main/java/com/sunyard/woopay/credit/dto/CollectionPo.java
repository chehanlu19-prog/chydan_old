package com.sunyard.woopay.credit.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author ali.lv
 * @description 汇总po
 * @createTime 2022/05/01 23:51
 */
@Data
public class CollectionPo {

    /**
     * 订单数量
     */
    private int orderNum;

	/**
	 * 客户数量
	 */
	private int custNum;

    /**
     * 资方编号
     */
    private String funderId;

	/**
	 * 计划还款金额
	 */
	private String planRepayAmt;

	/**
	 * 商户编号
	 */
	private String merchantId;
}
