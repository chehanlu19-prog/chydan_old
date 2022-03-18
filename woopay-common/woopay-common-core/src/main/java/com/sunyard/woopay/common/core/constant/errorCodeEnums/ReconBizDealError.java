package com.sunyard.woopay.common.core.constant.errorCodeEnums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Description api校验异常--业务校验
 * @Author zhangxin
 * @Date 2020/2/25 17:06
 * @Version 1.0
 */
public enum ReconBizDealError implements EnumAware {

	//对账相关
	RE_DOWNLOAD_FILE_FAILD("RE_UPLOAD_FILE_FAILD","下载对账文件失败!"),
	RE_UPLOAD_FILE_FAILD("RE_UPLOAD_FILE_FAILD","上传文件服务器失败!"),



	;
	private String code;
	private String msg;

	ReconBizDealError(String code, String name) {
		this.code = code;
		this.msg = name;
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMsg() {
		return msg;
	}
}
