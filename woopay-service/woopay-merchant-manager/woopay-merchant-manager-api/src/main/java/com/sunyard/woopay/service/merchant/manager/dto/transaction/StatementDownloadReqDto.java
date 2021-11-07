package com.sunyard.woopay.service.merchant.manager.dto.transaction;

import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单下载请求参数
 * @date 2021-05-06 10:54:39
 * @Version 1.0
 */
@Data
public class StatementDownloadReqDto {

	/**
	 * 账单日期 YYYYMMDD
	 */
	private String billDate;

}
