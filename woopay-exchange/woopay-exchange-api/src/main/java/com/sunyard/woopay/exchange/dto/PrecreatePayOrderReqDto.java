package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 支付订单预创建
 * @Author : zyf
 * @Date : 2021/11/22 10:51
 * @Version : 1.0
 */
@Data
@ApiModel(value = "支付订单预创建请求业务参数")
public class PrecreatePayOrderReqDto implements ApiReqContentDto {

    /**
     * 外部订单号
     */
    @NotNull
    @Pattern(regexp = Regulars.regEx2)
    @RangeLength(min = 12, max = 64)
    @ApiModelProperty(value = "外部订单号")
    private String outOrderId;

    /**
     * 业务渠道
     */
    @NotNull
    @NotContainChinese
    @NotContainSpecialChar
    @RangeLength(min = 2, max = 2)
    @ApiModelProperty(value = "业务渠道")
    private String bizChannel;

    /**
     * 支付场景
     */
    @NotNull
    @NotContainChinese
    @NotContainSpecialChar
    @RangeLength(min = 2, max = 2)
    @ApiModelProperty(value = "支付场景")
    private String bizScenes;

    /**
     * 设备信息
     */
    @Validated
    @ApiModelProperty(value = "设备信息")
    private DevcInfo devcInfo;

    /**
     * 返回地址
     */
    @MatchPatternList(regexp = {Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    @RangeLength(min = 8, max = 255)
    @ApiModelProperty(value = "返回地址")
    private String returnUrl;

    /**
     * 中断地址
     */
    @MatchPatternList(regexp = {Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    @RangeLength(min = 8, max = 255)
    @ApiModelProperty(value = "中断地址")
    private String quitUrl;

    /**
     * 通知地址
     */
    @MatchPatternList(regexp = {Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    @RangeLength(min = 8, max = 255)
    @ApiModelProperty(value = "通知地址")
    private String notifyUrl;

    /**
     * 支付超时时间
     */
    @IsInteger(min = 5, max = 1440)
    @ApiModelProperty(value = "支付超时时间")
    private String overTime;

    /**
     * 客户编号
     */
    @MaxLength(64)
    @ApiModelProperty(value = "客户编号")
    private String customerId;

    /**
     * 订单信息
     */
//    @NotNull
//    @Validated
    @ApiModelProperty(value = "订单信息")
    private PrecreatePayOrderReqOrderInfoDto orderInfo;

    /**
     * 商品信息
     */
    @NotNull
    @Validated
    @ApiModelProperty(value = "商品信息")
    private List<GoodInfo> goodInfoList;

    /**
     * 商户备用字段
     */
    @NotNull
    @Validated
    @ApiModelProperty(value = "商户备用字段")
    private MerchantRemarkDto merchantRemark;

    /**
     * 场景信息
     */
    @ApiModelProperty(value = "场景信息")
    @Validated
    private ScenesInfoDto scenesInfo;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }

}
