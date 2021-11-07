package com.sunyard.woopay.common.core.util.enums;/**
 * Created by L470 on 2018/8/2.
 */

/**
 * @Description 系统状态枚举
 * @Author caodaoqiang
 * @Date 2018/8/2 10:16
 * @Version 1.0
 */
public enum StatusEnum {

    /**
     * 业务控制状态：N-正常，C-关闭
     */
    BIZ_STATU_ON("N"),
    BIZ_STATU_OFF("C"),


    /**
     * 对账状态：I-未对账  S-已对账 D-自动处理
     */
    CHK_STATU_NO("I"),
    CHK_STATU_YES("S"),
    CHK_STATU_HANDLE("D"),


    /**
     * 商户类型 ‘A’ – 通道类商户，使用商户密钥 ‘B’ – 通道类商户，使用代理密钥 ‘C’ – 收银产品类商户，使用商户密钥
     */
    ORG_STATU_BUS("A"),
    ORG_STATU_AGENT("B"),
    ORG_STATU_CASHIER("C"),

    /**
     * 商户状态
     */
    ORG_STATU_ON("N"),
    ORG_STATU_OFF("C"),

    /**
     * 商户密钥状态
     */
    ORG_SIGN_STATU_ON("N"),
    ORG_SIGN_STATU_OFF("C"),

    /**
     * 商户网关业务状态
     */
    ORG_GATE_CONF_STATU_ON("N"),
    ORG_GATE_CONF_STATU_OFF("C"),

    /**
     * 资金类型 ‘CS’ – 现金，现金负债 ‘TG’ – 托管，商户托管资产 ‘PT’ – 积分，积分负债
     */
    CAP_TYPE_CS("CS"),
    CAP_TYPE_TG("TG"),
    CAP_TYPE_PT("PT"),

    /**
     *  退款交易类型   D - 退款
     *                C - 撤销
     */
    REF_TXNTYPE_REFUND("D"),
    REF_TXNTYPE_CANCEL("C"),


    /**
     * 路由状态
     */
    ROUTE_INFO_STATU_ON("N"),
    ROUTE_INFO_STATU_OFF("C"),

    /**
     * 路由规则状态
     */
    ROUTE_RULE_INFO_STATU_ON("N"),
    ROUTE_RULE_INFO_STATU_OFF("C"),
    ;


    private String code;

    StatusEnum(String code) {
        this.code = code;
    }

    public String value(){
        return code;
    }

}
