package com.sunyard.woopay.service.channel.cpcn.dto;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;
import com.thoughtworks.xstream.annotations.XStreamOmitField;
import lombok.Data;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 19:15
 */
@Data
public class BaseRequest {
    /**
     * 统一报文头
     */
    @XStreamAlias("Head")
    private CommonHead commonHead;
    /**
     * 版本
     */
    @XStreamAsAttribute
    private String version;

    /**
     * 发送地址
     */
    @XStreamOmitField
    private String url;

    public BaseRequest() {
    }

    public BaseRequest(CommonHead commonHead) {
        this.commonHead = commonHead;
    }

    public BaseRequest(String txCode) {
        this.commonHead = new CommonHead(txCode);
        this.version = "2.1";
    }

    public BaseRequest(String txCode, String url) {
        this(txCode);
        this.url = url;
    }
}
