package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.enums.ParamValidateError;
import com.sunyard.woopay.api.response.DownloadBillResponse;
import com.sunyard.woopay.api.util.DateUtils;
import com.sunyard.woopay.api.util.StringUtils;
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
	 * 商户号
	 */
	private String organId;

	/**
	 * 账单类型
	 * 01-日账单
	 * 02-月账单
	 */
	private String fileType;

	/**
	 * 对账单日期
	 */
	private String billDate;


	@Override
	public void validateParam() {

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
