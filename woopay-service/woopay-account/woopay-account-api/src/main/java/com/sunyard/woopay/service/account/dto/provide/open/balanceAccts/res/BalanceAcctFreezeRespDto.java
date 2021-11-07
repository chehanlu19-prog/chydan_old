package com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.res;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/4/29 14:25
 */
@Data
public class BalanceAcctFreezeRespDto {
	/**
	 *系统订单号
	 */
	private String balanceAcctFreezeId;
	/**
	 *平台订单号
	 */
	private String outRequestNo;
	/**
	 *冻结/解冻
	 */
	private Boolean freeze;
	/**
	 * 交易状态
	 */
	private String status;
	/**
	 *处理结束时间
	 */
	private LocalDateTime finishedAt;
	/**
	 *备注
	 */
	private String remark;
	/**
	 *自定义参数
	 */
	private Map<String, Object> metadata;
}
