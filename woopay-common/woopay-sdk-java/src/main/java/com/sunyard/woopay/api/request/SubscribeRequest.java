package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.SubscribeResponse;
import lombok.Data;

import java.util.List;


/**
 * @description:订阅通知
 * @author: ali.lv
 * @create: 2022/1/7 2:55 下午
 **/
@Data
public class SubscribeRequest implements WoopayRequestContent<SubscribeResponse> {

	private List<SubscribeList> subscribeList;

	@Data
	public static class SubscribeList {
		/**
		 * 订阅类型
		 */
		private String subscribeType;

		/**
		 * 用户编号
		 */
		private String customerId;

		private String appId;

		/**
		 * 小程序唯一凭证密钥，即 AppSecret，获取方式同appid
		 */
		private String secret;

		private String openId;

		/**
		 * 所需下发的订阅模板id
		 */
		private String templateId;

		/**
		 * 操作类型
		 */
		private String operationType;
	}
	@Override
	public String getTxnCode() {
		return "2016";
	}

	@Override
	public String getUrl() {
		return "/exchange/subscribe";
	}

	@Override
	public Class<SubscribeResponse> getResponseClass() {
		return SubscribeResponse.class;
	}

	@Override
	public void validateParam() {
		//必输性校验
	}
}
