package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.MergePayWakeResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author wd
 * @program: woopay
 * @description: 合单支付订单唤醒请求参数
 * @date 2021-03-31 16:33:08
 * @Version 1.0
 */
@Data
public class MergePayWakeRequest implements WoopayRequestContent<MergePayWakeResponse> {

	/**
	 * 请求订单号
	 */
	private String reqOrdId;

	/**
	 * 系统费项
	 */
	private String bizFeeType;

	/**
	 * 平台名称
	 * 生产环境：按照现实情况传，非必传
	 * 测试环境必传：（30=手机网银 ，31=微信 ，32=支付宝 ，33=银联，34=Apple Pay，35=Android Pay)
	 * 例如：支付宝支付，则传 32
	 */
	private String platName;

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
	 * 场景信息
	 */
	private SceneInfoDto sceneInfoDto;

	/**
	 * 合单支付订单信息
	 */
	private MergeOrderInfoDto orderInfo;

	/**
	 * 付款方信息
	 */
	private PayerInfoDto payerInfoDto;

	/**
	 * 支付超时时间
	 */
	private String overTime;

	@Override
	public String getTxnCode() {
		return "TS0004";
	}

	@Override
	public String getUrl() {
		return "/trade/merge/wakeOrder";
	}

	@Override
	public Class<MergePayWakeResponse> getResponseClass() {
		return MergePayWakeResponse.class;
	}

	@Override
	public void validateParam() {

	}

	@Data
	public static class SceneInfoDto {
		/**
		 * 业务类型 ONLINE-线上支付
		 */
		private String bizType;

		/**
		 * 终端类型
		 * PC-电脑
		 * MP-手机
		 * PAD-平板电脑
		 */
		private String terminalType;

		/**
		 * 应用类型
		 * 01-APP
		 * 02-公众号
		 * 03-小程序
		 * 04-生活号
		 * 05-网页
		 */
		private String appType;

		/**
		 * 结算类型
		 * D-担保交易(默认)
		 * C-即时到账
		 */
		private String settleType;

		/**
		 * 终端IP
		 */
		private String terninalIp;
	}

	@Data
	public static class MergeOrderInfoDto {

		/**
		 * 订单标题
		 */
		private String subject;

		/**
		 * 平台名称
		 * 生产环境：按照现实情况传，非必传
		 * 测试环境必传：（30=手机网银 ，31=微信 ，32=支付宝 ，33=银联，34=Apple Pay，35=Android Pay)
		 * 例如：支付宝支付，则传 32
		 */
		private String platName;

		/**
		 * 订单总金额
		 */
		private BigDecimal totalAmt;

		/**
		 * 合单支付商户订单信息数组
		 */
		private List<SubOrderInfoDto> subOrders;

		@Data
		public static class SubOrderInfoDto{
			/**
			 * 收款方用户号
			 */
			private String sellerId;
			/**
			 * 子单请求单号
			 */
			private String mchOrdId;
			/**
			 * 商户费项
			 */
			private String mchFeeType;
			/**
			 * 子单金额
			 */
			private BigDecimal ordAmt;
			/**
			 * 商品描述信息
			 */
			private String description;
			/**
			 * 备注数据
			 */
			private String remark;

		}
	}

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class PayerInfoDto {
		/**
		 * 付款方用户号
		 */
		private String payerId;
	}




}







