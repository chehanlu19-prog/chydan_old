package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName PrecreateRepayOrderResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 还款订单预创建响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/3 16:56
 * @Version: V1.0
 */
@Data
public class PrecreateRepayOrderResponse extends WoopayResponseContent {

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
