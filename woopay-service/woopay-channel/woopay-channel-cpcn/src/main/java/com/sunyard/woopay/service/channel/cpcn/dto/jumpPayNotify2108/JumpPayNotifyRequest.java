package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayNotify2108;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 跳转支付状态变更请求参数
 * @date 2021-07-30 14:46:44
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class JumpPayNotifyRequest extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private JumpPayNotiftyReqBody jumpPayNotiftyReqBody;

	public JumpPayNotifyRequest(JumpPayNotiftyReqBody jumpPayNotiftyReqBody, String url){
		super("2108", url);
		this.jumpPayNotiftyReqBody = jumpPayNotiftyReqBody;
	}
}
