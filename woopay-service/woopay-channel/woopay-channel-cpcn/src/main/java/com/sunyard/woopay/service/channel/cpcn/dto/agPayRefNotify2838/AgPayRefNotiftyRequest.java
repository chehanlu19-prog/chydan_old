package com.sunyard.woopay.service.channel.cpcn.dto.agPayRefNotify2838;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付退款通知请求参数
 * @date 2021-07-30 14:46:44
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class AgPayRefNotiftyRequest extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private AgPayRefNotiftyReqBody agPayRefNotiftyReqBody;

	public AgPayRefNotiftyRequest(AgPayRefNotiftyReqBody agPayRefNotiftyReqBody,String url){
		super("2838", url);
		this.agPayRefNotiftyReqBody = agPayRefNotiftyReqBody;
	}
}
