package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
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
	private LocalDate cusumDate;

}
