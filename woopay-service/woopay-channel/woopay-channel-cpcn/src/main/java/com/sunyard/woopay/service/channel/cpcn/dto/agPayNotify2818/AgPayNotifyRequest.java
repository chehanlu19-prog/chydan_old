package com.sunyard.woopay.service.channel.cpcn.dto.agPayNotify2818;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付结果通知请求参数
 * @date 2021-07-30 14:50:47
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class AgPayNotifyRequest  extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private AgPayNotifyReqBody agPayNotifyReqBody;

	public AgPayNotifyRequest(AgPayNotifyReqBody agPayNotifyReqBody,String url){
		super("2818", url);
		this.agPayNotifyReqBody = agPayNotifyReqBody;
	}
}
