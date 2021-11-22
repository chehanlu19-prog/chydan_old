package com.sunyard.woopay.service.channel.cpcn.service;


/**
 * 签名服务
 */
public interface SignService {


    /**
     * 验证签名
     *
     * @param respMessage
     * @param respSignature
     * @return
     * @throws Exception
     */
    boolean verify(String respMessage, String respSignature);

    /**
     * 解密报文
     *
     * @param ciphertext
     * @return
     */
    String decode(String ciphertext) throws Exception;
}
