package com.sunyard.woopay.service.channel.cpcn.dto.jumpPay2101;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @description: 跳转支付响应
 */
@Data
@XStreamAlias("Response")
public class JumpPayResponse {
	@XStreamAlias("Head")
	private CommonResHead commonResHead;
	@XStreamAlias("Body")
	private JumpPayResBody jumpPayResBody;
}
