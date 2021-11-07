package com.sunyard.woopay.common.security.token.dto;

import lombok.Data;

/**
 * @Description 用于生成token的用户信息
 * @Author : diao.w
 * @Date : 2021/1/28 16:16
 * @Version : 1.0
 */
@Data
public class TokenUserInfo {

	/**
	 * 用户唯一编号
	 */
	private String userId;

	/**
	 * 系统编号
	 */
	private String bizSysId;

	/**
	 * 登录设备 Ip
	 */
	private String deviceIp;

	/**
	 * token 生成时间
	 */
	private String createTime;

	/**
	 * 超时时间
	 */
	private int activeTime;

	/**
	 * 请求订单流水号
	 */
	private String OrdLogId;

	/**
	 * 应用类型
	 */
	private String appType;

	/**
	 * 终端类型
	 */
	private String terminalType;
}
