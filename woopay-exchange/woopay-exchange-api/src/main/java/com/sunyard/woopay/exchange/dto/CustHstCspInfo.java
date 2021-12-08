package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Nemo
 * @description 用户历史消费行为
 * @createTime 2021/12/7 20:00
 */
@Data
@ApiModel("用户历史消费行为")
public class CustHstCspInfo {

    /**
     * 上次消费时间
     */
    @ApiModelProperty(value = "上次消费时间：yyyyMMdd HHmmss")
    private String lastCspTime;

    /**
     * 上次消费方式
     */
    @ApiModelProperty(value = "上次消费方式：1-信用卡 2-储蓄卡 3-支付宝 4-微信 9-其他")
    private String lastCspMode;

    /**
     * 年消费频次
     */
    @ApiModelProperty(value = "用户年内的消费次数")
    private String annCspCnt;
}
