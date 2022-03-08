package com.sunyard.woopay.data.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.data.entity.ReProcessLog;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 对账流程请求参数
 * @date 2022-03-04 16:39:02
 * @Version 1.0
 */
@Data
public class ReProcessReqDto extends ReProcessLog implements Validate {

	/**
	 * 执行开始日期
	 */
    private String reconStartDate;

	/**
	 * 执行结束日期
	 */
	private String reconEndDate;


	@Override
	public void validateParam() {

	}
}
