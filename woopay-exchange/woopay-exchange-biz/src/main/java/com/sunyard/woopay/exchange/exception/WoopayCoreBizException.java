package com.sunyard.woopay.exchange.exception;

import com.sunyard.woopay.common.core.exception.BizException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Description
 * @Author : daoq.c
 * @Date : 2021/2/2 14:30
 * @Version : 1.0
 */
public class WoopayCoreBizException extends BizException {

	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(WoopayCoreBizException.class);

	//业务异常
	public static final WoopayCoreBizException ORDER_DATA_QUERY_ERRROR = new WoopayCoreBizException("ORD10010001", "订单数据查找异常");
	public static final WoopayCoreBizException NO_ORDER_DATA_ERRROR = new WoopayCoreBizException("ORD10010002", "请求订单数据不存在");
	public static final WoopayCoreBizException DIF_ORDER_AMT_ERRROR = new WoopayCoreBizException("ORD10010003", "请求订单金额不一致");
	public static final WoopayCoreBizException ORDER_DATA_INSERT_ERRROR = new WoopayCoreBizException("ORD10010004", "下单数据入库发生异常");
	public static final WoopayCoreBizException REQ_ORDID_IS_REPEAT = new WoopayCoreBizException("ORD10010005","请求订单号重复");
	public static final WoopayCoreBizException ORDER_STATUS_ERRROR = new WoopayCoreBizException("ORD10010005","订单状态不支持撤单");

	public static final WoopayCoreBizException PAY_AUTH_QUERY_ERRROR = new WoopayCoreBizException("AUTH10010001","支付权限查找异常");
	public static final WoopayCoreBizException PAY_AUTH_QUERY_NO_ERRROR = new WoopayCoreBizException("AUTH10010002","支付权限不存在");


	public WoopayCoreBizException(String code, String msgFormat, Object... args) {
		super(code, msgFormat, args);
	}

	public WoopayCoreBizException() {
		super();
	}

	public WoopayCoreBizException(String message) {
		super(message);
	}

	public WoopayCoreBizException(String message, Throwable cause) {
		super(message, cause);
	}

	public WoopayCoreBizException(Throwable cause) {
		super(cause);
	}

	@Override
	public WoopayCoreBizException print() {
		log.info("==>WoopayCoreBizException, code:" + this.code + ", msg:" + this.msg);
		return this;
	}
}
