package com.sunyard.woopay.service.channel.cpcn.dto.agPayNotify2818;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合支付结果通知响应参数
 * @date 2021-07-30 14:51:58
 * @Version 1.0
 */
@Data
@XStreamAlias("Response")
public class AgPayNotifyResponse {

	@XStreamAlias("Head")
	private CommonResHead commonResHead;
}
