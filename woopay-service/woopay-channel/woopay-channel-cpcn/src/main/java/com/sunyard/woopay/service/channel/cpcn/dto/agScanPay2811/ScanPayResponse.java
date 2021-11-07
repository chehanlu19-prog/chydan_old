package com.sunyard.woopay.service.channel.cpcn.dto.agScanPay2811;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 扫码支付响应
 * @date 2021-07-26 17:42:40
 * @Version 1.0
 */
@Data
@XStreamAlias("Response")
public class ScanPayResponse {
	@XStreamAlias("Head")
	private CommonResHead commonResHead;
	@XStreamAlias("Body")
	private ScanPayResBody scanPayResBody;
}
