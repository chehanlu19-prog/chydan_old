package com.sunyard.woopay.data.po.order.board;

import lombok.Data;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/5/9 11:27
 */

@Data
public class QueryDataBoardFinancePo {

	private String funderId;
	private String funderName;
	private String financeControlStartDate;
	private String financeControlEndDate;


}
