package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.constant.enums.BillTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.exchange.enums.ParamValidateError;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

;

/**
 * @author wd
 * @program: woopay
 * @description: 对账单下载请求业务参数
 * @date 2021-06-01 10:36:03
 * @Version 1.0
 */
@Data
@ApiModel(value = "对账单下载请求业务参数")
public class BillDownloadReqDto implements ApiReqContentDto {

	/**
	 * 账单类型
	 * alipayBill-支付宝支付对账单
	 * wxpayBill-微信支付对账单
	 * acctBill-账户系统对账单
	 */
	@ApiModelProperty(value="账单类型 ")
	private String billType;

	@ApiModelProperty(value="对账日期 ")
	private String boaDate;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(billType)) {
			throw new ParamValidateMissException(ParamValidateError.BILL_TYPE_NULL_ERROR);
		}
		if(StringUtils.isEmpty(boaDate)) {
			throw new ParamValidateMissException(ParamValidateError.BOA_DATE_NULL_ERROR);
		}
		if(null == BillTypeEnum.get(billType)){
			throw new ParamValidateIllegalException(ParamValidateError.BILL_TYPE_ILLEGAL);
		}
		if (!DateUtils.isValidDate(this.boaDate, DateUtils.FORMAT_YYYYMMDD)) {
			throw new ParamValidateIllegalException(ParamValidateError.BOA_DATE_ILLEGAL);
		}

	}
}
