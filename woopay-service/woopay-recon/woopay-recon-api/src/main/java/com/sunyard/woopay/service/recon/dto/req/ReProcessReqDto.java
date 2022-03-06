package com.sunyard.woopay.service.recon.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;

/**
 * @author wd
 * @program: woopay
 * @description: 对账流程请求参数
 * @date 2022-03-04 16:39:02
 * @Version 1.0
 */
public class ReProcessReqDto implements Validate {

    private String reconStartDate;

	private String reconEndDate;

	private String processNode;

	private String processResult;

	@Override
	public void validateParam() {

	}
}
