package com.sunyard.woopay.service.channel.cpcn.dto.agPayQuery2820;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 支付查询请求参数
 * @date 2021-07-29 19:52:47
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class PayQueryRequest extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private PayQueryReqBody payQueryReqBody;

	public PayQueryRequest(PayQueryReqBody payQueryReqBody,String url){
		super("2820", url);
		this.payQueryReqBody = payQueryReqBody;
	}
}
