package com.sunyard.woopay.common.security.token.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author xin.zh
 * @description 缓存token信息
 * @createTime 2021/12/4 14:19
 */
@Data
public class WoopayTokenCache implements Serializable {

    /**
     * 源类型
     */
    private String sourceType;

    /**
     * 源编号
     */
    private String sourceId;

    /**
     * 请求订单号
     */
    private String ordLogId;


    /**
     * token 值
     */
    private String token;

    /**
     * token生成时间  格式DateUtils.STYLE_TRANS_TIME
     */
    private String createTime;

    /**
     * 失效时间  格式DateUtils.STYLE_TRANS_TIME
     */
    private String expireTime;

    /**
     * 有效时间 毫秒数
     */
    private long activeTime;
}
