package com.sunyard.woopay.credit.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @ClassName CrRepaymentPlanResDto
 * @PACKAGE_NAME: com.sunyard.woopay.credit.dto.resp
 * @Description: TODO
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/15 19:50
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CrRepaymentPlanReqDto implements Serializable {

	/**
	 * 编号
	 */
	@ApiModelProperty(value="编号")
	private String repayPlanId;
	/**
	 * 借据号
	 */
	@ApiModelProperty(value="借据号")
	private String iouId;
	/**
	 * 支付订单编号
	 */
	@ApiModelProperty(value="支付订单编号")
	private String payOrderId;
	/**
	 * 还款订单编号
	 */
	@ApiModelProperty(value="还款订单编号")
	private String repayOrderId;
	/**
	 * 退款订单编号
	 */
	@ApiModelProperty(value="退款订单编号")
	private String refundOrderId;
	/**
	 * 客户编号
	 */
	@ApiModelProperty(value="客户编号")
	private String customerId;
	/**
	 * 客户名称
	 */
	@ApiModelProperty(value="客户名称")
	private String customerName;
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
	 * 资方编号
	 */
	@ApiModelProperty(value="资方编号")
	private String funderId;
	/**
	 * 资方名称
	 */
	@ApiModelProperty(value="资方名称")
	private String funderName;
	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;

	/**
	 * 计划还款日期
	 */
	@ApiModelProperty(value="计划还款日期")
	private LocalDateTime[] planRepayDate;

	/**
	 * 计划还款日期
	 */
	@ApiModelProperty(value="计划还款日期")
	private LocalDateTime startPlanRepayDate;

	/**
	 * 计划还款日期
	 */
	@ApiModelProperty(value="计划还款日期")
	private LocalDateTime endPlanRepayDate;
	/**
	 * 计划还款金额
	 */
	@ApiModelProperty(value="计划还款金额")
	private BigDecimal planRepayAmt;
	/**
	 * 当前期数
	 */
	@ApiModelProperty(value="当前期数")
	private Integer currentDay;
	/**
	 * 逾期天数
	 */
	@ApiModelProperty(value="逾期天数")
	private Integer overdueDay;
	/**
	 * 逾期金额
	 */
	@ApiModelProperty(value="逾期金额")
	private BigDecimal overdueAmt;
	/**
	 * 实际还款日期
	 */
	@ApiModelProperty(value="实际还款日期")
	private LocalDateTime actualRepayDate;
	/**
	 * 实际还款金额
	 */
	@ApiModelProperty(value="实际还款金额")
	private BigDecimal actualRepayAmt;
	/**
	 * 还款提醒开始时间
	 */
	@ApiModelProperty(value="还款提醒开始时间")
	private LocalDateTime repayRemingStartTime;
	/**
	 * 还款状态
	 */
	@ApiModelProperty(value="还款状态")
	private String repayStatus;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	private LocalDateTime createdTime;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value="修改时间")
	private LocalDateTime updatedTime;
}
