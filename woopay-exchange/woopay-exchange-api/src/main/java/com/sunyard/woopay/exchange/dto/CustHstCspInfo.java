package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.IsDate;
import com.sunyard.woopay.common.core.annotation.IsInteger;
import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeValues;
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
     * 是否存在历史消费
     */
    @NotNull
    @RangeValues({"0", "1"})
    @ApiModelProperty(value = "是否存在历史消费:0-不存在 1-存在")
    private String isExistHisTrans;

    /**
     * 上次消费时间
     */
    @IsDate(format = "yyyyMMdd HHmmss")
    @ApiModelProperty(value = "上次消费时间：yyyyMMdd HHmmss")
    private String lastCspTime;

    /**
     * 上次消费方式
     */
    @RangeValues({"1", "2", "3", "4", "9"})
    @ApiModelProperty(value = "上次消费方式：1-信用卡 2-储蓄卡 3-支付宝 4-微信 9-其他")
    private String lastCspMode;

    /**
     * 年消费频次
     */
    @IsInteger
    @ApiModelProperty(value = "用户年内的消费次数")
    private String annCspCnt;
}
