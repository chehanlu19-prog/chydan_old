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
 * @Description 退款
 * @Author : zyf
 * @Date : 2021/11/28 09：13
 * @Version : 1.0
 */
@Data
@ApiModel(value = "提现请求业务参数")
public class AcctWithdrawReqDto implements ApiReqContentDto {

	/**
	 * 外部提现订单号
	 */
	@ApiModelProperty(value="外部提现订单号")
	private String outWithdrawId;

	/**
	 * 所属源类型
	 */
	@ApiModelProperty(value="所属源类型")
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	@ApiModelProperty(value="所属源编号")
	private String blngSrcId;

	/**
	 * 账簿号
	 */
	@ApiModelProperty(value="账簿号")
	private String acctNo;

	/**
	 * 提现金额
	 */
	@ApiModelProperty(value="提现金额")
	private BigDecimal amt;

	/**
	 * 银行收款账户编号
	 */
	@ApiModelProperty(value="银行收款账户编号")
	private String bkAcctId;



	@Override
	public void validateParam() {
		//必输性校验
		//外部提现订单号
		if(StringUtils.isEmpty(outWithdrawId)){
			throw new ParamValidateMissException(ParamValidateError.ORDER_PAY_NO_OUT_ORDER_ID_ERROR);
		}
		//所属源类型
		if( StringUtils.isEmpty(blngSrcTp)){
			throw new ParamValidateMissException(ParamValidateError.BLNG_SRC_TP_NO_ERROR);
		}
		//所属源编号
		if( StringUtils.isEmpty(blngSrcId)){
			throw new ParamValidateMissException(ParamValidateError.BLNG_SRC_ID_NO_ERROR);
		}
		//金额规则校验
		if(!RegularUtil.regularEx(Regulars.regEx11,amt.toString())){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_ILL_ERROR);
		}
		//金额>0
		if(amt == null || amt.compareTo(BigDecimal.ZERO)<=0){
			throw new ParamValidateIllegalException(ParamValidateError.AMT_LESS_ZERO_ERROR);
		}
		//账簿号
		if( StringUtils.isEmpty(acctNo)){
			throw new ParamValidateMissException(ParamValidateError.ACCT_NO_NO_ERROR);
		}
		//银行收款账户编号
		if( StringUtils.isEmpty(bkAcctId)){
			throw new ParamValidateMissException(ParamValidateError.ACCT_NO_NO_ERROR);
		}

	}

}
