package com.sunyard.woopay.api.response.into;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @Description 修改电子账簿交易授权码响应体
 * @Author : daoq.c
 * @Date : 2021/1/19 15:58
 * @Version : 1.0
 */
@Data
public class UpdateBalancePwdResponse extends WoopayResponseContent {

	/**
	 * 用户ID
	 */
	private String bizUserId;

	/**
	 * 电子账簿ID
	 */
	private String balanceAcctId;

	/**
	 * 修改状态（S-成功 F-失败）
	 */
	private String status;
}
