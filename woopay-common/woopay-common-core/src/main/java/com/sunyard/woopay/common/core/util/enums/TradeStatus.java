package com.sunyard.woopay.common.core.util.enums;/**
 * Created by L470 on 2018/8/2.
 */

/**
 * @Description 交易状态枚举
 * @Author caodaoqiang
 * @Date 2018/8/2 16:57
 * @Version 1.0
 */
public enum TradeStatus {

    /**
     * 未知
     */
    TRADE_STATU_UNKNOW("I"),

    /**
     * 成功
     */
    TRADE_STATU_SUCCESS("S"),

    /**
     * 失败
     */
    TRADE_STATU_FAIL("F"),

    /**
     * 已撤销
     */
    TRADE_STATU_REVERSE("X"),

    /**
     * 已关闭
     */
    TRADE_STATU_CLOSE("C"),

    /**
     * 支付中
     */
    TRADE_STATU_USERPAYING("P");

    private String code;

    TradeStatus(String code) {
        this.code = code;
    }

    public String value(){
        return code;
    }
}
