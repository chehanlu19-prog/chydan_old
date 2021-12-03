package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName DownloadBillResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 对账单下载响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 20:12
 * @Version: V1.0
 */
@Data
public class DownloadBillResponse extends WoopayResponseContent {

	/**
	 * 对账单文件名
	 */
	private String fileName;
	/**
	 * 对账数据
	 */
	private String fileData;
}
