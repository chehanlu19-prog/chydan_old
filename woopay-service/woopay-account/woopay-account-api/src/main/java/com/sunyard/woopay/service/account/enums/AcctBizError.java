//package com.sunyard.woopay.service.account.enums;
//
//import com.sunyard.woopay.common.core.util.enums.EnumAware;
//
///**
// * @Author: daoq.c
// * @DateTime: 2021/4/9 0009 10:34
// * @Description: 错误码
// */
//public enum AcctBizError implements EnumAware {
//
//    OPEN_REPEAT("OPEN_REPEAT", "账户已经完成申请开通"),
//    BUILD_REQUEST_DATA_ERR("BUILD_REQUEST_DATA_ERR", "组装请求参数失败"),
//    OPEN_REQUIRE_ERR("OPEN_REQUIRE_ERR", "开户申请前，请先完成影印件采集、绑定银行卡账户"),
//    REQ_APPLY_ID_REPEAT("REQ_APPLY_ID_REPEAT", "开户申请流水号重复"),
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//    PACK_APPLY_PARAMS_ERROR("PACK_APPLY_PARAMS_ERROR", "发送进件请求至外部账户系统，请求数据处理失败"),
//    APPLY_REPEAT("APPLY_REPEAT", "重复进件交易"),
//    APPLY_SUCCESS("APPLY_SUCCESS", "进件交易已成功处理"),
//    MOBILE_VERIFY_FAIL("MOBILE_VERIFY_FAIL", "手机号验证失败"),
//
//    IDCARD_COPY_EMPTY("IDCARD_COPY_EMPTY", "请上传身份证人像面照片"),
//    IDCARD_NATIONAL_EMPTY("IDCARD_NATIONAL_EMPTY", "请上传身份证国徽面照片"),
//    UPLOAD_IMG_FAIL("UPLOAD_IMG_FAIL", "进件图片文件上传失败"),
//    UNKNOWN_APPLY_ERROR("UNKNOWN_APPLY_ERROR", "进件发生未知异常，请重试"),
//    HANDLER_APPLY_RESULT_ERROR("HANDLER_APPLY_RESULT_ERROR", "进件结果更新处理异常"),
//    BUSINESS_LICENSE_EMPTY("BUSINESS_LICENSE_EMPTY", "请上传营业执照扫描件图片"),
//    LEGALPERSON_IDCARD_NATIONAL_EMPTY("LEGALPERSON_IDCARD_NATIONAL_EMPTY", "请上传联系人身份证国徽面照片"),
//    LEGALPERSON_IDCARD_COPY_EMPTY("LEGALPERSON_IDCARD_COPY_EMPTY", "请上传联系人身份证人像面照片"),
//    FILESYS_GET_IMG_FAIL("FILESYS_GET_IMG_FAIL", "文件服务器系统，读取图片文件失败"),
//
//    REQUEST_ACCT_NET_ERROR("REQUEST_ACCT_NET_ERROR", "发送记账请求，至云直通外部账户系统失败，请检查网络"),
//    REQUEST_ACCT_PARAMS_ERROR("REQUEST_ACCT_PARAMS_ERROR", "发送记账请求，至云直通外部账户系统失败，请检查请求参数"),
//
//    ACCT_LOG_NO_EXIST("ACCT_LOG_NO_EXIST", "支付记账流水不存在"),
//    ACCT_REFUND_LOG_NO_EXIST("ACCT_REFUND_LOG_NO_EXIST", "退款下账流水不存在"),
//    APPLY_LOG_NO_EXIST("APPLY_LOG_NO_EXIST", "用户进件流水记录不存在"),
//    WITHDRAWALS_LOG_NO_EXIST("WITHDRAWALS_LOG_NO_EXIST", "提现记账流水不存在"),
//    ORIGINAL_ACCT_LOG_NO_EXIST("ORIGINAL_ACCT_LOG_NO_EXIST", "原支付记账流水不存在"),
//    ORIGINAL_ACCT_LOG_NOT_CONGFIRM("ORIGINAL_ACCT_LOG_NOT_CONGFIRM", "原支付记账流水交易未成功，无法进行确认操作"),
//    ACCT_LOG_IS_CONGFIRM("ACCT_LOG_IS_CONGFIRM", "交易已成功完成担保确认"),
//
//
//    REFUND_ACCOUNT_SUCCESS("REFUND_ACCOUNT_SUCCESS", "退款下账已处理成功，不可重复发起"),
//    REFUND_ACCOUNT_AMT_NOT_EQUALS("REFUND_ACCOUNT_AMT_NOT_EQUALS", "再次发起退款下账，金额不一致"),
//    REFUND_ACCOUNT_AMT_MAX("REFUND_ACCOUNT_AMT_MAX", "请求退款金额，大于原交易金额"),
//    REFUND_ACCOUNT_ALLOCATION_EXECUTE("REFUND_ACCOUNT_ALLOCATION_EXECUTE", "原记账交易正在执行手续费分账，暂不可发起退款下账"),
//
//    ACCT_LOG_INSERT_FAILD("ACCT_LOG_INSERT_FAILD", "提现记账流水创建失败"),
//    REFUND_ACCT_LOG_INSERT_FAILD("REFUND_ACCT_LOG_INSERT_FAILD", "退款下账流水创建失败"),
//    ORIGINAL_ACCTRECHARGE_LOG_NO_EXIST("ORIGINAL_ACCTRECHARGE_LOG_NO_EXIST", "查询商户原记账流水不存在"),
//    ORIGINAL_ACCT_LOG_NOT_REFUND("ORIGINAL_ACCT_LOG_NOT_REFUND", "原记账流水交易状态失败，无法进行退款操作"),
//    ORIGINAL_ACCT_LOG_ALREADY_REFUND("ORIGINAL_ACCT_LOG_ALREADY_REFUND", "原记账流水已经完成退款操作"),
//    PARTIAL_REFUND_NOT_SUPPORTED("PARTIAL_REFUND_NOT_SUPPORTED", "暂不支持部分退款，请全额退款"),
//    GUARANTEE_CONFIRM_ALREADY_SUCCESS("GUARANTEE_CONFIRM_ALREADY_SUCCESS", "担保确认已处理成功"),
//
//    REQID_IS_REPEAT("REQID_IS_REPEAT", "申请编号重复"),
//    WITHDRAWALS_REQID_IS_REPEAT("WITHDRAWALS_REQID_IS_REPEAT", "提现请求订单号重复"),
//    WITHDRAWALS_ALREADY_SUCCESS("GUARANTEE_CONFIRM_ALREADY_SUCCESS", "提现交易已处理成功"),
//    WITHDRAWALS_AMT_NOT_EQUALS("WITHDRAWALS_AMT_NOT_EQUALS", "再次发起提现交易金额不一致"),
//    SEETLEACCT_NO_EXIST("SEETLEACCT_NO_EXIST", "绑定银行账户不存在"),
//    WITHDRAWALS_AMT_EXCEED_BOUNDS("WITHDRAWALS_AMT_EXCEED_BOUNDS", "提现金额超出电子账簿允许提现金额界限"),
//    BALANCE_AMT_NOT_ENOUGH("BALANCE_AMT_NOT_ENOUGH", "电子账簿余额不足"),
//
//    ACCT_LOG_ALREADY_SUCCESS("ACCT_LOG_ALREADY_SUCCESS", "已成功完成记账"),
//    ACCT_TOTAL_AMMT_DIFF("ACCT_TOTAL_AMMT_DIFF", "请求记账总金额与记账流水不匹配"),
//
//    PLAT_NOT_INCOME("PLAT_NOT_INCOME", "退款金额不得大于当日支付金额"),
//
//    BALANCE_REQUEST_NET_ERROR("BALANCE_REQUEST_NET_ERROR", "发送电子账簿查询请求，至云直通外部账户系统失败，请检查网络"),
//    ;
//
//    private String code;
//    private String msg;
//
//    AcctBizError(String code, String name) {
//        this.code = code;
//        this.msg = name;
//    }
//
//    @Override
//    public String getCode() {
//        return code;
//    }
//
//    @Override
//    public String getMsg() {
//        return msg;
//    }
//}
