package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.IsDate;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.NotContainChinese;
import com.sunyard.woopay.common.core.annotation.NotContainSpecialChar;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Nemo
 * @description 会员信息
 * @createTime 2021/12/7 20:02
 */
@Data
@ApiModel("会员信息")
public class MbrInfo {

    /**
     * 会员编号
     */
    @MaxLength(64)
    @NotContainChinese
    @NotContainSpecialChar
    @ApiModelProperty("会员编号")
    private String mbrId;

    /**
     * 会员手机号
     */
    @MaxLength(32)
    //@Pattern(regexp = Regulars.regEx5)
    @ApiModelProperty("会员手机号")
    private String mbrPhn;

    /**
     * 会员注册时间
     */
    @IsDate(format = "yyyyMMdd HHmmss")
    @ApiModelProperty(value = "会员注册时间：yyyyMMdd HHmmss")
    private String mbrRegTime;

    /**
     * 会员最后活跃时间
     */
    @IsDate(format = "yyyyMMdd HHmmss")
    @ApiModelProperty(value = "会员最后活跃时间：yyyyMMdd HHmmss")
    private String mbrLastActTime;
}
