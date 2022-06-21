package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @description:商户明细看板返回参数
 * @author: ali.lv
 * @create: 2022/5/7 9:15 下午
 **/
@Data
@ApiModel(value = "商户明细看板")
public class MchDetailResultPo {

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
	 * 交易客户数
	 */
	@ApiModelProperty(value="交易客户数")
	private Integer payCustNum;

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
	 * 商户逾期AR回购未偿金额
	 */
	@ApiModelProperty(value="商户逾期AR回购未偿金额")
	private BigDecimal mchOvdOrderAmt;

	/**
	 * 可用额度
	 */
	@ApiModelProperty(value="可用额度")
	private BigDecimal usableQuota;

	/**
	 * 授信额度
	 */
	@ApiModelProperty(value="授信额度")
	private BigDecimal defaultQuota;

	/**
	 * 商户额度有效期
	 */
	@ApiModelProperty(value="商户额度有效期")
	private LocalDateTime invalidTime;

	/**
	 * 商户信息日期
	 */
	@ApiModelProperty(value="商户信息日期")
	private LocalDate mchDetailDate;
}
