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
	RE_GALLERY_DATA_FAILD("RE_GALLERY_DATA_FAILD","通道数据同步失败!"),
	RE_ORDER_DATA_FAILD("RE_ORDER_DATA_FAILD","支付数据同步失败!"),
	RE_FUND_CSV_FAILD("RE_FUND_CSV_FAILD","资方对账单生成失败!"),
	RE_MCH_CSV_FAILD("RE_MCH_CSV_FAILD","商户对账单生成失败!"),
	RE_UPLOAD_GALLERY_FILE_FAILD("RE_UPLOAD_GALLERY_FILE_FAILD","调中金接口下载对账文件失败!"),
	RE_DOWNLOAD_FILE_FAILD("RE_DOWNLOAD_FILE_FAILD","文件保存本地目录失败!"),
	RE_UPLOAD_FILE_FAILD("RE_UPLOAD_FILE_FAILD","上传文件服务器失败!"),
	RE_GALLERY_RECON_FAILD("RE_GALLERY_RECON_FAILD","通道对账失败!"),
	RE_UNZIP_RECON_FAILD("RE_UNZIP_RECON_FAILD","解压通道对账文件zip失败!"),
	RE_SAVE_FILE_DL_RECORD_FAILD("RE_SAVE_FILE_DL_RECORD_FAILD","保存中金文件下载记录失败!"),
	RE_SAVE_FILE_UP_RECORD_FAILD("RE_SAVE_FILE_UP_RECORD_FAILD","保存中金文件上传记录失败!"),
	RE_UPDATE_TABLE_DATA_FAILD("RE_UPDATE_TABLE_DATA_FAILD","更新表数据失败!"),
	RE_SAVE_FAILD("RE_SAVE_FAILD","新增表数据失败!"),
	RE_PARSE_FAILD("RE_PARSE_FAILD","暂不支持该节点类型解析对账单文件!"),
	RE_DOWNLOAD_FAILD("RE_DOWNLOAD_FAILD","暂不支持该节点类型下载对账单文件!"),
	RE_ORDER_RECON_FAILD("RE_GALLERY_RECON_FAILD","订单对账失败!"),
	RE_ORDER_RECON_QUERY_DATA_FAILD("RE_ORDER_RECON_QUERY_DATA_FAILD","订单对账数据源获取失败!"),
	RE_ORDER_RECON_TYPE_ERROR("RE_ORDER_RECON_TYPE_ERROR","订单类型不支持对账!"),

	RE_STATISTIC_FUND_FAILD("RE_STATISTIC_FUND_FAILD","获取资方账务统计金额失败!"),
	RE_STATISTIC_PLAT_FAILD("RE_STATISTIC_FUND_FAILD","获取平台账务统计金额失败!"),
	RE_MONTH_STATEMENT_GENERATE_FAILD("RE_MONTH_STATEMENT_GENERATE_FAILD","月度对账单文件生成失败!"),


	RE_MONTH_FUND_CSV_FAILD("RE_MONTH_FUND_CSV_FAILD","资方月度对账单生成失败!"),
	RE_MONTH_MCH_CSV_FAILD("RE_MONTH_MCH_CSV_FAILD","商户月度对账单生成失败!"),
	RE_MONTH_PLAT_CSV_FAILD("RE_MONTH_PLAT_CSV_FAILD","平台月度对账单生成失败!"),

	TR_ACQ_GALLERY_QUERY_FAILD("TR_ACQ_GALLERY_QUERY_FAILD","收单通道信息查询失败!"),
	TR_CALC_PEND_REFUND_AMT_FAILD("TR_CALC_PEND_REFUND_AMT_FAILD","计算当日在途退款出账金额失败!"),
	TR_BALANCE_PEND_TO_USABLE_FAILD("TR_BALANCE_PEND_TO_USABLE_FAILD","商户资金在途转余额处理失败!"),
	TR_ORDER_SETTLE_QUERY_FAILD("TR_ORDER_SETTLE_QUERY_FAILD","商户结算订单查询失败!"),
	TR_ORDER_SETTLE_GENERATE_FAILD("TR_ORDER_SETTLE_GENERATE_FAILD","商户结算订单生成失败!"),
	TR_BALANCE_ACCOUNT_QUERY_FAILD("TR_BALANCE_ACCOUNT_QUERY_FAILD","商户电子账簿查询失败!"),
	TR_BALANCE_ACCOUNT_SPLIT_FAILD("TR_BALANCE_ACCOUNT_SPLIT_FAILD","商户资金分账失败!"),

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
