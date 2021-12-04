package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.AcctWithdrawResponse;
import com.sunyard.woopay.common.core.constant.regEx.RegularUtil;
import com.sunyard.woopay.common.core.constant.regEx.Regulars;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @ClassName AcctWithdrawRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 提现请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:59
 * @Version: V1.0
 */
@Data
public class AcctWithdrawRequest implements WoopayRequestContent<AcctWithdrawResponse> {

	/**
	 * 外部提现订单号
	 */
	private String outWithdrawId;

	/**
	 * 所属源类型
	 */
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	private String blngSrcId;

	/**
	 * 账簿号
	 */
	private String acctNo;

	/**
	 * 提现金额
	 */
	private BigDecimal amt;

	/**
	 * 银行收款账户编号
	 */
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

	@Override
	public String getTxnCode() {
		return "2012";
	}

	@Override
	public String getUrl() {
		return "/exchange/acct/withdraw";
	}

	@Override
	public Class<AcctWithdrawResponse> getResponseClass() {
		return AcctWithdrawResponse.class;
	}
}
