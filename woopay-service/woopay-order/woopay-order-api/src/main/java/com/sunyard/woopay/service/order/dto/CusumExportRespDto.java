package com.sunyard.woopay.service.order.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:交易看板数据导出dto
 * User: ali.lv
 * Date:2022/06/05 18:04
 */
@Data
@ApiModel(value = "累计看板")
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(15)
public class CusumExportRespDto {

	/**
	 * 累计日期
	 */
	@ApiModelProperty(value="累计日期")
	@ExcelProperty("日期")
	private String cusumDate;
	/**
	 * 累计订单数
	 */
	@ApiModelProperty(value="累计订单数")
	@ExcelProperty("累计订单数")
	private Integer cusumOrderNum;

	/**
	 * 累计下单人数
	 */
	@ApiModelProperty(value="累计下单人数")
	@ExcelProperty("累计下单人数")
	private Integer cusumCustNum;

	/**
	 * 累计授信成功用户数
	 */
	@ApiModelProperty(value="累计授信成功用户数")
	@ExcelProperty("累计授信成功用户数")
	private Integer cusumCreditSuccNum;

	/**
	 * 累计交易总金额
	 */
	@ApiModelProperty(value="累计交易总金额")
	@ExcelProperty("累计交易总金额")
	private String cusumGmv;

	/**
	 * 累计签约商户数
	 */
	@ApiModelProperty(value="累计签约商户数")
	@ExcelProperty("累计签约商户数")
	private Integer cusumContractorNum;

	/**
	 * 累计违约率
	 */
	@ApiModelProperty(value="累计违约率")
	@ExcelProperty("累计违约率")
	private String cusumDefaultRate;

	/**
	 * 累计曾违约用户数
	 */
	@ApiModelProperty(value="累计曾违约用户数")
	@ExcelProperty("累计曾违约用户数")
	private Integer cusumDefCustNum;

	/**
	 * 逾期订单率
	 */
	@ApiModelProperty(value="逾期订单率")
	@ExcelProperty("逾期订单率")
	private String overdueOrderRate;

	/**
	 * 累计服务费收入
	 */
	@ApiModelProperty(value="累计服务费收入")
	@ExcelProperty("累计服务费收入")
	private String cusumServiceFee;

	/**
	 * 平均费率
	 */
	@ApiModelProperty(value="平均费率")
	@ExcelProperty("平均费率")
	private String feeAverageRate;

	/**
	 * 累计全平台订单数
	 */
	@ApiModelProperty(value="累计全平台订单数")
	@ExcelProperty("累计全平台订单数")
	private Integer cusumTotalOrderNum;

	/**
	 * 累计全平台下单人数
	 */
	@ApiModelProperty(value="累计全平台下单人数")
	@ExcelProperty("累计全平台下单人数")
	private Integer cusumTotalCustNum;

	/**
	 * 累计全平台交易总金额
	 */
	@ApiModelProperty(value="累计全平台交易总金额")
	@ExcelProperty("累计全平台交易总金额")
	private String cusumTotalGmv;

}
