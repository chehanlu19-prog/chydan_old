package com.sunyard.woopay.service.recon.enums;

import com.sunyard.woopay.common.core.util.enums.EnumAware;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/9 0009 10:34
 * @Description: 错误码
 */
public enum BizException implements EnumAware {
	ILLEGAL_REQUEST_PROTOCOL("ILLEGAL_REQUEST_PROTOCOL", "对账单下载，仅支持http、https协议请求"),
	ILLEGAL_BOA_ANALYSIS_RULE("ILLEGAL_BOA_ANALYSIS_RULE", "无效的对账数据解析规则"),
	ILLEGAL_BOA_TASK("ILLEGAL_BOA_TASK", "无效的对账任务"),
	NOT_SUPPORTED_BILLFORMAT_ANALYSIS("NOT_SUPPORTED_BILLFORMAT_ANALYSIS", "账单数据格式不支持解析"),

    ILLEGAL_EVENT("ILLEGAL_EVENT", "对账事件信息查询异常"),
	ILLEGAL_EVENT_PARAM_BASIC("ILLEGAL_EVENT_PARAM_BASIC", "对账事件基础配置信息查询异常"),
	REQ_FILE_SERVICE_FAIL("REQ_FILE_SERVICE_FAIL", "请求文件服务器异常失败"),
	BILLFILE_ACHIEVE_FAIL("BILLFILE_ACHIEVE_FAIL", "对账单文件获取失败"),
	BILLFILE_DOWNLOAD_FAIL("BILLFILE_DOWNLOAD_FAIL", "对账单文件下载失败"),
	BILLFILE_SAVE_FAIL("BILLFILE_SAVE_FAIL", "对账单文件解析并保存数据库失败"),
	BILLFILE_NO_DATA_FAIL("BILLFILE_NO_DATA_FAIL","对账单暂未生成！"),
	UPLOAD_FILE_SERVICE_FAIL("UPLOAD_FILE_SERVICE_FAIL", "上传对账文件至文件服务器异常失败"),
	NOT_SUPPORTED_BILLFILE_CREATE("NOT_SUPPORTED_BILLFILE_CREATE", "不支持生成此类型对账单文件"),
	PLAT_BILLDATA_ACHIEVE_FAIL("PLAT_BILLDATA_ACHIEVE_FAIL", "平台对账数据获取失败"),
    BILLDATA_COMPARE_FAIL("BILLDATA_COMPARE_FAIL","对账比对程序，业务处理失败"),

    BOA_RESULT_DETAIL_ILLEGAL("BOA_RESULT_DETAIL_ILLEGAL", "对账结果明细信息查询异常"),
    BOA_NO_ADJUST("BOA_NO_ADJUST", "对账结果明细无需调账处理"),
    BOA_ALREADY_ADJUST("BOA_ALREADY_ADJUST", "对账结果明细已完成调账"),
    ;
    private String code;
    private String msg;

    BizException(String code, String name) {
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
