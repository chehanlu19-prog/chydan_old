package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayClose2121;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 跳转支付关单请求参数
 * @date 2021-07-30 14:46:44
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class JumpPayCloseRequest extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private JumpPayCloseReqBody jumpPayCloseReqBody;

	public JumpPayCloseRequest(JumpPayCloseReqBody jumpPayCloseReqBody, String url){
		super("2121", url);
		this.jumpPayCloseReqBody = jumpPayCloseReqBody;
	}
}
