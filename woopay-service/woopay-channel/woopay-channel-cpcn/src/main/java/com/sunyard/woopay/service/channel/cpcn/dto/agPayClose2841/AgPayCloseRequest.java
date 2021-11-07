package com.sunyard.woopay.service.channel.cpcn.dto.agPayClose2841;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付支付订单关闭请求参数
 * @date 2021-07-30 14:52:50
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class AgPayCloseRequest  extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private AgPayCloseReqBody agPayCloseReqBody;

	public AgPayCloseRequest(AgPayCloseReqBody agPayCloseReqBody,String url){
		super("2841", url);
		this.agPayCloseReqBody = agPayCloseReqBody;
	}
}
