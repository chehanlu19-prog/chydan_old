package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;

/**
 * @ClassName PrecreateRepayOrderResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 还款订单预创建响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/3 16:56
 * @Version: V1.0
 */
@Data
public class PrecreateRepayOrderResponse extends WoopayResponseContent {

	/**
	 * 处理结果
	 */
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;

	/**
	 * 订单编号
	 */
	private String orderId;

	/**
	 * 外部订单编号
	 */
	private String outOrderId;

	/**
	 * 支付方式列表
	 */
	List<CorePayMethInfo> payMethList;

	@Data
	public static class CorePayMethInfo{
		/**
		 * 支付方式编号
		 */
		private String payMethId;
		/**
		 * 支付方式名称
		 */
		private String payMethName;
	}
}
