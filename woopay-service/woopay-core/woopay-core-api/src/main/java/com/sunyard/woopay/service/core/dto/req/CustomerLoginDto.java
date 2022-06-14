package com.sunyard.woopay.service.core.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @version 1.0
 * @Description 用户登录信息
 * @Author: lvzhen
 * @Date: 2022/6/13 13:52
 */

@Data
@ApiModel(value = "用户登录信息")
public class CustomerLoginDto{

	@ApiModelProperty(value = "外部订单号")
	private String outOrderId;


	@ApiModelProperty(value = "用户号")
	private String customerId;

	@ApiModelProperty(value = "用户名")
	private String customerName;

	@ApiModelProperty(value = "用户手机号")
	private String phoneNumber;

	@ApiModelProperty(value = "识别号")
	private String unionId;


	@ApiModelProperty(value = "openId")
	private String openId;

	@ApiModelProperty(value = "设备信息")
	private DevcInfo devcInfo;

	@ApiModelProperty(value = "登录信息")
	private LoginInfo loginInfo;

	@Data
	public class DevcInfo{
		/**
		 * IMEI设备识别码
		 */
		@ApiModelProperty(value = "IMEI设备识别码")
		private String imei;

		/**
		 * 用户IP地址
		 */
		@ApiModelProperty(value = "用户IP地址")
		private String ip;

		/**
		 * GPS经度
		 */
		@ApiModelProperty(value = "GPS经度")
		private String gpsLongitude;

		/**
		 * GPS纬度
		 */
		@ApiModelProperty(value = "GPS纬度")
		private String gpsLatitude;

		/**
		 * 设备操作系统
		 */
		@ApiModelProperty(value = "设备操作系统")
		private String deviceType;

		/**
		 * 设备型号
		 */
		@ApiModelProperty(value = "设备型号")
		private String deviceName;

		/**
		 * 网络类型
		 */
		@ApiModelProperty(value = "网络类型")
		private String networkType;

		/**
		 * MAC值
		 */
		@ApiModelProperty(value = "MAC值")
		private String wifiMac;

		/**
		 * SSID号
		 */
		@ApiModelProperty(value = "SSID号")
		private String wifiSsid;

		/**
		 * WIFI名称
		 */
		@ApiModelProperty(value = "WIFI名称")
		private String wifiName;
	}

	@Data
	public class LoginInfo{

		@ApiModelProperty("登录时间 格式: YYYY-MM-DD hh24:mm:ss")
		private String loginTime;
	}
}
