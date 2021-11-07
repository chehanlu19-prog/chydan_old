package com.sunyard.woopay.service.report.exception;

import com.sunyard.woopay.common.core.exception.BizException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Description 业务校验异常定义
 * @Author daoq.c
 * @Date 2018/8/27 14:32
 * @Version 1.0
 */
public class WoopayRouteBizException extends BizException {

    private static final long serialVersionUID = 1L;
    private static final Logger log = LoggerFactory.getLogger(WoopayRouteBizException.class);

    /**
     * 业务校验
     */
    public static final WoopayRouteBizException BIZ_CONF_NOT_EXIST = new WoopayRouteBizException("BIZ10010001","暂无此业务");
    public static final WoopayRouteBizException BIZ_CONF_STATU_OFF = new WoopayRouteBizException("BIZ10010002","暂未启用该业务");
    public static final WoopayRouteBizException BIZ_CONF_STATU_DELETE = new WoopayRouteBizException("BIZ10010003","该业务已被删除");
    public static final WoopayRouteBizException BIZ_CONF_GATEBANK_NOT_EXIST = new WoopayRouteBizException("BIZ10010004","该网关银行信息不存在");
    public static final WoopayRouteBizException BIZ_CONF_GATEBANK_STATU_OFF = new WoopayRouteBizException("BIZ10010005","该网关银行信息暂不可用");
    public static final WoopayRouteBizException BIZ_CONF_GATEBANK_STATU_DELETE = new WoopayRouteBizException("BIZ10010006","该网关银行信息已被删除");
    public static final WoopayRouteBizException UNKNOW_ERR = new WoopayRouteBizException("BIZ10010007","未知异常");

    /**
     * 商户校验
     */
    public static final WoopayRouteBizException ORG_INFO_QUERY_FAIL = new WoopayRouteBizException("BIZ10020001","商户查找异常");
    public static final WoopayRouteBizException ORG_INFO_NOT_EXIST = new WoopayRouteBizException("BIZ10020002","商户不存在");
    public static final WoopayRouteBizException ORG_INFO_STATU_OFF = new WoopayRouteBizException("BIZ10020003","商户状态不可用");
    public static final WoopayRouteBizException ORG_CODE_NOT_MATCH = new WoopayRouteBizException("BIZ10020004","商户医院机构编码不匹配");

    /**
     * 商户网关配置校验
     */
    public static final WoopayRouteBizException ORG_GATE_CONF_QUERY_FAIL = new WoopayRouteBizException("BIZ10030001","商户网关配置查找异常");
    public static final WoopayRouteBizException ORG_GATE_CONF_NOT_EXIST = new WoopayRouteBizException("BIZ10030002","商户网关配置不存在");
    public static final WoopayRouteBizException ORG_GATE_CONF_OFF = new WoopayRouteBizException("BIZ10030003","商户网关配置状态不可用");

    /**
     * 订单校验
     */
    public static final WoopayRouteBizException ORD_LOG_QUERY_FAIL = new WoopayRouteBizException("BIZ10040001","订单记录查找异常");
    public static final WoopayRouteBizException ORD_LOG_ALREADY_EXIST = new WoopayRouteBizException("BIZ10040002","订单记录已存在");
    public static final WoopayRouteBizException ORD_LOG_CRATE_FAIL = new WoopayRouteBizException("BIZ10040003","订单入库失败");
    public static final WoopayRouteBizException ORD_LOG_STATU_FAIL = new WoopayRouteBizException("BIZ10040004","支付失败订单，不可发起退款");
    public static final WoopayRouteBizException ORD_LOG_STATU_REVERSE = new WoopayRouteBizException("BIZ10040005","已冲正订单，不可发起退款");
    public static final WoopayRouteBizException ORD_LOG_STATU_CLOSE = new WoopayRouteBizException("BIZ10040006","已关闭订单，不可发起退款");
    public static final WoopayRouteBizException ORDAMT_LESS_THAN_REFAMT = new WoopayRouteBizException("BIZ10040007","退款金额，大于订单可退款金额");
    public static final WoopayRouteBizException REF_ORD_LOG_QUERY_FAIL = new WoopayRouteBizException("BIZ10040008","退款订单记录查找异常");
    public static final WoopayRouteBizException ECHO_REF_AMT_NOT_EQUALS = new WoopayRouteBizException("BIZ10040009","重复发起退款，退款金额不一致");
    public static final WoopayRouteBizException ORD_LOG_ALREADY_REVERSE = new WoopayRouteBizException("BIZ10040010","订单状态已撤销");
    public static final WoopayRouteBizException REFUND_SUCCESS = new WoopayRouteBizException("BIZ10040011","订单已完成全部退款");
    public static final WoopayRouteBizException REFAMT_LESS_THAN_ZERO = new WoopayRouteBizException("BIZ100400012","退款金额，必须大于0");
    public static final WoopayRouteBizException ORD_LOG_STATU_UNKNOW = new WoopayRouteBizException("BIZ10040013","支付未知订单，不可发起退款");
    public static final WoopayRouteBizException ORDAMT_MODIFY = new WoopayRouteBizException("BIZ10040014","订单金额篡改，不能重新支付");
    public static final WoopayRouteBizException REF_ORD_LOG_STATU_UNKNOW = new WoopayRouteBizException("BIZ10040015","订单退款处理中");
    public static final WoopayRouteBizException ORD_LOG_NOT_EXIST = new WoopayRouteBizException("BIZ10040016","支付订单记录不存在");
    public static final WoopayRouteBizException ORD_LOG_SUCCESS_NOCANCEL = new WoopayRouteBizException("BIZ10040017","订单已支付成功，请进行退款处理");
    public static final WoopayRouteBizException REQORDID_IS_REPEAT = new WoopayRouteBizException("BIZ10040018","请求订单号重复");
    public static final WoopayRouteBizException REF_REQORDID_IS_REPEAT = new WoopayRouteBizException("BIZ10040018","请求退款订单号重复");
    public static final WoopayRouteBizException ORD_LOG_NOT_CANCEL = new WoopayRouteBizException("BIZ10040019","订单超过撤销时间，不能发起撤销处理");


    public static final WoopayRouteBizException ORD_LOG_NOT_CANCELS = new WoopayRouteBizException("BIZ10040019","订单已完成部分退款，不可撤销，请进行退款处理");


    public static final WoopayRouteBizException AMT_LESS_THAN_ZERO = new WoopayRouteBizException("BIZ100400020","订单金额，必须大于0");

    /**
     * 手续费计算异常
     */
    public static final WoopayRouteBizException CAL_MODE_DEAL_FAIL = new WoopayRouteBizException("BIZ10050001","订单费率公式，计算异常失败");

    /**
     * 路由及路由规则校验
     */
    public static final WoopayRouteBizException ROUTE_INFO_QUERY_FAIL = new WoopayRouteBizException("BIZ10060001","路由查找异常");
    public static final WoopayRouteBizException ROUTE_INFO_NOT_EXIST = new WoopayRouteBizException("BIZ10060002","路由不存在");
    public static final WoopayRouteBizException ROUTE_INFO_STATU_OFF = new WoopayRouteBizException("BIZ10060003","路由状态不可用");
    public static final WoopayRouteBizException ROUTE_RULE_INFO_QUERY_FAIL = new WoopayRouteBizException("BIZ10060004","路由规则查找异常");
    public static final WoopayRouteBizException ROUTE_RULE_INFO_NOT_EXIST = new WoopayRouteBizException("BIZ10060005","路由规则不存在");
    public static final WoopayRouteBizException ROUTE_RULE_INFO_STATU_OFF = new WoopayRouteBizException("BIZ10060006","路由规则状态不可用");

    /**
     * 账户信息校验
     */
    public static final WoopayRouteBizException DTACCT_INFO_QUERY_FAIL = new WoopayRouteBizException("BIZ10070001","账户信息查找异常");
    public static final WoopayRouteBizException DTACCT_INFO_NOT_EXIST = new WoopayRouteBizException("BIZ10070002","账户信息不存在");
    public static final WoopayRouteBizException DTACCT_ACCTBAL_NOT_ENOUGH = new WoopayRouteBizException("BIZ10070003","账户余额不足，暂不可退款");

    // 商户切换校验
    public static final WoopayRouteBizException ORG_CUT_QUERY_FAIL = new WoopayRouteBizException("BIZ10080001","商户切换信息查找异常");

    /**
     * 商户渠道校验
     */
    public static final WoopayRouteBizException ORG_CHN_CONF_QUERY_FAIL = new WoopayRouteBizException("BIZ10090001","商户渠道配置查找异常");
    public static final WoopayRouteBizException ORG_CHN_CONF_NOT_EXIST = new WoopayRouteBizException("BIZ10090002","商户渠道配置不存在");


    public WoopayRouteBizException(String code, String msgFormat, Object... args) {
        super(code, msgFormat, args);
    }

    public WoopayRouteBizException() {
        super();
    }

    public WoopayRouteBizException(String message) {
        super(message);
    }

    public WoopayRouteBizException(String message, Throwable cause) {
        super(message, cause);
    }

    public WoopayRouteBizException(Throwable cause) {
        super(cause);
    }

    @Override
    public WoopayRouteBizException print() {
        log.info("==>WoopayRouteBizException, code:" + this.code + ", msg:" + this.msg);
        return this;
    }

}
