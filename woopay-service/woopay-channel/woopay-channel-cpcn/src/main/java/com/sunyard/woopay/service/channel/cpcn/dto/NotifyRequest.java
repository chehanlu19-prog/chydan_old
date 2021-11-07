package com.sunyard.woopay.service.channel.cpcn.dto;

import com.thoughtworks.xstream.annotations.XStreamAlias;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/9 11:20
 */
@XStreamAlias("Request")
public class NotifyRequest extends BaseRequest{
    /**
     * 获取交易码
     * @return
     */
    public String getTxCode(){
        return this.getCommonHead().getTxCode();
    }
}
