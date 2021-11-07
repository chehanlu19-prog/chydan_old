package com.sunyard.woopay.service.channel.cpcn.dto.agPayRefQuery2832;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * @author wd
 * @program: woopay
 * @description: 聚合退款查询请求参数
 * @date 2021-07-30 14:40:46
 * @Version 1.0
 */
@Data
@XStreamAlias("Request")
public class AgPayRefQueryRequest extends BaseRequest {
	/**
	 * 报文体
	 */
	@XStreamAlias("Body")
	private AgPayRefQueryReqBody agPayRefQueryReqBody;

	public AgPayRefQueryRequest(AgPayRefQueryReqBody agPayRefQueryReqBody,String url){
		super("2832", url);
		this.agPayRefQueryReqBody = agPayRefQueryReqBody;
	}
}
