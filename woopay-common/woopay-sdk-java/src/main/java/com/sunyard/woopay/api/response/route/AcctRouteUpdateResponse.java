package com.sunyard.woopay.api.response.route;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @Description
 * @Author : daoq.c
 * @Date : 2021/7/19 15:58
 * @Version : 1.0
 */
@Data
public class AcctRouteUpdateResponse extends WoopayResponseContent {

	/**
	 * 用户ID
	 */
	private String bizUserId;

	/**
	 * 账户路由ID
	 */
	private String acctRouteId;

	/**
	 * 修改状态（S-成功 F-失败）
	 */
	private String status;

}
