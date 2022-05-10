package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:累计看板查询返回Dto
 * @author: ali.lv
 * @create: 2022/5/7 9:11 下午
 **/
@Data
@ApiModel(value = "累计看板")
public class CusumQueryPo {

	/**
	 * 累计订单数
	 */
	@ApiModelProperty(value="累计订单数")
	private String orderNumPerc;

	/**
	 * 累计下单人数
	 */
	@ApiModelProperty(value="累计下单人数")
	private String custNumPerc;

	/**
	 * 累计授信成功用户数
	 */
	@ApiModelProperty(value="累计授信成功用户数")
	private String creditSuccNumPerc;

	/**
	 * 累计交易总金额
	 */
	@ApiModelProperty(value="累计交易总金额")
	private String gmvPerc;

	/**
	 * 累计签约商户数
	 */
	@ApiModelProperty(value="累计签约商户数")
	private String contractorNumPerc;

	/**
	 * 累计违约率
	 */
	@ApiModelProperty(value="累计违约率")
	private String defaultRatePerc;

	/**
	 * 累计曾违约用户数
	 */
	@ApiModelProperty(value="累计曾违约用户数")
	private String defCustNumPerc;

	/**
	 * 逾期订单率
	 */
	@ApiModelProperty(value="逾期订单率")
	private String overdueOrderRatePerc;

	/**
	 * 累计服务费收入
	 */
	@ApiModelProperty(value="累计服务费收入")
	private String serviceFeePerc;

	/**
	 * 平均费率
	 */
	@ApiModelProperty(value="平均费率")
	private String feeAverageRatePerc;

	/**
	 * 累计全平台订单数
	 */
	@ApiModelProperty(value="累计全平台订单数")
	private String totalOrderNumPerc;

	/**
	 * 累计全平台下单人数
	 */
	@ApiModelProperty(value="累计全平台下单人数")
	private String totalCustNumPerc;

	/**
	 * 累计全平台交易总金额
	 */
	@ApiModelProperty(value="累计全平台交易总金额")
	private String totalGmvPerc;
}
