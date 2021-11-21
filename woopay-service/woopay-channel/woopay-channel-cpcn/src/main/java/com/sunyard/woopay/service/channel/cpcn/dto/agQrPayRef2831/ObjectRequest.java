package com.sunyard.woopay.service.channel.cpcn.dto.agQrPayRef2831;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 二维码支付退款请求参数
 * @date 2021-07-29 20:29:50
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class ObjectRequest extends BaseRequest {
	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private Object qrPayRefQeqBody;

	public ObjectRequest(Object qrPayRefQeqBody, String url){
		super("4600", url);
		this.qrPayRefQeqBody = qrPayRefQeqBody;
	}
}
