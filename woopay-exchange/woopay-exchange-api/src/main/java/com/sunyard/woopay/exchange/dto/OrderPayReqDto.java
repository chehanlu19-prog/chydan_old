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


/**
 * @Description 通道订单创建
 * @Author : zyf
 * @Date : 2021/11/26 16:07
 * @Version : 1.0
 */
@Data
@ApiModel(value = "通道订单创建请求业务参数")
public class OrderPayReqDto implements ApiReqContentDto {

	/**
	 * 客户编号
	 */
	@ApiModelProperty(value="客户编号")
	private String customer;

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="订单编号")
	private String orderId;

	/**
	 * 实付金额
	 */
	@ApiModelProperty(value="实付金额")
	private BigDecimal payAmt;

	/**
	 * 支付方式编号
	 */
	@ApiModelProperty(value="支付方式编号")
	private String payMethId;

	/**
	 * 子支付方式编号
	 */
	@ApiModelProperty(value="子支付方式编号")
	private String subMethId;

	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id")
	private String openId;



	@Override
	public void validateParam() {
		//必输性校验
		//客户编号
		if(StringUtils.isEmpty(customer)){
			throw new ParamValidateMissException(ParamValidateError.CUSTOMER_NO_ERROR);
		}
		//订单编号
		if( StringUtils.isEmpty(orderId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_NO_ERROR);
		}
		//金额规则校验
		if(!RegularUtil.regularEx(Regulars.regEx11,payAmt.toString())){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_ILL_ERROR);
		}
		//金额>0
		if(payAmt == null || payAmt.compareTo(BigDecimal.ZERO)<=0){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_LESS_ZERO_ERROR);
		}
		//支付方式编号
		if( StringUtils.isEmpty(payMethId)){
			throw new ParamValidateMissException(ParamValidateError.PAYMETHID_NO_ERROR);
		}

	}

}
