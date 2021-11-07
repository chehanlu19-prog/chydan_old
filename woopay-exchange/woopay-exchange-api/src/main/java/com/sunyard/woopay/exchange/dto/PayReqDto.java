package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.constant.enums.AppTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.GateChnTypeEnum;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "收银台下单支付请求参数")
public class PayReqDto  implements BaseReqContentDto, ApiReqContentDto {

	@ApiModelProperty(value="支付渠道")
	private String payChannel;

	@ApiModelProperty(value="请求订单号")
	private String reqOrdId;

	@ApiModelProperty(value="业务系统编号")
	private String bizSysId;

	@ApiModelProperty(value="业务系统")
	private String bizType;

	@ApiModelProperty(value="应用类型")
	private String appType;

	@ApiModelProperty(value="网关银行")
	private String gateBankId;

	@ApiModelProperty(value="订单总金额")
	private String totalAmt;
	/**
	 * 买家的支付宝唯一用户号
	 */
	@ApiModelProperty(value="买家的支付宝唯一用户号")
	private String buyerId;
	/**
	 * 微信交易使用字段-用户标识
	 */
	@ApiModelProperty(value="微信交易使用字段-用户标识")
	private String openid;

	@ApiModelProperty(value="商户子用户标识")
	private String subOpenId;

	@ApiModelProperty(value="商户子AppId")
	private String subAppId;

	@Override
	public void  validateParam() {
		// 支付宝
		if(GateChnTypeEnum.ALIPAY.getCode().equals(payChannel)){
			if(AppTypeEnum.LIFE.getCode().equals(appType) && StringUtils.isEmpty(buyerId)){
				throw new ParamValidateMissException(ParamValidateError.NO_ALIPAY_USER_ID_ERROR);
			}

			// 微信
		}else if(GateChnTypeEnum.WXPAY.getCode().equals(payChannel)){
			if(AppTypeEnum.JSAPI.getCode().equals(appType) && StringUtils.isEmpty(openid)){
				throw new ParamValidateMissException(ParamValidateError.NO_WXPAY_OPEN_ID_ERROR);
			}

			// 中金
		}else if(GateChnTypeEnum.ZJB2C.getCode().equals(payChannel)){
			// 支付宝支付
			if(gateBankId.contains("ALIPAY")){
				if(AppTypeEnum.LIFE.getCode().equals(appType) && StringUtils.isEmpty(buyerId)){
					throw new ParamValidateMissException(ParamValidateError.NO_ALIPAY_USER_ID_ERROR);
				} else if(AppTypeEnum.MINI.getCode().equals(appType) && StringUtils.isEmpty(buyerId)){
					throw new ParamValidateMissException(ParamValidateError.NO_ALIPAY_USER_ID_ERROR);
				}
			} else if(gateBankId.contains("WECHATPAY")){
				// 微信支付
				if(AppTypeEnum.MINI.getCode().equals(appType)  && StringUtils.isEmpty(openid)){
					throw new ParamValidateMissException(ParamValidateError.NO_WXPAY_OPEN_ID_ERROR);
				} else if(AppTypeEnum.JSAPI.getCode().equals(appType) && StringUtils.isEmpty(openid)){
					throw new ParamValidateMissException(ParamValidateError.NO_WXPAY_OPEN_ID_ERROR);
				}
			}
		}
		if(StringUtils.isEmpty(totalAmt)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_AMT_NULL_ERROR);
		}
		if(!RegularUtil.regularEx(Regulars.regEx11,totalAmt)){
			throw new ParamValidateMissException(ParamValidateError.REQ_REF_AMT_ERROR);
		}
	}
}
