package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @description:累计看板查询返回Dto
 * @author: ali.lv
 * @create: 2022/5/7 9:11 下午
 **/
@Data
@ApiModel(value = "累计看板")
public class CusumOrderPo {

	/**
	 * 累计订单数
	 */
	@ApiModelProperty(value="累计订单数")
	private Integer cusumOrderNum;

	/**
	 * 累计下单人数
	 */
	@ApiModelProperty(value="累计下单人数")
	private Integer cusumCustNum;

	/**
	 * 累计授信成功用户数
	 */
	@ApiModelProperty(value="累计授信成功用户数")
	private Integer cusumCreditSuccNum;

	/**
	 * 累计交易总金额
	 */
	@ApiModelProperty(value="累计交易总金额")
	private BigDecimal cusumGmv;

	/**
	 * 累计签约商户数
	 */
	@ApiModelProperty(value="累计签约商户数")
	private Integer cusumContractorNum;

	/**
	 * 累计逾期订单数
	 */
	@ApiModelProperty(value="累计逾期订单数")
	private Integer cusumOvdOrderNum;

	/**
	 * 累计曾违约用户数
	 */
	@ApiModelProperty(value="累计曾违约用户数")
	private Integer cusumDefCustNum;

	/**
	 * 累计提前清账率
	 */
	@ApiModelProperty(value="累计提前清账率")
	private Integer cusumEarlyclearNum;

	/**
	 * 当日在逾期状态订单数
	 */
	@ApiModelProperty(value="当日在逾期状态订单数")
	private Integer todayOvdOrderNum;

	/**
	 * 累计服务费收入
	 */
	@ApiModelProperty(value="累计服务费收入")
	private BigDecimal cusumServiceFee;

	/**
	 * 累计全平台订单数
	 */
	@ApiModelProperty(value="累计全平台订单数")
	private Integer cusumTotalOrderNum;

	/**
	 * 累计全平台下单人数
	 */
	@ApiModelProperty(value="累计全平台下单人数")
	private Integer cusumTotalCustNum;

	/**
	 * 累计全平台交易总金额
	 */
	@ApiModelProperty(value="累计全平台交易总金额")
	private BigDecimal cusumTotalGmv;

}
