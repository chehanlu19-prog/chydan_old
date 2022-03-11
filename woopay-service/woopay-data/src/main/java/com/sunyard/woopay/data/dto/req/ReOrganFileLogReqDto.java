package com.sunyard.woopay.data.dto.req;

import com.sunyard.woopay.data.entity.ReOrganBillFileLog;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 机构对账单查询请求参数
 * @date 2022-03-06 10:45:00
 * @Version 1.0
 */
@Data
public class ReOrganFileLogReqDto extends ReOrganBillFileLog {

	/**
	 * 账单开始日期
	 */
	private String billStartDate;

	/**
	 * 账单结束日期
	 */
	private String billEndDate;
}
