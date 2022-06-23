package com.sunyard.woopay.data.dto.resp.order.board;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description:商户交易明细看板
 * @author: ali.lv
 * @create: 2022/5/7 9:25 下午
 **/
@Data
@ApiModel(value = "商户交易明细看板")
public class QueryMchDetailListRespDto {

	/**
	 * 商户编号
	 */
	@ApiModelProperty(value="商户编号")
	private String merchantId;

	/**
	 * 商户名称
	 */
	@ApiModelProperty(value="商户名称")
	private String merchantName;

	/**
	 * 商户主体名称
	 */
	@ApiModelProperty(value="商户主体名称")
	private String merchantMainName;

	/**
	 * 服务费费率
	 */
	@ApiModelProperty(value="服务费费率")
	private String serviceFee;

	/**
	 * 返佣费率
	 */
	@ApiModelProperty(value="返佣费率")
	private String rakeBakeFee;

	/**
	 * 服务费收入
	 */
	@ApiModelProperty(value="服务费收入")
	private BigDecimal serviceFeeIncome;

	/**
	 * 商户交易订单数
	 */
	@ApiModelProperty(value="商户交易订单数")
	private Integer payOrderNum;

	/**
	 * 商户交易金额
	 */
	@ApiModelProperty(value="商户交易金额")
	private BigDecimal payTotalAmt;

	/**
	 * 客单价
	 */
	@ApiModelProperty(value="客单价")
	private BigDecimal custUnitPrice;

	/**
	 * 商户退款订单数
	 */
	@ApiModelProperty(value="商户退款订单数")
	private Integer refundOrderNum;

	/**
	 * 商户退款金额
	 */
	@ApiModelProperty(value="商户退款金额")
	private BigDecimal refundTotalAmt;

	/**
	 * 商户线上订单数
	 */
	@ApiModelProperty(value="商户线上订单数")
	private Integer onlineOrderNum;

	/**
	 * 商户门店订单数
	 */
	@ApiModelProperty(value="商户门店订单数")
	private Integer storeOrderNum;

	/**
	 * 商户门店动销数
	 */
	@ApiModelProperty(value="商户门店动销数")
	private Integer storeMovepinNum;

	/**
	 * 商户信息日期
	 */
	@ApiModelProperty(value="商户信息日期")
	private LocalDateTime mchDetailDate;
}
