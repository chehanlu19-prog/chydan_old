package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.SmsCodesResponse;
import lombok.Data;

/**
 * @Description 获取验证码
 * @Version : 1.0
 */
@Data
public class SmsCodeRequest implements WoopayRequestContent<SmsCodesResponse> {

	/**
	 * 手机号码
	 */
	private String mobileNumber;

    @Override
    public String getTxnCode() {
        return "AI0001";
    }

    @Override
    public String getUrl() {
        return "/into/getSmsCodes";
    }

    @Override
    public Class<SmsCodesResponse> getResponseClass() {
        return SmsCodesResponse.class;
    }

    @Override
    public void validateParam() {

    }

}
