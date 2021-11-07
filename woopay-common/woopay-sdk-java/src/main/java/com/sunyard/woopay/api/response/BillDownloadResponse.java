package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单下载响应参数
 * @date 2021-06-07 11:28:33
 * @Version 1.0
 */
@Data
public class BillDownloadResponse extends WoopayResponseContent {
	/**
	 * 对账单文件数据
	 * 对账单文件数据的字节数组通过BASE64转成加密字符串
	 */
	private String fileData;

	/**
	 * 文件名称
	 */
	private String fileName;

	/**
	 * 加解密工具包
	 */
	private String enTool;

	/**
	 * 解密方法
	 */
	private String deMethod;
}
