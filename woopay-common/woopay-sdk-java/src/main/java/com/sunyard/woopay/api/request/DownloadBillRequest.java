package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.DownloadBillResponse;
import com.sunyard.woopay.common.core.exception.ParamValidateIllegalException;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import lombok.Data;

/**
 * @ClassName DownloadBillRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 对账单下载请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 20:13
 * @Version: V1.0
 */
@Data
public class DownloadBillRequest implements WoopayRequestContent<DownloadBillResponse> {

	/**
	 * 商户主体号
	 */
	private String merchantId;

	/**
	 * 账簿号
	 */
	private String acctNo;

	/**
	 * 对账单日期
	 */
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

	@Override
	public String getTxnCode() {
		return "2015";
	}

	@Override
	public String getUrl() {
		return "/exchange/bill/download";
	}

	@Override
	public Class<DownloadBillResponse> getResponseClass() {
		return DownloadBillResponse.class;
	}
}
