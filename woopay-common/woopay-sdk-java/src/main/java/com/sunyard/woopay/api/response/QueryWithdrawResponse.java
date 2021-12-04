package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @ClassName QueryWithdrawResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 提现查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 20:08
 * @Version: V1.0
 */
@Data
public class QueryWithdrawResponse extends WoopayResponseContent {

	/**
	 * 外部提现订单号
	 */
	private String outWithdrawId;

	/**
	 * 提现订单号
	 */
	private String withdrawId;

	/**
	 * 提现金额
	 */
	private BigDecimal amt;

	/**
	 * 交易状态
	 */
	private String status;

	/**
	 * 提现订单创建时间
	 */
	private LocalDateTime createdTime;
}
