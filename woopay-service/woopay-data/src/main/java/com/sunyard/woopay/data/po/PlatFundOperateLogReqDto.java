package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * @description:资金操作记录(平台)
 * @author: ali.lv
 * @create: 2022/5/24 1:18 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class PlatFundOperateLogReqDto {

	@ApiModelProperty(value ="当前页数")
	private int current;

	@ApiModelProperty(value ="查询笔数")
	private int size;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operatorName;

	/**
	 * 操作类型
	 */
	@ApiModelProperty(value = "操作类型")
	private String actionType;

	/**
	 * 付款方
	 */
	@ApiModelProperty(value = "付款方")
	private String payerId;

	/**
	 * 付款方
	 */
	@ApiModelProperty(value = "付款方")
	private String payerName;

	/**
	 * 收款方
	 */
	@ApiModelProperty(value = "收款方")
	private String cashierId;

	/**
	 * 付款方
	 */
	@ApiModelProperty(value = "付款方")
	private String cashierName;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value = "订单状态")
	private String orderStatus;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value = "通道编号")
	private String galleryId;

	/**
	 * 机构类型
	 */
	@ApiModelProperty(value = "机构类型")
	private String blngSrcTp;

	/**
	 * 机构编号
	 */
	@ApiModelProperty(value = "机构编号")
	private String blngSrcId;

	/**
	 * 开始日期
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "开始日期")
	private LocalDate startDate;

	/**
	 * 结束日期
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@ApiModelProperty(value = "结束日期")
	private LocalDate endDate;
}
