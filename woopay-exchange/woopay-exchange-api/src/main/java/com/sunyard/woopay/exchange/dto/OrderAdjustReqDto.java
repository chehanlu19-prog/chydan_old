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
 * @Description 订单调整
 * @Author : zyf
 * @Date : 2021/11/26 16:33
 * @Version : 1.0
 */
@Data
@ApiModel(value = "订单调整请求业务参数")
public class OrderAdjustReqDto implements ApiReqContentDto {

	/**
	 * 订单编号
	 */
	@ApiModelProperty(value="订单编号")
	private String orderId;

	/**
	 * 调整流水源
	 */
	@ApiModelProperty(value="调整流水源")
	private String adjustSource;

	/**
	 * 调整流水编号
	 */
	@ApiModelProperty(value="调整流水编号")
	private String adjustMktId;

	/**
	 * 调整流水调整值
	 */
	@ApiModelProperty(value="调整流水调整值")
	private String adjustMktAmt;

	/**
	 * 调整金额
	 */
	@ApiModelProperty(value="调整金额")
	private BigDecimal adjustAmt;

	/**
	 * 调整方向
	 */
	@ApiModelProperty(value="调整方向")
	private String adjustDrctn;

	/**
	 * 出账账簿号
	 */
	@ApiModelProperty(value="出账账簿号")
	private String outAcctNo;



	@Override
	public void validateParam() {
		//必输性校验
		//订单编号
		if( StringUtils.isEmpty(orderId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_NO_ERROR);
		}
		//金额规则校验
		if(!RegularUtil.regularEx(Regulars.regEx11,adjustAmt.toString())){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_ILL_ERROR);
		}
		//金额>0
		if(adjustAmt == null || adjustAmt.compareTo(BigDecimal.ZERO)<=0){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_LESS_ZERO_ERROR);
		}
		//调整流水源
		if( StringUtils.isEmpty(adjustSource)){
			throw new ParamValidateMissException(ParamValidateError.ADJUST_SOURCE_NO_ERROR);
		}
		//调整流水编号
		if( StringUtils.isEmpty(adjustMktId)){
			throw new ParamValidateMissException(ParamValidateError.ADJUST_MKT_ID_NO_ERROR);
		}
		//调整流水调整值
		if( StringUtils.isEmpty(adjustMktAmt)){
			throw new ParamValidateMissException(ParamValidateError.ADJUST_MKT_AMT_NO_ERROR);
		}
		//调整方向
		if( StringUtils.isEmpty(adjustDrctn)){
			throw new ParamValidateMissException(ParamValidateError.ADJUST_DRCTN_NO_ERROR);
		}
		if( adjustSource == "00" && adjustDrctn != "0" || adjustSource == "01" && adjustDrctn != "1" ){
			throw new ParamValidateMissException(ParamValidateError.ADJUST_SOURCE_AND_ADJUST_DRCTN_ILL);
		}
		//出账账簿号
		if( StringUtils.isEmpty(outAcctNo)){
			throw new ParamValidateMissException(ParamValidateError.OUT_ACCT_NO_NO_ERROR);
		}

	}

}
