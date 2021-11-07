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
public class CusApplicationsResponse extends WoopayResponseContent {

	/**
	 * 请求进件流水号
	 */
	private String reqApplyId;

	/**
	 * 平台进件流水号
	 */
	private String applyId;

	/**
	 * 进件状态
	 */
	private String applyStatus;
}
