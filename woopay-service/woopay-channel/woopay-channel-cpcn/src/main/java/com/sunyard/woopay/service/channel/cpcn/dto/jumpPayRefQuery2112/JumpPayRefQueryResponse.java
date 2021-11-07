package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayRefQuery2112;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @description: 跳转支付退款查询响应
 */
@Data
@XStreamAlias("Response")
public class JumpPayRefQueryResponse {
	@XStreamAlias("Head")
	private CommonResHead commonResHead;

	@XStreamAlias("Body")
	private JumpPayRefQueryResBody jumpPayRefQueryResBody;
}
