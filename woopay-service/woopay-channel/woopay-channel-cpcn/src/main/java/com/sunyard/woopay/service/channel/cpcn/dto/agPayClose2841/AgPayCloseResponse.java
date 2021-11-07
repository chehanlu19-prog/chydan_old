package com.sunyard.woopay.service.channel.cpcn.dto.agPayClose2841;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付支付订单关闭响应参数
 * @date 2021-07-30 14:53:57
 * @Version 1.0
 */
@Data
@XStreamAlias("Response")
public class AgPayCloseResponse {

	@XStreamAlias("Head")
	private CommonResHead commonResHead;
	@XStreamAlias("Body")
	private AgPayCloseResBody agPayCloseResBody;
}
