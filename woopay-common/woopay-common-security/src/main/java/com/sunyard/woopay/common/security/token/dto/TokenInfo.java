package com.sunyard.woopay.common.security.token.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description token 详细信息
 * @Author : diao.w
 * @Date : 2021/1/28 16:45
 * @Version : 1.0
 */
@Data
public class TokenInfo implements Serializable {



	/**
	 * 用户号
	 */
	private String userId;

	/**
	 * 系统编号
	 */
	private String bizSysId;

	/**
	 * 请求订单号
	 */
	private String ordLogId;

	/**
	 * token 值
	 */
	private String token;

	/**
	 * token生成时间  格式DateUtils.STYLE_TRANS_TIME
	 */
	private String createTime;

	/**
	 * 失效时间  格式DateUtils.STYLE_TRANS_TIME
	 */
	private String expireTime;

	/**
	 * 有效时间 毫秒数
	 */
	private Integer activeTime;

}
