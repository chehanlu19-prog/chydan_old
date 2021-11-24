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
public class ApiBaseRequest {
    /**
     * 统一报文头
     */
    @XStreamAlias("Head")
    private ApiCommonHead apiCommonHead;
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

    public ApiBaseRequest() {
    }

    public ApiBaseRequest(ApiCommonHead apiCommonHead) {
        this.apiCommonHead = apiCommonHead;
    }

    public ApiBaseRequest(String txCode ,String apiCommonHead) {
        this.apiCommonHead = new ApiCommonHead(txCode,apiCommonHead);
        this.version = "2.1";
    }

    public ApiBaseRequest(String txCode,String apiCommonHead, String url) {
        this(txCode,apiCommonHead);
        this.url = url;
    }
}
