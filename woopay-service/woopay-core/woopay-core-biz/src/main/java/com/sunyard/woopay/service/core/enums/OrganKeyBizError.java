package com.sunyard.woopay.service.core.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Author: li.xiang
 * @DateTime: 2023/1/6 14:49
 * @Description: 错误码
 */
public enum OrganKeyBizError implements EnumAware {

	NOT_FIND_KEY_CONF("NOT_FIND_KEY_CONF", "该机构未配置机构密钥信息"),
	VALIDATESIGN_FAIL("VALIDATESIGN_FAIL", "验签失败"),
	SIGNRULE_NO_ERROR("SIGNRULE_NO_ERROR", "签名密钥信息未配置"),
	CONTENT_ERROR("CONTENT_ERROR", "事件内容为空或格式不是json字符串"),
	ENCRYPTRULE_NO_ERROR("ENCRYPTRULE_NO_ERROR", "加密规则未配置"),
	ENCRYPTCOLUMN_NO_ERROR("ENCRYPTCOLUMN_NO_ERROR", "加密字段名不能为空")

	;

    private String code;
    private String msg;

    OrganKeyBizError(String code, String name) {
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
