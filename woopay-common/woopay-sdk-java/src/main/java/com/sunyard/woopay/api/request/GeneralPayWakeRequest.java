package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.GeneralPayWakeResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description 普通支付订单唤醒
 * @Author : diao.w
 * @Date : 2021/1/19 14:20
 * @Version : 1.0
 */
@Data
public class GeneralPayWakeRequest implements WoopayRequestContent<GeneralPayWakeResponse> {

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
     * 场景信息
     */
    private SceneInfo sceneInfoDto;

    /**
     * 订单信息
     */
    private OrderInfo generalOrderInfoDto;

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
     * 付款方信息
     */
    private PayerInfoDto payerInfoDto;

    /**
     * 支付超时时间
     */
    private String overTime;


    @Override
    public String getTxnCode() {
        return "TS0002";
    }

    @Override
    public String getUrl() {
        return "/trade/general/wakeOrder";
    }

    @Override
    public Class<GeneralPayWakeResponse> getResponseClass() {
        return GeneralPayWakeResponse.class;
    }

    @Override
    public void validateParam() {

    }

    @Data
    public static class SceneInfo {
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
    public static class OrderInfo {

        /**
         * 商户订单号
         */
        private String mchOrdId;
		/**
		 * 商户费项
		 */
		private String mchFeeType;
        /**
         * 订单标题
         */
        private String subject;
        /**
         * 商品描述信息
         */
        private String description;
        /**
         * 订单总金额
         */
        private BigDecimal totalAmt;
        /**
         * 收款方用户号
         */
        private String sellerId;
        /**
         * 备注数据
         */
        private String remark;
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
