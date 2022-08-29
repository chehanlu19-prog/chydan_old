package com.sunyard.woopay.exchange.dto.refund;

import com.sunyard.woopay.common.core.annotation.*;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Description:订单退款申请请求业务参数
 * User: li.xiang
 * Date:2022/8/29 14:23
 */
@Data
@ApiModel(value = "订单退款申请请求业务参数")
public class RefundApplyReqDto implements ApiReqContentDto {

	/**
	 * 操作者编号
	 */
//	@NotNull
	@NotContainChinese
	@NotContainSpecialChar
	@RangeLength(max = 32)
	@ApiModelProperty(value="操作者编号")
	private String operatorId;

	/**
	 * 操作者名称
	 */
	@ApiModelProperty(value="操作者名称")
	private String operatorName;

	/**
	 * 原支付订单号
	 */
	@MatchPatternList(regexp = {"", Regulars.regEx2}, matchAll = false)
	@ApiModelProperty(value="原支付订单号")
	private String orderId;

	/**
	 * 原外部支付订单号
	 */
	@MatchPatternList(regexp = {"",Regulars.regEx2}, matchAll = false)
	@ApiModelProperty(value="原外部支付订单号")
	private String outOrderId;

	/**
	 * 外部退款订单号
	 */
	@Pattern(regexp = Regulars.regEx2)
	@RangeLength(min = 12, max = 64)
	@ApiModelProperty(value="外部退款订单号")
	private String outRefundOrderId;

	/**
	 * 退款金额
	 */
	@NotNull
	@Amount
	@ApiModelProperty(value="外部退款订单号")
	private String refundAmt;

	/**
	 * 通知地址
	 */
	@MatchPatternList(regexp = {"",Regulars.regEx3, Regulars.regEx12, Regulars.regEx13, Regulars.regEx14}, matchAll = false)
	@ApiModelProperty(value="通知地址")
	private String notifyUrl;


	/**
	 * 退款原因
	 */
	@NotNull
	@RangeLength(max = 255)
	@ApiModelProperty(value="退款原因")
	private String reason;

	@Override
	public void validateParam() {
		//原支付订单号和原外部支付订单号必填一个
		if(StringUtils.isEmpty(outOrderId) && StringUtils.isEmpty(orderId)){
			throw new ParamValidateMissException(ParamValidateError.ORI_OUT_ORDER_ID_AND_ORI_ORDER_ID_ERROR);
		}
		//原外部支付订单号长度校验
		if(outOrderId != null && !outOrderId.equals("") && (outOrderId.length()<12 || outOrderId.length()>64)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ORDER_ID_LENGTH_ERROR);
		}
		//原支付订单号长度校验
		if(orderId != null && !orderId.equals("") && (orderId.length()<12 || orderId.length()>64)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_ID_LENGTH_ERROR);
		}
		//通知地址长度校验
		if(notifyUrl != null && !notifyUrl.equals("") && (notifyUrl.length()<8 || notifyUrl.length()>255)){
			throw new ParamValidateMissException(ParamValidateError.NOTIFYURL_ILL_ERROR);
		}
		ParamValidateUtils.validate(this);
	}

}
