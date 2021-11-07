package com.sunyard.woopay.service.channel.dto;

import lombok.Data;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/8 10:23
 */
@Data
public class ToBPayResDto {
	/**
	 * 签名
	 */
	private String signature;
	private String message;
}
