package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 订单退款申请
 * @Author : zyf
 * @Date : 2021/11/24 14:35
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单退款申请请求业务参数")
public class RefundOrderReqDto implements ApiReqContentDto {

	/**
	 * 来源
	 */
	@ApiModelProperty(value="来源")
	private String source;

	/**
	 * 操作者编号
	 */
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
	@ApiModelProperty(value="原支付订单号")
	private String orderId;

	/**
	 * 原外部支付订单号
	 */
	@ApiModelProperty(value="原外部支付订单号")
	private String outOrderId;

	/**
	 * 外部退款订单号
	 */
	@ApiModelProperty(value="外部退款订单号")
	private String outRfndOrdId;


	/**
	 * 通知地址
	 */
	@ApiModelProperty(value="通知地址")
	private String notifyUrl;


	/**
	 * 退款原因
	 */
	@ApiModelProperty(value="退款原因")
	private String reason;



	@Override
	public void validateParam() {
		//必输性校验
		//来源
		if(StringUtils.isEmpty(source)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_REFUND_NO_SOURCE_ERROR);
		}
		//操作者编号
		if( StringUtils.isEmpty(operatorId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_REFUND_NO_OPERATOR_ID_ERROR);
		}
		//原支付订单号和原外部支付订单号必填一个
		if(StringUtils.isEmpty(outOrderId) && StringUtils.isEmpty(orderId)){
			throw new ParamValidateMissException(ParamValidateError.ORI_OUT_ORDER_ID_AND_ORI_ORDER_ID_ERROR);
		}
		//外部退款订单号
		if( StringUtils.isEmpty(outRfndOrdId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_REFUND_NO_OUT_RFUND_ORD_Id_ERROR);
		}

	}

}
