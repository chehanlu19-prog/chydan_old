package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;

/**
 * @ClassName QueryPayOrderResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 支付订单查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:26
 * @Version: V1.0
 */
@Data
public class QueryPayOrderResponse extends WoopayResponseContent {
	/**
	 * 外部订单号
	 */
	private String outOrderId;

	/**
	 * 平台订单号
	 */
	private String orderId;

	/**
	 * 业务渠道
	 */
	private String bizChannel;

	/**
	 * 支付类型
	 */
	private String bizType;

	/**
	 * 业务场景
	 */
	private String bizScenes;

	/**
	 * ip及其他设备信息
	 */
	private String devcInfo;

	/**
	 * 返回地址
	 */
	private String returnUrl;

	/**
	 * 中断地址
	 */
	private String quitUrl;

	/**
	 * 通知地址
	 */
	private String notifyUrl;

	/**
	 * 客户信息
	 */
	private CustomerInfoDto customerInfoDto;

	/**
	 * 订单信息
	 */
	private QueryPayOrderRespOrderInfoDto orderInfoDto;

	/**
	 * 商品信息
	 */
	private String goodInfoList;

	/**
	 * 商户备用字段
	 */
	private String merchantRemark;

	/**
	 * 借据号
	 */
	private String iouId;

	/**
	 * 场景信息
	 */
	private ScenesInfoDto scenesInfoDto;

	/**
	 * 分期信息
	 */
	private List<StageInfoDto> stageInfoDtos;

	@Data
	public static class StageInfoDto {

		/**
		 * 期数
		 */
		private String stagePhase;

		/**
		 * 计划还款金额
		 */
		private String planRepayAmt;

		/**
		 * 计划还款日期
		 */
		private String planRepayDate;
	}

	@Data
	public static class CustomerInfoDto{
		/**
		 * 客户编号
		 */
		private String customerId;

		/**
		 * 客户名称
		 */
		private String customerName;
	}
	@Data
	public static class QueryPayOrderRespOrderInfoDto{
		/**
		 * 订单标题
		 */
		private String subject;

		/**
		 * 订单总金额
		 */
		private String sumAmt;

		/**
		 * 订单应付金额
		 */
		private String orderPayAmt;

		/**
		 * 收款账簿号
		 */
		private String inAcctNo;

		/**
		 * 商户编号
		 */
		private String merchantId;

		/**
		 * 商户名称
		 */
		private String merchantName;

		/**
		 * 禁用分期标识
		 */
		private String disableStg;
	}
	@Data
	public static class ScenesInfoDto {
		/**
		 * 门店编号
		 */
		private String storeId;

		/**
		 * 门店名称
		 */
		private String storeName;
	}
}
