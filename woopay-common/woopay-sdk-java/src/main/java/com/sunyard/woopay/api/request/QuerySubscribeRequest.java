package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QuerySubscribeResponse;
import com.sunyard.woopay.api.response.SubscribeResponse;
import lombok.Data;

import java.util.List;


/**
 * @description:订阅通知
 * @author: ali.lv
 * @create: 2022/1/7 2:55 下午
 **/
@Data
public class QuerySubscribeRequest implements WoopayRequestContent<QuerySubscribeResponse> {

	/**
	 * 用户编号
	 */
	private String customerId;

	private String appId;

	@Override
	public String getTxnCode() {
		return "1202";
	}

	@Override
	public String getUrl() {
		return "/exchange/wechat/subscribe/queryByUser";
	}

	@Override
	public Class<QuerySubscribeResponse> getResponseClass() {
		return QuerySubscribeResponse.class;
	}

	@Override
	public void validateParam() {
		//必输性校验
	}
}
