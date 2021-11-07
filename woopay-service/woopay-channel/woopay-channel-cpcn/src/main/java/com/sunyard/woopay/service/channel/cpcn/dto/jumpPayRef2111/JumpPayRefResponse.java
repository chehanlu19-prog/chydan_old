package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRef2111;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @description: 跳转支付退款响应
 */
@Data
@XStreamAlias("Response")
public class JumpPayRefResponse {
	@XStreamAlias("Head")
	private CommonResHead commonResHead;
}
