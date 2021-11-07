package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description 普通支付订单
 * @Author : diao.w
 * @Date : 2021/1/19 14:20
 * @Version : 1.0
 */
@Data
@ApiModel(value = "普通支付请求业务参数")
public class GeneralOrderReqDto implements ApiReqContentDto {

	/**
	 * 请求订单号
	 */
	@ApiModelProperty(value="请求订单号")
	private String reqOrdId;

	/**
	 * 系统费项
	 */
	@ApiModelProperty(value="系统费项")
	private String bizFeeType;

	/**
	 * 平台名称
	 */
	@ApiModelProperty(value="平台名称")
	private String platName;

	/**
	 * 场景信息
	 */
	@ApiModelProperty(value="场景信息")
	private SceneInfoDto sceneInfoDto;

	/**
	 * 订单信息
	 */
	@ApiModelProperty(value="订单信息")
	private GeneralOrderInfoDto generalOrderInfoDto;

	/**
	 * 返回地址
	 */
	@ApiModelProperty(value="返回地址")
	private String returnUrl;

	/**
	 * 中断地址
	 */
	@ApiModelProperty(value="中断地址")
	private String quitUrl;

	/**
	 * 通知地址
	 */
	@ApiModelProperty(value="通知地址")
	private String notifyUrl;

	/**
	 * 付款方信息
	 */
	@ApiModelProperty(value="付款方信息")
	private PayerInfoDto payerInfoDto;

	/**
	 * 支付超时时间
	 */
	@ApiModelProperty(value="支付超时时间")
	private String overTime;


	@Override
	public void validateParam() {

        //必输性（非空校验）
		if(StringUtils.isEmpty(reqOrdId)){//请求订单号
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_REQ_ORD_ID_ERROR);
		}
		if(StringUtils.isEmpty(returnUrl)){//返回地址
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_RETURN_URL_ERROR);
		}
		if(sceneInfoDto == null){
			throw new ParamValidateMissException(ParamValidateError.SCENE_INFO_ERROR);
		}
		if(StringUtils.isEmpty(sceneInfoDto.getBizType())){//业务类型
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_BIZ_TYPE_ERROR);
		}
		if(StringUtils.isEmpty(sceneInfoDto.getTerminalType())){//终端类型
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_TERMINAL_TYPE_ERROR);
		}
		if(StringUtils.isEmpty(sceneInfoDto.getAppType())){//应用类型
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_APP_TYPE_ERROR);
		}
		if(null == generalOrderInfoDto){
			throw new ParamValidateMissException(ParamValidateError.ORDER_INFO_ERROR);
		}
		if(StringUtils.isEmpty(generalOrderInfoDto.getMchOrdId())){//商户请求订单号
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_MCH_ORD_ID_ERROR);
		}
		if(StringUtils.isEmpty(generalOrderInfoDto.getSubject())){//订单标题
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_SUBJECT_ERROR);
		}
		if(StringUtils.isEmpty(generalOrderInfoDto.getDescription())){//商品信息描述
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_DESCRIPTION_ERROR);
		}
		if(StringUtils.isEmpty(generalOrderInfoDto.getSellerId())){//收款方用户号
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_SELLER_ID_ERROR);
		}
		if(StringUtils.isEmpty(payerInfoDto.getPayerId())){//付款方用户号
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_PAYER_ID_ERROR);
		}
		//收款方用户号和付款方用户号不能是同一用户
		if(generalOrderInfoDto.getSellerId().equals(payerInfoDto.getPayerId())){
			throw new ParamValidateMissException(OrderPayDealError.PAY_AUTH_QUERY_NO_ERROR);
		}






		//长度等格式校验
		//订单金额>0
		if(generalOrderInfoDto.getTotalAmt() == null || generalOrderInfoDto.getTotalAmt().compareTo(BigDecimal.ZERO)<=0){
			throw new ParamValidateIllegalException(ParamValidateError.ORDER_PAY_NO_ORD_AMT_ERROR);
		}
		if(null == AppTypeEnum.get(sceneInfoDto.getAppType())){
			throw new ParamValidateIllegalException(ParamValidateError.APP_TYPE_ILLEGAL);
		}
		if(null == TerminalTypeEnum.get(sceneInfoDto.getTerminalType())){
			throw new ParamValidateIllegalException(ParamValidateError.TERMINAL_TYPE_ILLEGAL);
		}
		if(!TerminalAndAppTypeEnum.viladateTerminalAndAppType(sceneInfoDto.getAppType(),sceneInfoDto.getTerminalType())){
			throw new ParamValidateIllegalException(ParamValidateError.TERMINAL_AND_APPTPE_ILLEGAL);
		}
		if(null == BizTypeEnum.get(sceneInfoDto.getBizType())){
			throw new ParamValidateIllegalException(ParamValidateError.BIZ_TYPE_ILLEGAL);
		}
		if(null == AcctTypeEnum.get(sceneInfoDto.getSettleType())){
			throw new ParamValidateIllegalException(ParamValidateError.SETTLE_TYPE_ILLEGAL);
		}
		//超时时间只能是非零整数
		if(StringUtils.isNotEmpty(overTime) && !RegularUtil.regularEx(Regulars.regEx1,overTime)){
			throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_ILLEGAL);
		}
		//支付超时时间
		if((StringUtils.isNotEmpty(overTime) && !(Integer.parseInt(overTime)>=5 && Integer.parseInt(overTime)<=1440))){
			throw new ParamValidateIllegalException(ParamValidateError.ORDER_PAY_NO_OVER_TIME_ERROR);
		}
		//请求订单号只能是字母数字下划线
		if(!RegularUtil.regularEx(Regulars.regEx2,reqOrdId)){
			throw new ParamValidateIllegalException(ParamValidateError.REQ_ORDER_ID_ILLEGAL);
		}
		//金额校验
		if(!RegularUtil.regularEx(Regulars.regEx11,generalOrderInfoDto.getTotalAmt().toString())){
			throw new ParamValidateIllegalException(ParamValidateError.MCH_ORDER_AMT_ILL_ERROR);
		}
		//商户请求订单号只能是字母数字下划线
		if(!RegularUtil.regularEx(Regulars.regEx2,generalOrderInfoDto.getMchOrdId())){
			throw new ParamValidateIllegalException(ParamValidateError.MCH_ORDER_ID_ILLEGAL);
		}
		if(generalOrderInfoDto.getSubject().length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.SUBJECT_ILL_ERROR);
		}
		//网址正则校验
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.returnUrl) || RegularUtil.regularEx(Regulars.regEx12,this.returnUrl) || RegularUtil.regularEx(Regulars.regEx13,this.returnUrl)  || RegularUtil.regularEx(Regulars.regEx14,this.returnUrl)) || this.returnUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.RETURNURL_ILL_ERROR);
		}
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.notifyUrl) || RegularUtil.regularEx(Regulars.regEx12,this.notifyUrl) || RegularUtil.regularEx(Regulars.regEx13,this.notifyUrl) || RegularUtil.regularEx(Regulars.regEx14,this.notifyUrl)) || this.notifyUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.NOTIFYURL_ILL_ERROR);
		}
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.quitUrl) || RegularUtil.regularEx(Regulars.regEx12,this.quitUrl) || RegularUtil.regularEx(Regulars.regEx13,this.quitUrl) || RegularUtil.regularEx(Regulars.regEx14,this.quitUrl)) || this.quitUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.QUITURL_ILL_ERROR);
		}



	}

}
