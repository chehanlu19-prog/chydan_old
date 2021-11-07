package com.sunyard.woopay.service.channel.cpcn.dto.agScanPay2811;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 扫码支付请求参数
 * @date 2021-07-26 16:24:28
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class ScanPayRequest extends BaseRequest {

	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private ScanPayReqBody scanPayBody;

	public ScanPayRequest(ScanPayReqBody scanPayBody,String url){
		super("2811", url);
		this.scanPayBody = scanPayBody;
	}

}
