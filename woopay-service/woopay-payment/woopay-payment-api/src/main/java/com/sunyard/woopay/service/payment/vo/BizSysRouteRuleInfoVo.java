package com.sunyard.woopay.service.payment.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class BizSysRouteRuleInfoVo {

	//主键
	private String id;

	private String bizSysId;

	//路由id
	private String routeId;

	//路由名称
	private String routeName;

	//路由规则id
	private String routeRuleId;

	//网关银行
	private String gateBankId;

	//优先级
	private String priority;

	//时间范围
	private String timeScope;

	//金额下限
	private BigDecimal minAmt;

	//金额上限
	private BigDecimal maxAmt;

	//执行概率
	private double probability;

	//网关渠道
	private String gateChnId;

	//状态
	private String status;

}
