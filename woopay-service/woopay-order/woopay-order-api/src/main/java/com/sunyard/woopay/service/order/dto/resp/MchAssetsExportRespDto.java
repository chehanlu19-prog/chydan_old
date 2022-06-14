package com.sunyard.woopay.service.order.dto.resp;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:商户资产看板导出
 * User: li.xiang
 * Date:2022/6/1 11:16
 */
@Data
@ApiModel(value = "商户资产看板导出")
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(20)
@HeadRowHeight(20)
@ColumnWidth(15)
public class MchAssetsExportRespDto {
	/**
	 * 商户信息日期
	 */
	@ApiModelProperty(value="商户信息日期")
	@ExcelProperty("日期")
	private String mchDetailDate;

	/**
	 * 商户编号
	 */
	@ApiModelProperty(value="商户编号")
	@ExcelProperty("商户编号")
	private String merchantId;

	/**
	 * 商户名称
	 */
	@ApiModelProperty(value="商户名称")
	@ExcelProperty("商户名称")
	private String merchantName;

	/**
	 * 商户主体名称
	 */
	@ApiModelProperty(value="商户主体名称")
	@ExcelProperty("商户主体名称")
	private String merchantMainName;

	/**
	 * 商户授信额度
	 */
	@ApiModelProperty(value="商户授信额度")
	@ExcelProperty("商户授信额度")
	private String merchantDefaultQuota;

	/**
	 * 商户额度有效期
	 */
	@ApiModelProperty(value="商户额度有效期")
	@ExcelProperty("商户额度有效期")
	private String merchantInvalidTime;

	/**
	 * 商户可用额度
	 */
	@ApiModelProperty(value="商户可用额度")
	@ExcelProperty("商户可用额度")
	private String merchantUsableQuota;

	/**
	 * 商户逾期AR回购未偿还金额
	 */
	@ApiModelProperty(value="商户逾期AR回购未偿还金额")
	@ExcelProperty("商户逾期AR回购未偿还金额")
	private String mchOvdOrderAmt;

	/**
	 * 商户AR回购未偿率
	 */
	@ApiModelProperty(value="商户AR回购未偿率")
	@ExcelProperty("商户AR回购未偿率")
	private String buybackOutstandingRate;


}
