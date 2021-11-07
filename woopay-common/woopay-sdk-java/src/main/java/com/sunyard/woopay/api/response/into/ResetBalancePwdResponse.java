package com.sunyard.woopay.api.response.into;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @Description 重置电子账簿交易授权码响应体
 * @Author : daoq.c
 * @Date : 2021/1/19 15:58
 * @Version : 1.0
 */
@Data
public class ResetBalancePwdResponse extends WoopayResponseContent {

	/**
	 * 用户ID
	 */
	private String bizUserId;

	/**
	 * 电子账簿ID
	 */
	private String balanceAcctId;

	/**
	 * 重置状态（S-成功 F-失败）
	 */
	private String status;
}
