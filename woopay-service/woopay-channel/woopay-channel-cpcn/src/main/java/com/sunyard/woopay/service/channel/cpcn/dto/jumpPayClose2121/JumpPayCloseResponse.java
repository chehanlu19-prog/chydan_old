package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayClose2121;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @description: 跳转支付关单响应
 */
@Data
@XStreamAlias("Response")
public class JumpPayCloseResponse {
	@XStreamAlias("Head")
	private CommonResHead commonResHead;

	@XStreamAlias("Body")
	private JumpPayCloseResBody jumpPayCloseResBody;
}
