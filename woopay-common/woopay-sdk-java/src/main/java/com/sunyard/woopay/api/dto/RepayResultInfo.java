package com.sunyard.woopay.api.dto;

import com.sunyard.woopay.api.response.FirstPayResultQueryResponse;
import lombok.Data;

import java.util.List;

/**
 * @author ：ali.lv
 * @date ：Created in 2022/8/30 14:56
 * @description：还款订单信息dto
 * @modified By：
 * @version: 1.0
 */
@Data
public class RepayResultInfo {

    /**
     * 平台订单号
     */
    private String orderId;

    /**
     * 支付类型
     */
    private String bizType;

    /**
     * 订单来源
     */
    private String sourceType;

	/**
	 * 优惠金额
	 */
	private String discountAmt;

    /**
     * 订单总金额
     */
    private String orderAmt;

	/**
	 * 用户已付金额
	 */
	private String paidAmt;

    /**
     * 创建时间
     */
    private String createTime;

	/**
	 * 支付完成时间
	 */
	private String paidTime;

    /**
     * 跳转商家地址
     */
    private String returnUrl;

	/**
	 * 分期付款信息
	 */
    private List<FirstPayResultQueryResponse.DeferredPayInfo> deferredPayInfo;

    /**
     * 商品信息
     */
    private List<FirstPayResultQueryResponse.GoodInfo> goodInfo;

	/**
	 * 提示信息
	 */
	private String tips;

	/**
	 * 商户信息
	 */
	private List<FirstPayResultQueryResponse.MerchantInfo> merchantInfo;

	/**
	 * 客户信息
	 */
	private List<FirstPayResultQueryResponse.CustomerInfo> customerInfo;


}
