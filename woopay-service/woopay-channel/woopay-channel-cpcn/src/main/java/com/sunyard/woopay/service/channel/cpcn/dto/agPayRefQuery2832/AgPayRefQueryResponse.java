package com.sunyard.woopay.service.channel.cpcn.dto.agPayRefQuery2832;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合退款查询响应参数
 * @date 2021-07-30 14:42:40
 * @Version 1.0
 */
@Data
@XStreamAlias("Response")
public class AgPayRefQueryResponse {
	@XStreamAlias("Head")
	private CommonResHead commonResHead;
	@XStreamAlias("Body")
	private AgPayRefQueryResBody agPayRefQueryResBody;
}
