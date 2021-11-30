package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 对账单下载
 * @Author : zyf
 * @Date : 2021/11/28 09：56
 * @Version : 1.0
 */
@Data
@ApiModel(value = "对账单下载请求业务参数")
public class DownloadBillReqDto implements ApiReqContentDto {

	/**
	 * 商户主体号
	 */
	@ApiModelProperty(value="商户主体号")
	private String merchantId;

	/**
	 * 账簿号
	 */
	@ApiModelProperty(value="账簿号")
	private String acctNo;

	/**
	 * 对账单日期
	 */
	@ApiModelProperty(value="对账单日期")
	private String chkDate;


	@Override
	public void validateParam() {
		//必输性校验
		//商户主体号
		if(StringUtils.isEmpty(merchantId)){
			throw new ParamValidateMissException(ParamValidateError.MERCHANT_ID_NO_ERROR);
		}
		//对账单日期
		if( StringUtils.isEmpty(chkDate)){
			throw new ParamValidateMissException(ParamValidateError.BLNG_SRC_TP_NO_ERROR);
		}
		if (!DateUtils.isValidDate(this.chkDate, DateUtils.FORMAT_YYYYMMDD)) {
			throw new ParamValidateIllegalException(ParamValidateError.DATE_ILL);
		}

	}

}
