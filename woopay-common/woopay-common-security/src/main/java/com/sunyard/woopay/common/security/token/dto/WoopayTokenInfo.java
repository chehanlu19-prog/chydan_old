package com.sunyard.woopay.common.security.token.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 生成token所需的数据
 * @Author : xin.zh
 * @Date : 2021/1/28 16:16
 * @Version : 1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class WoopayTokenInfo extends TokenBaseInfo {


    /**
     * 源类型
     */
    private String sourceType;

    /**
     * 源编号
     */
    private String sourceId;

    /**
     * 请求订单流水号
     */
    private String OrdLogId;

    /**
     * 登录设备信息
     */
    private String deviceInfo;

    /**
     * token 生成时间
     */
    private String createTime;

    public WoopayTokenInfo(String sourceType, String sourceId, String format) {
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.createTime = format;
    }
}
