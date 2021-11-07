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
public class ApplicationsQueryResponse extends WoopayResponseContent {

	/**
	 * 平台返回进件申请编号
	 */
	private String applyId;

	/**
	 * 请求进件申请编号
	 */
	private String reqApplyId;

	/**
	 * 进件状态
	 */
	private String applyStatus;

	/**
	 * 审核失败参数
	 */
	private String failParam;

	/**
	 * 审核失败驳回原因
	 */
	private String failReason;

	/**
	 * 账户验证信息
	 */
	private String acctValidation;
}
