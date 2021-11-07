package com.sunyard.woopay.api.response.route;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;

/**
 * @Description
 * @Author : daoq.c
 * @Date : 2021/7/19 15:58
 * @Version : 1.0
 */
@Data
public class AcctRouteQueryResponse extends WoopayResponseContent {

	/**
	 * 账户路由信息集合
	 */
	private List<AcctRoute> acctRouteList;

	@Data
	public class AcctRoute {

		/**
		 * 业务系统ID
		 */
		private String bizSysId;

		/**
		 * 账户路由ID
		 */
		private String acctRouteId;

		/**
		 * 进件状态
		 */
		private String acctRouteName;
	}


}
