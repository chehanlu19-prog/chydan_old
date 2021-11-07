package com.sunyard.woopay.api.response.into;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 15:58
 * @Version : 1.0
 */
@Data
public class SmsCodesResponse extends WoopayResponseContent {

	/**
	 * 手机号码
	 */
	private String mobileNumber;

	/**
	 * 获取状态（S-成功 F-失败）
	 */
	private String status;
}
