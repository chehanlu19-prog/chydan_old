package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName: PrecreatePayOrderResponse
 * @PackageName: com.sunyard.woopay.api.response
 * @Deescription: 支付订单预创建响应业务参数
 * @Author: zhix.huang
 * @Date: 2021/12/1 20:51
 * @Version: V1.0
 **/
@Data
public class PrecreatePayOrderResponse extends WoopayResponseContent {

	/**
	 * 处理结果
	 */
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;

	/**
	 * woopay的appId
	 */
	private String appId;

	/**
	 * 收银台地址
	 */
	private String url;
}
