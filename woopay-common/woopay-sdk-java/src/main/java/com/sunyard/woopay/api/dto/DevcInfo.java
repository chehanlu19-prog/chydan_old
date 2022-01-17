package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @author Nemo
 * @description 设备信息
 * @createTime 2021/12/7 20:16
 */
@Data
public class DevcInfo {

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

	/**
	 * 登录时间 格式: YYYY-MM-DD hh24:mm:ss
	 */
	private String loginTime;

	/**
	 * 当日密码错误次数
	 */
	private String passwordErrorNum;

	/**
	 * 当日验证码错误次数
	 */
	private String msgErrorNum;

	/**
	 * 当日验证码超时次数
	 */
	private String msgTimeoutNum;

	/**
	 * 当月因密码输入错误当日无法申请次数
	 */
	private String passwordMonthErrorNum;

	/**
	 * 当月因验证码输入错误当日无法申请次数
	 */
	private String msgMonthErrorNum;

	/**
	 * 当月因验证码超时当日无法申请次数
	 */
	private String msgMonthTimeoutNum;
}
