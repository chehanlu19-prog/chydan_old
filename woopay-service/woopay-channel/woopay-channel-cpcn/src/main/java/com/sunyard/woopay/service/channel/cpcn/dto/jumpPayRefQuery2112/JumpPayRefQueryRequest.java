package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRefQuery2112;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 跳转支付退款查询请求参数
 * @date 2021-07-30 14:46:44
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class JumpPayRefQueryRequest extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private JumpPayRefQueryReqBody jumpPayRefQueryReqBody;

	public JumpPayRefQueryRequest(JumpPayRefQueryReqBody jumpPayRefQueryReqBody, String url){
		super("2112", url);
		this.jumpPayRefQueryReqBody = jumpPayRefQueryReqBody;
	}
}
