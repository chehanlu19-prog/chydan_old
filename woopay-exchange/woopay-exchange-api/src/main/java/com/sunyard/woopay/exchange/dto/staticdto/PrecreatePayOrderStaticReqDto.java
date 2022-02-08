package com.sunyard.woopay.exchange.dto.staticdto;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.dto.DevcInfo;
import com.sunyard.woopay.exchange.dto.MerchantRemarkDto;
import com.sunyard.woopay.exchange.dto.PromotionInfoDto;
import com.sunyard.woopay.exchange.dto.ScenesInfoDto;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Description 静态码订单预创建
 * @Author : hwx
 * @Date : 2022/01/10
 * @Version : 1.0
 */
@Data
@ApiModel(value = "静态码订单预创建请求业务参数")
public class PrecreatePayOrderStaticReqDto implements ApiReqContentDto {

    /**
     * 外部订单号
     */
    @NotNull
    @Pattern(regexp = Regulars.regEx2,message = "外部订单号格式不正确，支持数字，字母，下划线")
    @RangeLength(min = 12, max = 64)
    @ApiModelProperty(value = "外部订单号")
    private String outOrderId;

    /**
     * 业务渠道
     */
    @NotNull
	@RangeValues({"00", "01", "02", "03"})
    @NotContainChinese
    @NotContainSpecialChar
    @RangeLength(min = 2, max = 2)
    @ApiModelProperty(value = "业务渠道")
    private String bizChannel;

    /**
     * 支付场景
     */
    @NotNull
	@RangeValues({"00", "01", "02", "03"})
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
//    @MatchPatternList(regexp = {"", Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    //@RangeLength(min = 8, max = 255)
    @ApiModelProperty(value = "返回地址")
    private String returnUrl;

    /**
     * 中断地址
     */
//    @MatchPatternList(regexp = {"",Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    //@RangeLength(min = 8, max = 255)
    @ApiModelProperty(value = "中断地址")
    private String quitUrl;

    /**
     * 通知地址
     */
    @MatchPatternList(regexp = {"",Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
    //@RangeLength(min = 8, max = 255)
    @ApiModelProperty(value = "通知地址")
    private String notifyUrl;

    /**
     * 支付超时时间
     */
//    @IsInteger(min = 5, max = 1440)
	@Validated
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
    @NotNull
    @Validated
    @ApiModelProperty(value = "订单信息")
    private PrecreateStaticOrderReqOrderInfoDto orderInfo;

    /**
     * 商品信息
     */
//    @NotNull
    @Validated
    @ApiModelProperty(value = "商品信息")
    private List<StaticGoodInfo> goodInfoList;

    /**
     * 商户备用字段
     */
    @Validated
    @ApiModelProperty(value = "商户备用字段")
    private MerchantRemarkDto merchantRemark;

    /**
     * 场景信息
     */
	@NotNull
    @ApiModelProperty(value = "场景信息")
    @Validated
    private ScenesInfoDto scenesInfo;

	/**
	 * 推广信息
	 */
	@ApiModelProperty(value = "推广信息")
	@Validated
	private PromotionInfoDto promotionInfo;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);

		if(bizScenes.equals("00") && (merchantRemark == null || merchantRemark.getCustHstCspInfo() == null || StringUtils.isEmpty(merchantRemark.getCustHstCspInfo().getIsExistHisTrans()))){
			throw new ParamValidateMissException(ParamValidateError.IS_EXIST_HIS_TRANS_NO_ERROR);
		}
		if(bizScenes.equals("00") && (merchantRemark == null || merchantRemark.getMbrInfo() == null || StringUtils.isEmpty(merchantRemark.getMbrInfo().getMbrId()))){
			throw new ParamValidateMissException(ParamValidateError.MBR_ID_NO_ERROR);
		}
		if(StringUtils.isEmpty(customerId)||customerId==null){
			throw new ParamValidateMissException(ParamValidateError.CUSTOMER_NO_ERROR);
		}
		if(returnUrl != null && !returnUrl.equals("") && (returnUrl.length()<8 || returnUrl.length()>255)){
			throw new ParamValidateMissException(ParamValidateError.RETURNURL_ILL_ERROR);
		}
		if(quitUrl != null && !quitUrl.equals("") && (quitUrl.length()<8 || quitUrl.length()>255)){
			throw new ParamValidateMissException(ParamValidateError.QUITURL_ILL_ERROR);
		}
		if(notifyUrl != null && !notifyUrl.equals("") && (notifyUrl.length()<8 || notifyUrl.length()>255)){
			throw new ParamValidateMissException(ParamValidateError.NOTIFYURL_ILL_ERROR);
		}
		if(merchantRemark!=null && merchantRemark.getMbrInfo()!=null && merchantRemark.getMbrInfo().getMbrPhn()!=null && merchantRemark.getMbrInfo().getMbrPhn()!="" && !(RegularUtil.regularEx(Regulars.regEx5,merchantRemark.getMbrInfo().getMbrPhn()))){
			throw new ParamValidateMissException(ParamValidateError.MOBILE_NUMBER_ERROR);
		}
		if(devcInfo==null){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_DEVC_INFO_ERROR);
		}
		if(StringUtils.isEmpty(devcInfo.getIp())||devcInfo.getIp()==null){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_DEVC_INFO_ERROR);
		}
		if(StringUtils.isEmpty(scenesInfo.getStoreId())||scenesInfo.getStoreId()==null){
			throw new ParamValidateMissException(ParamValidateError.STORE_ID_ERROR);
		}
		if(StringUtils.isNotEmpty(devcInfo.getIp())&&RegularUtil.regularEx(Regulars.regEx8,devcInfo.getIp())){
			throw new ParamValidateMissException(ParamValidateError.IP_FORMAT_ERROR);
		}
		//支付超时时间只能是非零整数
		if(StringUtils.isNotEmpty(overTime) && !RegularUtil.regularEx(Regulars.regEx1,overTime)){
			throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_ILL_ERROR);
		}
		if(orderInfo.getSumAmt().split(".").length>0){
			String[] amt=orderInfo.getSumAmt().split(".");
			if(amt[0].length()>12){
				throw new ParamValidateIllegalException(ParamValidateError.AMT_OUT_ERROR);
			}
		}else {
			if(orderInfo.getSumAmt().length()>12){
				throw new ParamValidateIllegalException(ParamValidateError.AMT_OUT_ERROR);
			}
		}
    }

}
