package com.sunyard.woopay.service.channel.cpcn.dto.jumpPay2101;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;

/**
 * @description: 跳转支付请求参数
 */
@XStreamAlias("Request")
public class JumpPayRequest extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private JumpPayReqBody jumpPayReqBody;

	public JumpPayRequest(JumpPayReqBody jumpPayReqBody,String url){
		super("2101", url);
		this.jumpPayReqBody = jumpPayReqBody;
	}

}
