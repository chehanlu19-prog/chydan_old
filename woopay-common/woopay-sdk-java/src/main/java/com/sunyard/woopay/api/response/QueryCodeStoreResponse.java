package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName: PrecreatePayOrderResponse
 * @PackageName: com.sunyard.woopay.api.response
 * @Deescription: 二维码响应业务参数
 * @Author: hwx
 ** @Date: 2022/01/10
 ** @Version: V1.0
 **/
@Data
public class QueryCodeStoreResponse extends WoopayResponseContent {

	/**
	 * 处理结果
	 */
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;

}
