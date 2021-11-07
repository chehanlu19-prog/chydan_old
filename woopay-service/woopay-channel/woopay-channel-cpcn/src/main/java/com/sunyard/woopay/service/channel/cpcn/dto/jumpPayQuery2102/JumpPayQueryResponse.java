package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayQuery2102;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @description: 跳转支付查询响应
 */
@Data
@XStreamAlias("Response")
public class JumpPayQueryResponse {
	@XStreamAlias("Head")
	private CommonResHead commonResHead;
	@XStreamAlias("Body")
	private JumpPayQueryResBody jumpPayQueryResBody;
}
