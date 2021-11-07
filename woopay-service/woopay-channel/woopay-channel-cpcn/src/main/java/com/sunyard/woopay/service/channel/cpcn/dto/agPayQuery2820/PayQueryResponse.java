package com.sunyard.woopay.service.channel.cpcn.dto.agPayQuery2820;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 支付查询响应结果
 * @date 2021-07-29 19:59:23
 * @Version 1.0
 */
@Data
@XStreamAlias("Response")
public class PayQueryResponse {

	@XStreamAlias("Head")
	private CommonResHead commonResHead;
	@XStreamAlias("Body")
	private PayQueryResBody payQueryResBody;
}
