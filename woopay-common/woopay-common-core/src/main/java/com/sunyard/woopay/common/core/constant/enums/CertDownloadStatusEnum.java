package com.sunyard.woopay.common.core.constant.enums;

import com.sunyard.woopay.common.core.util.MapUtils;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * 证书下载状态
 */
public enum CertDownloadStatusEnum implements EnumAware {

    UNDOWNLOAD("00", "未下载"),
	SIDNED("01","已签章"),
	DOWNLOAD("02", "已下载"),
	DOWNLOAD_FAILD("03", "下载失败");

    private String code;
    private String msg;

    private static Map<String, CertDownloadStatusEnum> map;

    CertDownloadStatusEnum(String code, String name) {
        this.code = code;
        this.msg = name;
        put(code, this);
    }

    public static void put(String code, CertDownloadStatusEnum acctTrxScenesEnum) {
        if (MapUtils.isEmpty(map)) {
            map = new HashMap<>();
        }
        map.put(code, acctTrxScenesEnum);
    }

    public static CertDownloadStatusEnum get(String code) {
        return map.get(code);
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
