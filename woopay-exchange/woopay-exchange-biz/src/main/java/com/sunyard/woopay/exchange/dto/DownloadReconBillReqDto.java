package com.sunyard.woopay.exchange.dto;

import com.sunyard.woopay.common.core.constant.enums.FileTypeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ParamValidateError;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 对账单下载
 * @Author : diao.w
 * @Date : 2022/03/21 10:04
 * @Version : 1.0
 */
@Data
@ApiModel(value = "对账单下载请求业务参数")
public class DownloadReconBillReqDto implements ApiReqContentDto {

	/**
	 * 商户号
	 */
	@ApiModelProperty(value="商户号")
	private String merchantId;

	/**
	 * 账单类型
	 * DAY_BILL-01-日账单
	 * MONTH_BILL-02-月账单
	 */
	@ApiModelProperty(value="账单类型 DAY_BILL-01-日账单 MONTH_BILL-02-月账单 ")
	private String fileType;

	/**
	 * 对账单日期
	 */
	@ApiModelProperty(value="对账单日期")
	private String billDate;


	@Override
	public void validateParam() {
		//必输性校验
		//商户主体号
		if(StringUtils.isEmpty(merchantId)){
			throw new ParamValidateMissException(ParamValidateError.ORGAN_ID_NO_ERROR);
		}
		if(StringUtils.isEmpty(fileType)){
			throw new ParamValidateMissException(ParamValidateError.FILE_TYPE_NO_ERROR);
		}
		//对账单日期
		if( StringUtils.isEmpty(billDate)){
			throw new ParamValidateMissException(ParamValidateError.BILL_DATE_NO_ERROR);
		}
		//对账单日期（需根据账单类型判断不同的格式）
		if(FileTypeEnum.DAY_BILL.getCode().equals(fileType) && (!DateUtils.isValidDate(this.billDate, DateUtils.FORMAT_YYYYMMDD))){
			throw new ParamValidateIllegalException(ParamValidateError.DATE_ILL);
		}
		if(FileTypeEnum.MONTH_BILL.getCode().equals(fileType) && (!DateUtils.isValidDate(this.billDate, DateUtils.FORMAT_YYYYMM))){
			throw new ParamValidateIllegalException(ParamValidateError.DATE_ILL);
		}

	}

}
