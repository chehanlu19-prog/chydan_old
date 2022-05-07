package com.sunyard.woopay.credit.dto.req;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author taoye
 * @version 1.0
 * @desc
 * @date 2022/5/6 14:06
 */
@Data
public class DepositIncreaseReqDto {


	/**
	 * 资方名称
	 */
	@ApiModelProperty(value="资方名称")
	private String funderName;



	/**
	 * 通知类型，1-冻结 2-逾期抵扣 3-收买撤销抵扣 4-解冻     5-充值
	 */
	@ApiModelProperty(value="通知类型，1-冻结 2-逾期抵扣 3-收买撤销抵扣 4-解冻     5-充值")
	private String noticeType;

	/**
	 * 当前保证金比例
	 */
	@ApiModelProperty(value="当前保证金比例")
	private BigDecimal depositRatio;


	/**
	 * 保证金可用金额
	 */
	@ApiModelProperty(value="保证金可用金额")
	private BigDecimal usableAmt;

	/**
	 * 保证金冻结余额
	 */
	@ApiModelProperty(value="保证金冻结余额")
	private BigDecimal frozenAmt;

	/**
	 * 可用余额变动的金额，带负号表示减少，无符号表示增多
	 */
	@ApiModelProperty(value="可用余额变动的金额，带负号表示减少，无符号表示增多")
	private BigDecimal changeUsableAmt;

	/**
	 * 冻结金额变动的金额，带负号表示减少，无符号表示增多
	 */
	@ApiModelProperty(value="冻结金额变动的金额，带负号表示减少，无符号表示增多")
	private BigDecimal changeFrozenAmt;

	/**
	 * 订单号
	 */
	@ApiModelProperty(value="订单号")
	private String orderId;

	/**
	 * 还款计划列表
	 */
	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty(value="还款计划列表")
	private Object repayPlanList;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	private LocalDateTime createdTime;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间")
	private LocalDateTime updatedTime;

	/**
	 * 备用1
	 */
	@ApiModelProperty(value="备用1")
	private String reserve1;

	/**
	 * 备用2
	 */
	@ApiModelProperty(value="备用2")
	private String reserve2;

	/**
	 * 备用3
	 */
	@ApiModelProperty(value="备用3")
	private String reserve3;

	/**
	 * 备用4
	 */
	@TableField(typeHandler = JacksonTypeHandler.class)
	@ApiModelProperty(value="备用4")
	private Object reserve4;
}
