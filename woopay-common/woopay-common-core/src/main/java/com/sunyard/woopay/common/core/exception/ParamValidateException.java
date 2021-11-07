package com.sunyard.woopay.common.core.exception;

import com.sunyard.woopay.common.core.util.enums.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Description 统一请求参数校验异常定义
 * @Author : diao.w
 * @Date : 2021/1/26 9:30
 * @Version : 1.0
 */
public class ParamValidateException extends BizException {

	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(ParamValidateException.class);

	// 传递参数合法性校验异常（例如正则长度校验等）
	public static final ParamValidateException BASE64_DECODE_ERROR = new ParamValidateException("40002001", "业务数据BASE64解码失败");
	public static final ParamValidateException BIZCONTENT_NOT_JSON = new ParamValidateException("40002002", "bizConten不是JSON格式");
	public static final ParamValidateException REQ_REF_AMT_ERROR = new ParamValidateException("20010003", "请求退款金额不合法");
	public static final ParamValidateException REQ_DATE_ILL = new ParamValidateException("20010004", "请求日期格式不合法");
	public static final ParamValidateException REQ_TIME_ILL = new ParamValidateException("20010005", "请求时间格式不合法");
	public static final ParamValidateException REQ_DATE_ERROR = new ParamValidateException("20010006", "请求日期数据异常");
	public static final ParamValidateException BIZSYSID_LENGTH_ERROR = new ParamValidateException("20010006", "请求日期数据异常");



	//请求参数非空校验异常
	public static final ParamValidateException ORDER_PAY_NO_REQ_ORD_ID_ERROR = new ParamValidateException("40001001", "请求订单号不能为空");
	public static final ParamValidateException ORDER_PAY_NO_RETURN_URL_ERROR = new ParamValidateException("40001002", "返回地址不能为空");
	public static final ParamValidateException ORDER_PAY_NO_BIZ_TYPE_ERROR = new ParamValidateException("40001003", "业务类型不能为空");
	public static final ParamValidateException ORDER_PAY_NO_TERMINAL_TYPE_ERROR = new ParamValidateException("40001004", "终端类型不能为空");
	public static final ParamValidateException ORDER_PAY_NO_APP_TYPE_ERROR = new ParamValidateException("40001005", "应用类型不能为空");
	public static final ParamValidateException ORDER_PAY_NO_MCH_ORD_ID_ERROR = new ParamValidateException("40001006", "商户请求订单号不能为空");
	public static final ParamValidateException ORDER_PAY_NO_SUBJECT_ERROR = new ParamValidateException("40001007", "订单标题不能为空");
	public static final ParamValidateException ORDER_PAY_NO_DESCRIPTION_ERROR = new ParamValidateException("40001008", "商品描述信息不能为空");
	public static final ParamValidateException ORDER_PAY_NO_ORD_AMT_ERROR = new ParamValidateException("40001009", "订单金额不能为空");
	public static final ParamValidateException ORDER_PAY_NO_SELLER_ID_ERROR = new ParamValidateException("40001010", "收款方用户号不能为空");
	public static final ParamValidateException ORDER_PAY_NO_PAYER_ID_ERROR = new ParamValidateException("40001011", "付款方用户号不能为空");
	public static final ParamValidateException ORDER_PAY_NO_OVER_TIME_ERROR = new ParamValidateException("40001012", "支付超时时间不能为空");
	public static final ParamValidateException ORDER_PAY_ORDERS_ERROR = new ParamValidateException("40001013", "订单信息异常");
	public static final ParamValidateException NO_ALIPAY_USER_ID_ERROR = new ParamValidateException("40001014", "支付宝用户号不能为空");
	public static final ParamValidateException ORDER_REF_NO_REQ_REF_ORD_ID_ERROR = new ParamValidateException("40001015", "请求退款单号不能为空");
	public static final ParamValidateException ORDER_NO_REQ_GUARANT_ORD_ID_ERROR = new ParamValidateException("40001016", "请求确认结算流水号不能为空");
	public static final ParamValidateException REQ_DATA_ERROR = new ParamValidateException("40001017", "商户请求订单号和商户支付订单号不能同时为空");
	public static final ParamValidateException REQ_DATA_NO_REQ_AND_PAY_ORD_ID_ERROR = new ParamValidateException("40001018", "请求订单号和支付订单号不能同时为空");

	//公共参数部分
	public static final PayOrderBizException VERSION_PARAM_IS_NULL = new PayOrderBizException("40001050", "版本号不能为空");
	public static final PayOrderBizException SIGNTYPE_PARAM_IS_NULL = new PayOrderBizException("40001051", "签名方式不能为空");
	public static final PayOrderBizException SIGN_PARAM_IS_NULL = new PayOrderBizException("40001052", "签名串不能为空");
	public static final PayOrderBizException REQDATE_PARAM_IS_NULL = new PayOrderBizException("40001053", "请求日期不能为空");
	public static final PayOrderBizException REQTIME_PARAM_IS_NULL = new PayOrderBizException("40001054", "请求时间不能为空");
	public static final PayOrderBizException BIZSYSId_PARAM_IS_NULL = new PayOrderBizException("40001055", "系统编号不能为空");
	public static final PayOrderBizException TRANSCODE_PARAM_IS_NULL = new PayOrderBizException("40001056", "交易码不能为空");
	public static final PayOrderBizException BIZCONTEN_PARAM_IS_NULL = new PayOrderBizException("40001057", "报文体不能为空");








	public ParamValidateException(String code, String msgFormat, Object... args) {
		super(code, msgFormat, args);
	}

	public ParamValidateException() {
		super();
	}

	public ParamValidateException(String message) {
		super(message);
	}

	public ParamValidateException(String message, Throwable cause) {
		super(message, cause);
	}

	public ParamValidateException(Throwable cause) {
		super(cause);
	}

	public ParamValidateException(ApiError lackSignTransCode) {
	}

	public ParamValidateException print() {
		log.info("==>ParamsValidateException, code:" + this.code + ", msg:" + this.msg);
		return this;
	}
}
