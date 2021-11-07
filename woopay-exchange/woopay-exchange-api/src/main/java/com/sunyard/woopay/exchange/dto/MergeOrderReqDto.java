package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.constant.enums.TerminalAndAppTypeEnum;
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
 * @Description 合并支付订单
 * @Author : diao.w
 * @Date : 2021/1/19 14:20
 * @Version : 1.0
 */
@Data
@ApiModel(value = "合单支付请求业务参数")
public class MergeOrderReqDto implements ApiReqContentDto {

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
	 * 场景信息
	 */
	@ApiModelProperty(value="场景信息")
	private SceneInfoDto sceneInfoDto;

	/**
	 * 合单支付订单信息
	 */
	@ApiModelProperty(value="合单支付订单信息")
	private MergeOrderInfoDto orderInfo;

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
		//必输性校验
		//请求订单号
		if(StringUtils.isEmpty(reqOrdId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_REQ_ORD_ID_ERROR);
		}
		//返回地址
		if(StringUtils.isEmpty(returnUrl)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_RETURN_URL_ERROR);
		}
		if( sceneInfoDto == null){
			throw new ParamValidateMissException(ParamValidateError.SCENE_INFO_ERROR);
		}
		//业务类型
		if(StringUtils.isEmpty(sceneInfoDto.getBizType())){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_BIZ_TYPE_ERROR);
		}
		//终端类型
		if(StringUtils.isEmpty(sceneInfoDto.getTerminalType())){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_TERMINAL_TYPE_ERROR);
		}
		//应用类型
		if(StringUtils.isEmpty(sceneInfoDto.getAppType())){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_APP_TYPE_ERROR);
		}
		if(!TerminalAndAppTypeEnum.viladateTerminalAndAppType(sceneInfoDto.getAppType(),sceneInfoDto.getTerminalType())){
			throw new ParamValidateIllegalException(ParamValidateError.TERMINAL_AND_APPTPE_ILLEGAL);
		}
		if( orderInfo == null){
			throw new ParamValidateMissException(ParamValidateError.ORDER_INFO_NULL_ERROR);
		}
		//订单标题
		if(StringUtils.isEmpty(orderInfo.getSubject())){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_SUBJECT_ERROR);
		}
		if(orderInfo.getSubOrders() == null){
			throw new ParamValidateMissException(ParamValidateError.SUB_ORDER_LIST_NULL_ERROR);
		}
//		if(!RegularUtil.regularEx(Regulars.regEx11,orderInfo.getTotalAmt().toString())){
//			throw new ParamValidateMissException(ParamValidateError.ORDER_AMT_ILL_ERROR);
//		}
		//订单信息
		if( orderInfo.getSubOrders().size()>50 ){
			throw new ParamValidateMissException(ParamValidateError.SUBORD_NUM_ILL_ERROR);
		}
		validateSubOrders(orderInfo.getSubOrders());
		//订单总金额>0
		if(orderInfo.getTotalAmt() == null || orderInfo.getTotalAmt().compareTo(BigDecimal.ZERO)<=0){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_ORD_AMT_ERROR);
		}
		//付款方用户号
		if(null!=payerInfoDto && StringUtils.isEmpty(payerInfoDto.getPayerId())){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_PAYER_ID_ERROR);
		}
		//数字，字母，下划线
		if(!RegularUtil.regularEx(Regulars.regEx2,this.reqOrdId) || this.reqOrdId.length()>64){
			throw new ParamValidateIllegalException(ParamValidateError.REQ_ORDER_ID_ILLEGAL);
		}
		//超时时间只能是非零整数
		if(StringUtils.isNotEmpty(overTime) && !RegularUtil.regularEx(Regulars.regEx1,overTime)){
			throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_ILLEGAL);
		}
		//支付超时时间
		if((StringUtils.isNotEmpty(overTime) && !(Integer.parseInt(overTime)>=5 && Integer.parseInt(overTime)<=1440))){
			throw new ParamValidateIllegalException(ParamValidateError.ORDER_PAY_NO_OVER_TIME_ERROR);
		}
		if(orderInfo.getSubject().length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.SUBJECT_ILL_ERROR);
		}
		//网址正则校验
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.returnUrl) ||
				RegularUtil.regularEx(Regulars.regEx12,this.returnUrl) ||
				RegularUtil.regularEx(Regulars.regEx13,this.returnUrl)  ||
				RegularUtil.regularEx(Regulars.regEx14,this.returnUrl)) ||
				this.returnUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.RETURNURL_ILL_ERROR);
		}
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.notifyUrl) ||
				RegularUtil.regularEx(Regulars.regEx12,this.notifyUrl) ||
				RegularUtil.regularEx(Regulars.regEx13,this.notifyUrl) ||
				RegularUtil.regularEx(Regulars.regEx14,this.notifyUrl)) ||
				this.notifyUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.NOTIFYURL_ILL_ERROR);
		}
		if(!(RegularUtil.regularEx(Regulars.regEx3,this.quitUrl) ||
				RegularUtil.regularEx(Regulars.regEx12,this.quitUrl) ||
				RegularUtil.regularEx(Regulars.regEx13,this.quitUrl) ||
				RegularUtil.regularEx(Regulars.regEx14,this.quitUrl)) ||
				this.quitUrl.length()>255){
			throw new ParamValidateIllegalException(ParamValidateError.QUITURL_ILL_ERROR);
		}
	}

	/**
	 * 校验子单信息
	 * @param subOrders
	 */
	private void validateSubOrders(List<SubOrderInfoDto> subOrders) {
		BigDecimal mchOrdAmtAll = BigDecimal.ZERO;
		for(SubOrderInfoDto subOrderInfoDto : subOrders){
			if(subOrderInfoDto == null){
				throw new ParamValidateMissException(ParamValidateError.SUB_ORDER_INFO_NULL_ERROR);
			}
			if(StringUtils.isEmpty(subOrderInfoDto.getMchOrdId())){
				throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_DESCRIPTION_ERROR);
			}
			if(StringUtils.isEmpty(subOrderInfoDto.getSellerId())){
				throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_SELLER_ID_ERROR);
			}
			if(StringUtils.isEmpty(subOrderInfoDto.getDescription())){
				throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_DESCRIPTION_ERROR);
			}
			//订单描述长度
			if(subOrderInfoDto.getDescription().length()>255){
				throw new ParamValidateIllegalException(ParamValidateError.DESCRIPTION_ILL_ERROR);
			}
			if(StringUtils.isEmpty(subOrderInfoDto.getSellerId())){
				throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_SELLER_ID_ERROR);
			}
			if(subOrderInfoDto.getOrdAmt().compareTo(BigDecimal.ZERO)<=0){
				throw new ParamValidateMissException(ParamValidateError.ORDER_AMT_LESS_ZERO_ERROR);
			}
			mchOrdAmtAll = mchOrdAmtAll.add(subOrderInfoDto.getOrdAmt());
			if(!RegularUtil.regularEx(Regulars.regEx11,subOrderInfoDto.getOrdAmt().toString())){
				throw new ParamValidateMissException(ParamValidateError.MCH_ORDER_AMT_ILL_ERROR);
			}
			//商户请求订单号只能是字母数字下划线
			if(!RegularUtil.regularEx(Regulars.regEx2,subOrderInfoDto.getMchOrdId()) || subOrderInfoDto.getMchOrdId().length()>64){
				throw new ParamValidateIllegalException(ParamValidateError.MCH_ORDER_ID_ILLEGAL);
			}
		}
		//订单总金额与各商户金额统计校验
		if(mchOrdAmtAll.compareTo(orderInfo.getTotalAmt())!=0){
			throw new ParamValidateIllegalException(ParamValidateError.ORD_AMT_AND_MCH_ORD_AMT_ILL_ERROR);
		}
	}


}
