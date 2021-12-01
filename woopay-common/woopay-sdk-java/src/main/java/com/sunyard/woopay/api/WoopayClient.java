/**
 * Alipay.com Inc. Copyright (c) 2004-2012 All Rights Reserved.
 */
package com.sunyard.woopay.api;

/**
 * @author xin.zh
 */
public interface WoopayClient {

    /**
     * 执行交易
     *
     * @param content
     * @param <T>
     * @return
     */
    <T extends WoopayResponseContent> WoopayResponse<T> execute(WoopayRequestContent<T> content) throws Exception;
}
