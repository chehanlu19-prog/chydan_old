package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description:累计看板查询返回Dto
 * @author: ali.lv
 * @create: 2022/5/7 9:11 下午
 **/
@Data
@ApiModel(value = "累计看板")
public class CusumQueryRespPo {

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
	 * 累计违约率
	 */
	@ApiModelProperty(value="累计违约率")
	private String cusumDefaultRate;

	/**
	 * 累计曾违约用户数
	 */
	@ApiModelProperty(value="累计曾违约用户数")
	private Integer cusumDefCustNum;

	/**
	 * 逾期订单率
	 */
	@ApiModelProperty(value="逾期订单率")
	private String overdueOrderRate;

	/**
	 * 累计服务费收入
	 */
	@ApiModelProperty(value="累计服务费收入")
	private BigDecimal cusumServiceFee;

	/**
	 * 平均费率
	 */
	@ApiModelProperty(value="平均费率")
	private String feeAverageRate;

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

	/**
	 * 较昨日
	 */
	@ApiModelProperty(value="较昨日")
	private CusumQueryPo ydayCusumPerc;

	/**
	 * 较上周
	 */
	@ApiModelProperty(value="较上周")
	private CusumQueryPo lweekCusumPerc;

	/**
	 * 累计日期
	 */
	@ApiModelProperty(value="累计日期")
	private LocalDateTime cusumDate;




	/**
	 * 累计订单数较昨日
	 *//*
	@ApiModelProperty(value="累计订单数较昨日")
	private String orderNumYday;

	*//**
	 * 累计订单数较上周
	 *//*
	@ApiModelProperty(value="累计订单数较上周")
	private String orderNumLweek;

	*//**
	 * 累计下单人数较昨日
	 *//*
	@ApiModelProperty(value="累计下单人数较昨日")
	private String custNumYday;

	*//**
	 * 累计下单人数较上周
	 *//*
	@ApiModelProperty(value="累计下单人数较上周")
	private String custNumLweek;

	*//**
	 * 累计授信成功用户数较昨日
	 *//*
	@ApiModelProperty(value="累计授信成功用户数较昨日")
	private Integer creditSuccNumYday;

	*//**
	 * 累计授信成功用户数较上周
	 *//*
	@ApiModelProperty(value="累计授信成功用户数较上周")
	private Integer creditSuccNumLweek;

	*//**
	 * 累计交易总金额较昨日
	 *//*
	@ApiModelProperty(value="累计交易总金额较昨日")
	private BigDecimal gmvYday;

	*//**
	 * 累计交易总金额较上周
	 *//*
	@ApiModelProperty(value="累计交易总金额较上周")
	private BigDecimal gmvLweek;

	*//**
	 * 累计签约商户数较昨日
	 *//*
	@ApiModelProperty(value="累计签约商户数较昨日")
	private Integer contractorNumYday;

	*//**
	 * 累计签约商户数较上周
	 *//*
	@ApiModelProperty(value="累计签约商户数较上周")
	private Integer contractorNumLweek;

	*//**
	 * 累计违约率较昨日
	 *//*
	@ApiModelProperty(value="累计违约率较昨日")
	private Integer defaultRateYday;

	*//**
	 * 累计违约率较上周
	 *//*
	@ApiModelProperty(value="累计违约率较上周")
	private Integer defaultRateLweek;

	*//**
	 * 累计曾违约用户数较昨日
	 *//*
	@ApiModelProperty(value="累计曾违约用户数较昨日")
	private Integer defCustNumYday;

	*//**
	 * 累计曾违约用户数较上周
	 *//*
	@ApiModelProperty(value="累计曾违约用户数较上周")
	private Integer defCustNumLweek;

	*//**
	 * 逾期订单率较昨日
	 *//*
	@ApiModelProperty(value="逾期订单率较昨日")
	private Integer overdueOrderRateYday;

	*//**
	 * 逾期订单率较上周
	 *//*
	@ApiModelProperty(value="逾期订单率较上周")
	private Integer overdueOrderRateLweek;

	*//**
	 * 累计服务费收入较昨日
	 *//*
	@ApiModelProperty(value="累计服务费收入较昨日")
	private BigDecimal serviceFeeYday;

	*//**
	 * 累计服务费收入较上周
	 *//*
	@ApiModelProperty(value="累计服务费收入")
	private BigDecimal serviceFeeLweek;

	*//**
	 * 平均费率较昨日
	 *//*
	@ApiModelProperty(value="平均费率较昨日")
	private String feeAverageRateYday;

	*//**
	 * 平均费率较上周
	 *//*
	@ApiModelProperty(value="平均费率较上周")
	private String feeAverageRateLweek;

	*//**
	 * 累计全平台订单数较昨日
	 *//*
	@ApiModelProperty(value="累计全平台订单数较昨日")
	private Integer totalOrderNumYday;

	*//**
	 * 累计全平台订单数较上周
	 *//*
	@ApiModelProperty(value="累计全平台订单数较上周")
	private Integer totalOrderNumLweek;

	*//**
	 * 累计全平台下单人数较昨日
	 *//*
	@ApiModelProperty(value="累计全平台下单人数较昨日")
	private Integer totalCustNumYday;

	*//**
	 * 累计全平台下单人数较上周
	 *//*
	@ApiModelProperty(value="累计全平台下单人数较上周")
	private Integer totalCustNumLweek;

	*//**
	 * 累计全平台交易总金额较昨日
	 *//*
	@ApiModelProperty(value="累计全平台交易总金额较昨日")
	private BigDecimal totalGmvYday;

	*//**
	 * 累计全平台交易总金额较上周
	 *//*
	@ApiModelProperty(value="累计全平台交易总金额较上周")
	private BigDecimal totalGmvLweek;*/

}
