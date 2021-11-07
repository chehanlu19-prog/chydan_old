package com.sunyard.woopay.service.channel.cpcn.dto.agPayRefNotify2838;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付退款通知响应参数
 * @date 2021-07-30 14:49:13
 * @Version 1.0
 */
@Data
@XStreamAlias("Response")
public class AgPayRefNotiftyResponse {

	@XStreamAlias("Head")
	private CommonResHead commonResHead;
}
