package com.sunyard.woopay.service.message.dto;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.StringUtils;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wd
 * @program: woopay
 * @description: 短信发送请求参数
 * @date 2022-01-12 10:01:23
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "短信发送请求参数")
public class SmsReqDto implements Validate {
	/**
	 * 系统开户设置登录名
	 */
	private String appid;

	/**
	 * appKey
	 */
	private String appkey;

	/**
	 * 已报备签名ID
	 */
	private String signature_id;

	/**
	 * 数字字符串
	 */
	private String develop_no;

	/**
	 * 短信内容
	 */
	private String content;

	/**
	 * 接收手机号码
	 */
	private String mobile;

	@Override
	public void validateParam() {

		if(StringUtils.isEmpty(appid)){

		}
		if(StringUtils.isEmpty(appkey)){

		}
		if(StringUtils.isEmpty(content)){

		}
		if(StringUtils.isEmpty(mobile)){

		}

	}
}
