package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @version 1.0
 * @Description
 * @Author: lvzhen
 * @Date: 2022/6/14 20:23
 */
@Data
public class CustomerLoginResponse extends WoopayResponseContent {

	/**
	 * 处理结果
	 */
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;
}
