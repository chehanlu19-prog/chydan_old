package com.sunyard.woopay.service.message.dto;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wd
 * @program: woopay
 * @description: 短信响应结果信息
 * @date 2022-01-12 10:11:06
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "短信响应结果信息")
public class SmsDataDto {
	private String task_no;

	private String status_message;

	private String message_info;

	private String mobile;

	private String send_time;
}
