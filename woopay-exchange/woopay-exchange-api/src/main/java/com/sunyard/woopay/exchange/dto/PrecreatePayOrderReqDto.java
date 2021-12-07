package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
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
    @ApiModelProperty(value = "外部订单号")
    private String outOrderId;

    /**
     * 业务渠道
     */
    @ApiModelProperty(value = "业务渠道")
    private String bizChannel;

    /**
     * 设备信息
     */
    @ApiModelProperty(value = "设备信息")
    private DevcInfo devcInfo;

    /**
     * 支付场景
     */
    @ApiModelProperty(value = "支付场景")
    private String bizScenes;

    /**
     * 返回地址
     */
    @ApiModelProperty(value = "返回地址")
    private String returnUrl;

    /**
     * 中断地址
     */
    @ApiModelProperty(value = "中断地址")
    private String quitUrl;

    /**
     * 通知地址
     */
    @ApiModelProperty(value = "通知地址")
    private String notifyUrl;

    /**
     * 支付超时时间
     */
    @ApiModelProperty(value = "支付超时时间")
    private String overTime;

    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户编号")
    private String customerId;

    /**
     * 订单信息
     */
    @ApiModelProperty(value = "订单信息")
    private PrecreatePayOrderReqOrderInfoDto orderInfo;

    /**
     * 商品信息
     */
    @ApiModelProperty(value = "商品信息")
    private List<GoodInfo> goodInfoList;

    /**
     * 商户备用字段
     */
    @ApiModelProperty(value = "商户备用字段")
    private MerchantRemarkDto merchantRemark;

    /**
     * 场景信息
     */
    @ApiModelProperty(value = "场景信息")
    private ScenesInfoDto scenesInfo;


    @Override
    public void validateParam() {
        //必输性校验
        //外部订单号
        if (StringUtils.isEmpty(outOrderId)) {
            throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_OUT_ORDER_ID_ERROR);
        }
        //业务渠道
        if (StringUtils.isEmpty(bizChannel)) {
            throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_BIZ_CHANNEL_ERROR);
        }
        //支付场景
        if (StringUtils.isEmpty(bizScenes)) {
            throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_BIZ_SENCES_ERROR);
        }
        //订单信息
        if (orderInfo == null) {
            throw new ParamValidateMissException(ParamValidateError.ORDER_INFO_NULL_ERROR);
        }
        //订单标题
        if (StringUtils.isEmpty(orderInfo.getSubject())) {
            throw new ParamValidateMissException(ParamValidateError.ORDER_INFO_SUBJECT_NULL_ERROR);
        }
        //商户编号
        if (StringUtils.isEmpty(orderInfo.getMerchantId())) {
            throw new ParamValidateMissException(ParamValidateError.ORDER_INFO_MERCHANT_ID_NULL_ERROR);
        }
        //禁用分期标识
        if (StringUtils.isEmpty(orderInfo.getDisableStg())) {
            throw new ParamValidateMissException(ParamValidateError.ORDER_INFO_DISABLE_STG_NULL_ERROR);
        }

        //规则校验
        //外部订单号只能是字母数字下划线
        if (!RegularUtil.regularEx(Regulars.regEx2, this.outOrderId) || this.outOrderId.length() > 64) {
            throw new ParamValidateIllegalException(ParamValidateError.OUT_ORDER_ID_ILL_ERROR);
        }
        //网址正则校验
        if (!(RegularUtil.regularEx(Regulars.regEx3, this.returnUrl) ||
                RegularUtil.regularEx(Regulars.regEx12, this.returnUrl) ||
                RegularUtil.regularEx(Regulars.regEx13, this.returnUrl) ||
                RegularUtil.regularEx(Regulars.regEx14, this.returnUrl)) ||
                this.returnUrl.length() > 255) {
            throw new ParamValidateIllegalException(ParamValidateError.RETURNURL_ILL_ERROR);
        }
        if (!(RegularUtil.regularEx(Regulars.regEx3, this.notifyUrl) ||
                RegularUtil.regularEx(Regulars.regEx12, this.notifyUrl) ||
                RegularUtil.regularEx(Regulars.regEx13, this.notifyUrl) ||
                RegularUtil.regularEx(Regulars.regEx14, this.notifyUrl)) ||
                this.notifyUrl.length() > 255) {
            throw new ParamValidateIllegalException(ParamValidateError.NOTIFYURL_ILL_ERROR);
        }
        if (!(RegularUtil.regularEx(Regulars.regEx3, this.quitUrl) ||
                RegularUtil.regularEx(Regulars.regEx12, this.quitUrl) ||
                RegularUtil.regularEx(Regulars.regEx13, this.quitUrl) ||
                RegularUtil.regularEx(Regulars.regEx14, this.quitUrl)) ||
                this.quitUrl.length() > 255) {
            throw new ParamValidateIllegalException(ParamValidateError.QUITURL_ILL_ERROR);
        }
        //支付超时时间只能是非零整数
        if (StringUtils.isNotEmpty(overTime) && !RegularUtil.regularEx(Regulars.regEx1, overTime)) {
            throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_ILL_ERROR);
        }
        //支付超时时间限制
        if ((StringUtils.isNotEmpty(overTime) && !(Integer.parseInt(overTime) >= 5 && Integer.parseInt(overTime) <= 1440))) {
            throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_LENGTH_ILL_ERROR);
        }
        //订单标题长度限制
        if (orderInfo.getSubject().length() > 255) {
            throw new ParamValidateIllegalException(ParamValidateError.SUBJECT_ILL_ERROR);
        }
        //金额规则校验
        if (!RegularUtil.regularEx(Regulars.regEx11, orderInfo.getSumAmt().toString())) {
            throw new ParamValidateIllegalException(ParamValidateError.AMT_ILL_ERROR);
        }
        // 订单总金额
        if (StringUtils.isEmpty(orderInfo.getSumAmt())) {
            throw new ParamValidateIllegalException(ParamValidateError.AMT_LESS_ZERO_ERROR);
        }
        // 订单
        if (new BigDecimal(orderInfo.getSumAmt()).compareTo(BigDecimal.ZERO) <= 0) {
            // TODO 补充校验
        }
    }

}
