package com.sunyard.woopay.service.channel.cpcn.dto.jumpPayQuery2102;

import com.sunyard.woopay.service.channel.cpcn.dto.BaseRequest;
import com.thoughtworks.xstream.annotations.XStreamAlias;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 19:21
 */
@XStreamAlias("Request")
public class JumpPayQueryRequest extends BaseRequest {
    /**
     * 报文体
     */
    @XStreamAlias("Body")
    private JumpPayQueryReqBody jumpPayQueryReqBody;

    public JumpPayQueryRequest(JumpPayQueryReqBody jumpPayQueryReqBody,String url){
        super("2102", url);
        this.jumpPayQueryReqBody = jumpPayQueryReqBody;
    }
}
