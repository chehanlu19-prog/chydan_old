package com.sunyard.woopay.exchange.dto.order.query;

import lombok.Data;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/8/18 12:10
 */
@Data
public class GoodInfoList {

	/**
	 * 商品名称
	 */
	private String goodName;

	/**
	 * 商品价格
	 */
	private int goodPrice;

	/**
	 * 数量
	 */
	private int quantity;

	/**
	 * 商品图片
	 */
	private String goodImage;

	/**
	 * 品牌名称
	 */
	private String brandName;

	/**
	 * 商品类目
	 */
	private String goodsCategory;

	/**
	 * 商品Id
	 */
	private String goodId;
}
