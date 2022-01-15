package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName: PrecreatePayOrderResponse
 * @PackageName: com.sunyard.woopay.api.response
 * @Deescription: 静态码订单预创建响应业务参数
 * @Author: hwx
 * @Date: 2022/01/10
 * @Version: V1.0
 **/
@Data
public class PrecreateStaticPayOrderResponse extends WoopayResponseContent {

	/**
	 * 处理结果
	 */
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;

	/**
	 * 返回数据
	 */
	private String data;

}
