package com.sunyard.woopay.service.core.dto.resp;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentFontStyle;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * @author taoye
 * @description 计费规则导出
 * @date 2022-11-17 14:03
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
// 头字体设置成20
@HeadFontStyle(fontHeightInPoints = 10)
// 内容字体设置成20
@ContentFontStyle(fontHeightInPoints = 10)
@ContentRowHeight(40)
@HeadRowHeight(40)
@ColumnWidth(25)
public class CalcCostRuleRespDto {


	@ApiModelProperty(value = "规则编号")
	@ExcelProperty("规则编号")
	private String ruleId;

	/**
	 * 规则名称
	 */
	@ExcelProperty("规则名称")
	@ApiModelProperty(value = "规则名称")
	private String ruleName;

	/**
	 * 所属源类型
	 */
	@ExcelProperty("所属源类型")
	@ApiModelProperty(value = "所属源类型")
	private String blngSrcType;

	/**
	 * 所属源编号
	 */
	@ExcelProperty("所属源")
	@ApiModelProperty(value = "所属源")
	private String blngSrcId;

	/**
	 * 所属通道编号
	 */
	@ExcelProperty("所属通道")
	@ApiModelProperty(value = "所属通道")
	private String blngGalleryNo;

	/**
	 * 计费类型
	 */
	@ExcelProperty("计费类型")
	@ApiModelProperty(value = "计费类型")
	private String type;

	/**
	 * 计费类目
	 */
	@ExcelProperty("计费类目")
	@ApiModelProperty(value = "计费类目")
	private String category;

	/**
	 * 计费公式
	 */
	@ExcelProperty("计费公式")
	@ApiModelProperty(value = "计费公式")
	private String formula;

	/**
	 * 支付方式编号
	 */
	@ExcelProperty("支付方式")
	@ApiModelProperty(value = "支付方式")
	private String payMethId;


	/**
	 * 支付产品类型
	 */
	@ExcelProperty("支付产品类型")
	@ApiModelProperty(value = "支付产品类型")
	private String payChannel;
	/**
	 * 状态
	 */
	@ExcelProperty("状态")
	@ApiModelProperty(value = "状态")
	private String status;


	/**
	 * 创建人
	 */
	@ExcelProperty("创建人")
	@ApiModelProperty(value = "创建人")
	private String createdUserId;

	/**
	 * 变更人
	 */
	@ExcelProperty("变更人")
	@ApiModelProperty(value = "变更人")
	private String updatedUserId;

	/**
	 * 创建时间
	 */
	@ExcelProperty("创建时间")
	@ApiModelProperty(value = "创建时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private String createdTime;

	/**
	 * 更新时间
	 */
	@ExcelProperty("更新时间")
	@ApiModelProperty(value = "更新时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private String updatedTime;
}
