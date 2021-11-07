package com.sunyard.woopay.api;

/**
 * @Description 统一请求业务数据基类
 * @Author : diao.w
 * @Date : 2021/1/19 11:10
 * @Version : 1.0
 */
public interface WoopayRequestContent<T extends WoopayResponseContent> extends Validate {

    /**
     * 获取交易码
     *
     * @return
     */
    String getTxnCode();

    /**
     * 获取交易url
     * @return
     */
    String getUrl();

    /**
     * 转换应答报文数据
     * @param
     * @return
     */
    Class<T> getResponseClass();

    @Override
    default void validateParam() {
    }
}
