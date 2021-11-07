package com.sunyard.woopay.service.channel.cpcn.service;


import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;

/**
 * 签名服务
 */
public interface SignService {

    /**
     * 生成报文及签名
     *
     * @param message
     * @return
     */
    InteractionDto sign(String message) throws Exception;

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
     * @param ciphertext
     * @return
     */
    String decode(String ciphertext) throws Exception;


    /**
     * 加密报文
     * @param plaintext
     * @return
     */
    String encode(String plaintext)throws Exception;
}
