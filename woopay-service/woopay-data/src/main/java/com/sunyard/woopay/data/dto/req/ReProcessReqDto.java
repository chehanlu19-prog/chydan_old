package com.sunyard.woopay.data.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 对账流程请求参数
 * @date 2022-03-04 16:39:02
 * @Version 1.0
 */
@Data
public class ReProcessReqDto implements Validate {

	/**
	 * 执行开始日期
	 */
    private String reconStartDate;

	/**
	 * 执行结束日期
	 */
	private String reconEndDate;

	/**
	 * 节点进度
	 */
	private String processNode;

	/**
	 * 节点状态
	 */
	private String processStatus;

	@Override
	public void validateParam() {

	}
}
