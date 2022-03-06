package com.sunyard.woopay.service.order.exception;

import com.sunyard.woopay.common.core.exception.BizException;
import com.sunyard.woopay.common.core.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Description 进件服务异常
 * @Author : hongfu
 * @Date : 2021/3/22 9:30
 * @Version : 1.0
 */
public class OrderException extends BizException {

	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(OrderException.class);

	public static void isEmpty(String name,String value){
		if(StringUtils.isEmpty(value)){
			throw  new OrderException("O10010019", "参数"+name+"不能为空");
		}
	}

	public static void isEmpty(String explain,String name,String value){
		if(StringUtils.isEmpty(value)){
			throw  new OrderException("O10010019", "参数"+explain+"-"+name+"不能为空");
		}
	}

	public static void noLegal(String name,String value){
		throw  new OrderException("O10010020", "参数"+name+"数据格式不正确");
	}

	public static void noLegal(String explain,String name,String value){
		throw  new OrderException("O10010020", "参数"+explain+"-"+name+"数据格式不正确");

	}

	public static final OrderException ORDER_SUN_AMT_ILLEGAL = new OrderException("O10010001", "订单总金额必须大于0");
	public static final OrderException DESCRIPTION_NO_DATA = new OrderException("O10010002", "商品描述不能为空");
	public static final OrderException ORDER_ID_NO_DATA = new OrderException("O10010003", "订单号不能为空");
	public static final OrderException ADJUST_ID_NO_DATA = new OrderException("O100100016", "订单调整号不能为空");
	public static final OrderException SCENES_INFO_NO_DATA = new OrderException("O10010004", "场景信息不能为空");
	public static final OrderException ORDER_INFO_NO_DATA = new OrderException("O10010005", "订单信息不能为空");
	public static final OrderException ADJUST_NO_DATA = new OrderException("O10010006", "调整列表不能为空");
	public static final OrderException AMT_ILLEGAL = new OrderException("O10010007", "金额必须大于0");
	public static final OrderException ORDER_PAY_AMT_ILLEGAL = new OrderException("O10010008", "订单应付金额必须大于0");
	public static final OrderException PAGE_NO_ILLEGAL = new OrderException("O10010009", "查询页数不能为空！");
	public static final OrderException PAGE_SIZE_ILLEGAL = new OrderException("O10010010", "查询笔数不能为空！");

	public static final OrderException REFUND_PROVISION_BALANCE_NOT_ENOUGH = new OrderException("O10010011", "退款备付金余额不足！");
	public static final OrderException QUERY_MCH_ELECBOOK_FAIL = new OrderException("O10010012", "查询商户电子账簿失败！");
	public static final OrderException QUERY_FUNDER_ELECBOOK_FAIL = new OrderException("O10010013", "查询资方电子账簿失败！");
	public static final OrderException QUERY_PLAT_ELECBOOK_FAIL = new OrderException("O10010014", "查询平台电子账簿失败！");
	public static final OrderException ORDER_OR_OUT_ORDER_NO_DATA = new OrderException("O10010015", "订单号和外部订单号不能同时为空！");
	public static final OrderException REFUND_OR_OUT_REFUND_NO_DATA = new OrderException("O10010015", "退款订单号和外部退款订单号不能同时为空！");


	public OrderException(String code, String msgFormat, Object... args) {
		super(code, msgFormat, args);
	}

	public OrderException() {
		super();
	}

	public OrderException(String message) {
		super(message);
	}

	public OrderException(String message, Throwable cause) {
		super(message, cause);
	}

	public OrderException(Throwable cause) {
		super(cause);
	}

	@Override
	public OrderException print() {
		log.info("==>BizException, code:" + this.code + ", msg:" + this.msg);
		return this;
	}
}
