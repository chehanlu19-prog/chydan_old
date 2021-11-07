package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayNotify2108;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @description: 跳转支付状态变更响应
 */
@Data
@XStreamAlias("Response")
public class JumpPayNotifyResponse {
	@XStreamAlias("Head")
	private CommonResHead commonResHead;
}
