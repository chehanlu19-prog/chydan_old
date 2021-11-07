package com.sunyard.woopay.service.channel.cpcn.dto.agQrPayRef2831;

import com.sunyard.woopay.service.channel.cpcn.dto.CommonResHead;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-07-29 20:31:14
 * @Version 1.0
 */
@Data
@XStreamAlias("Response")
public class QrPayRefResponse {

	@XStreamAlias("Head")
	private CommonResHead commonResHead;
}
