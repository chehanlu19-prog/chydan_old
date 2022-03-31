package com.sunyard.woopay.service.order.dto.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 方法返回信息
 *
 * @Author: lvzhen
 * @Date: 2022/3/29 15:27
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultInfoDto {

	private boolean resultCode;
	private String errno;
	private String resultMsg;
	private Object infoMsg;
}
