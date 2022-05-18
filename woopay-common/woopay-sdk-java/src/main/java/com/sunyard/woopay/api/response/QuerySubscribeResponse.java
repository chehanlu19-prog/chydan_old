package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 15:58
 * @Version : 1.0
 */
@Data
public class QuerySubscribeResponse extends WoopayResponseContent {

	/**
	 * 处理结果
	 */
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;

	/**
	 * 订阅通知列表
	 */
	private List<SubscribeList> subscribeList;

	@Data
	public static class SubscribeList{
		/**
		 * 订阅类型 1-小程序  2-公众号
		 */
		private String subscribeType;

		/**
		 * 通知模板ID
		 */
		private String templateId;

		/**
		 * 订阅状态 1-订阅 2-取消订阅
		 */
		private String subscribeStatus;
	}

}
