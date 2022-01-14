package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @Description 通道订单创建
 * @Author : zyf
 * @Date : 2021/11/26 16:27
 * @Version : 1.0
 */
@Data
public class GalleryOrderRepayResponse extends WoopayResponseContent {

	/**
	 * 处理结果
	 */
	private String result;
	/**
	 * 结果描述
	 */
	private String resultMsg;
	/**
	 * 支付指令串
	 */
	private String prepayId;

}
