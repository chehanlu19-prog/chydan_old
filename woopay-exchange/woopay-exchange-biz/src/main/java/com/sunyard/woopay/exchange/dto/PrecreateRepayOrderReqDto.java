package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.annotation.RangeValues;
import com.sunyard.woopay.common.core.annotation.Validated;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


/**
 * @Description 还款订单预创建
 * @Author : zyf
 * @Date : 2021/11/22 10:51
 * @Version : 1.0
 */
@Data
@ApiModel(value = "还款订单预创建请求业务参数")
public class PrecreateRepayOrderReqDto implements ApiReqContentDto {

	/**
	 * 外部订单号
	 */
	@ApiModelProperty(value="外部订单号")
	private String outOrderId;

	/**
	 * 业务渠道
	 */
	@ApiModelProperty(value="业务渠道")
	@NotNull
	@RangeValues({"03"})
	private String bizChannel;

	/**
	 * ip及其他设备信息
	 */
	@Validated
	@ApiModelProperty(value="ip及其他设备信息")
	private DevcInfo devcInfo;

	/**
	 * 支付超时时间
	 */
	@ApiModelProperty(value="支付超时时间")
	private String overTime;

	/**
	 * 客户编号
	 */
	@ApiModelProperty(value="客户编号")
	private String customerId;

	/**
	 * 订单总金额
	 */
	@ApiModelProperty(value="订单总金额")
	private BigDecimal sumAmt;

	/**
	 * 子订单条数
	 */
	@ApiModelProperty(value="子订单条数")
	private int subOrderSize;

	/**
	 * 子订单列表
	 */
	@ApiModelProperty(value="子订单列表")
	private List<SubRrecreateRepayOrderInfoDto> subOrderList;

	@Override
	public void validateParam() {
		//必输性校验
		//外部订单号
		if(StringUtils.isEmpty(outOrderId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_OUT_ORDER_ID_ERROR);
		}
		if(StringUtils.isEmpty(customerId)){
			throw new ParamValidateMissException(OrderPayDealError.CUSTOMER_NOT_FIND);
		}
		//业务渠道
		if( StringUtils.isEmpty(bizChannel)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_BIZ_CHANNEL_ERROR);
		}
		//规则校验
		//外部订单号只能是字母数字下划线
		if(!RegularUtil.regularEx(Regulars.regEx2,this.outOrderId) || this.outOrderId.length()>64){
			throw new ParamValidateIllegalException(ParamValidateError.OUT_ORDER_ID_ILL_ERROR);
		}
		//支付超时时间只能是非零整数
		if(StringUtils.isNotEmpty(overTime) && !RegularUtil.regularEx(Regulars.regEx1,overTime)){
			throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_ILL_ERROR);
		}
		//支付超时时间限制
		if((StringUtils.isNotEmpty(overTime) && !(Integer.parseInt(overTime)>=5 && Integer.parseInt(overTime)<=1440))){
			throw new ParamValidateIllegalException(ParamValidateError.OVER_TIME_LENGTH_ILL_ERROR);
		}
		//金额规则校验
		if(!RegularUtil.regularEx(Regulars.regEx11, String.valueOf(sumAmt))){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_ILL_ERROR);
		}
		//订单总金额>0
		if(sumAmt == null || sumAmt.compareTo(BigDecimal.ZERO)<=0){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_LESS_ZERO_ERROR);
		}
		if(CollectionUtils.isEmpty(subOrderList)){
			throw new ParamValidateIllegalException(ParamValidateError.SUB_LIST_NUM_MISS);
		}
		//子订单信息数目
		if(subOrderSize != subOrderList.size()){
			throw new ParamValidateIllegalException(ParamValidateError.SUB_LIST_NUM_ERROR);
		}
		ParamValidateUtils.validate(this);
	}

}
