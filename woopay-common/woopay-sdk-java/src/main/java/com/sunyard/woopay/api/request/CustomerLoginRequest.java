package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.CustomerLoginResponse;
import lombok.Data;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/6/14 20:23
 */
@Data
public class CustomerLoginRequest implements WoopayRequestContent<CustomerLoginResponse> {


	private String outOrderId;


	private String customerId;


	private String customerName;

	private String phoneNumber;

	private String unionId;

	private String openId;

	private DevcInfo devcInfo;


	private LoginInfo loginInfo;

	@Override
	public String getTxnCode() {
		return "2014";
	}

	@Override
	public String getUrl() {
		return "/exchange/core/customer/login";
	}

	@Override
	public Class<CustomerLoginResponse> getResponseClass() {
		return CustomerLoginResponse.class;
	}

	@Data
	public static class DevcInfo {

		/**
		 * IMEI设备识别码
		 */
		private String imei;

		/**
		 * 用户IP地址
		 */
		private String ip;

		/**
		 * GPS经度
		 */

		private String gpsLongitude;

		/**
		 * GPS纬度
		 */

		private String gpsLatitude;

		/**
		 * 设备操作系统
		 */

		private String deviceType;

		/**
		 * 设备型号
		 */

		private String deviceName;

		/**
		 * 网络类型
		 */

		private String networkType;

		/**
		 * MAC值
		 */

		private String wifiMac;

		/**
		 * SSID号
		 */

		private String wifiSsid;

		/**
		 * WIFI名称
		 */

		private String wifiName;

	}

	@Data
	public static class LoginInfo {
		private String loginTime;
	}


}
