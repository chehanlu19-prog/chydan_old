package com.sunyard.woopay.service.order.constant;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * 合同文件上传异常描述
 * @author taoye
 * @date 2022-03-10 20:39:15
 */
public enum FileDownloadExpt implements EnumAware {
	AP_UPLOAD_FAIL("AP_UPLOAD_FILE_FAILD","转让合同上传失败"),
	TS_UPLOAD_FAIL("TS_UPLOAD_FILE_FAILD","分期合同上传失败")

	;
	private String code;
	private String msg;

	FileDownloadExpt(String code, String name) {
		this.code = code;
		this.msg = name;
	}

	@Override
	public String getCode() {
		return null;
	}

	@Override
	public String getMsg() {
		return null;
	}
}
