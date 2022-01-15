package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName OrderAdjustResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 订单调整响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: zyf
 * @Date: 2022/01/13
 * @Version: V1.0
 */
@Data
public class OrderAdjustResponse extends WoopayResponseContent {

	/**
	 * 处理结果
	 */
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;
}
