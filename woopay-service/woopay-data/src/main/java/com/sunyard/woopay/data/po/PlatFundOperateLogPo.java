package com.sunyard.woopay.data.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @description:资金操作记录(平台)返回参数
 * @author: ali.lv
 * @create: 2022/5/7 9:15 下午
 **/
@Data
@ApiModel(value = "资金操作记录(平台)返回参数")
public class PlatFundOperateLogPo {

	/**
	 * 操作人id
	 */
	@ApiModelProperty(value="操作人id")
	private String operatorId;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value="操作人")
	private String operatorName;

	/**
	 * 操作类型
	 */
	@ApiModelProperty(value="操作类型")
	private String actionType;

	/**
	 * 操作金额
	 */
	@ApiModelProperty(value="操作金额")
	private String actionAmt;

	/**
	 * 付款方
	 */
	@ApiModelProperty(value="付款方")
	private String payerName;

	/**
	 * 付款方
	 */
	@ApiModelProperty(value="付款方")
	private String payerId;

	/**
	 * 付款方
	 */
	@ApiModelProperty(value="付款方")
	private String cashierId;

	/**
	 * 收款方
	 */
	@ApiModelProperty(value="收款方")
	private String cashierName;

	/**
	 * 订单状态
	 */
	@ApiModelProperty(value="订单状态")
	private String orderStatus;

	/**
	 * 操作时间
	 */
	@ApiModelProperty(value="操作时间")
	private String operateTime;

	/**
	 * 操作金额
	 */
	@ApiModelProperty(value="手续费")
	private String feeAmt;

}
