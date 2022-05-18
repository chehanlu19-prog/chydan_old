package com.sunyard.woopay.service.order.dto.resp;

import com.sunyard.woopay.data.po.ComparePo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @description:累计看板环比数据查询返回Dto
 * @author: ali.lv
 * @create: 2022/5/7 9:11 下午
 **/
@Data
@ApiModel(value = "累计看板环比数据查询返回Dto")
public class CusumCompareRespDto {

	/**
	 * 累计订单数
	 */
	@ApiModelProperty(value="累计订单数")
	private ComparePo cusumOrderNum;

	/**
	 * 累计下单人数
	 */
	@ApiModelProperty(value="累计下单人数")
	private ComparePo cusumCustNum;

	/**
	 * 累计授信成功用户数
	 */
	@ApiModelProperty(value="累计授信成功用户数")
	private ComparePo cusumCreditSuccNum;

	/**
	 * 累计交易总金额
	 */
	@ApiModelProperty(value="累计交易总金额")
	private ComparePo cusumGmv;

	/**
	 * 累计签约商户数
	 */
	@ApiModelProperty(value="累计签约商户数")
	private ComparePo cusumContractorNum;

	/**
	 * 累计违约率
	 */
	@ApiModelProperty(value="累计违约率")
	private ComparePo cusumDefaultRate;

	/**
	 * 累计曾违约用户数
	 */
	@ApiModelProperty(value="累计曾违约用户数")
	private ComparePo cusumDefCustNum;

	/**
	 * 逾期订单率
	 */
	@ApiModelProperty(value="逾期订单率")
	private ComparePo overdueOrderRate;

	/**
	 * 累计服务费收入
	 */
	@ApiModelProperty(value="累计服务费收入")
	private ComparePo cusumServiceFee;

	/**
	 * 平均费率
	 */
	@ApiModelProperty(value="平均费率")
	private ComparePo feeAverageRate;

	/**
	 * 累计全平台订单数
	 */
	@ApiModelProperty(value="累计全平台订单数")
	private ComparePo cusumTotalOrderNum;

	/**
	 * 累计全平台下单人数
	 */
	@ApiModelProperty(value="累计全平台下单人数")
	private ComparePo cusumTotalCustNum;

	/**
	 * 累计全平台交易总金额
	 */
	@ApiModelProperty(value="累计全平台交易总金额")
	private ComparePo cusumTotalGmv;
}
