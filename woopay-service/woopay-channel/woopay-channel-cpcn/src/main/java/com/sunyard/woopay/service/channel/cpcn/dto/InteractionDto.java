package com.sunyard.woopay.service.channel.cpcn.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author Nemo
 * @description 与中金交互DTO
 * @createTime 2021/7/8 20:09
 */
@Data
@AllArgsConstructor
public class InteractionDto {

    /**
     * 报文
     */
    private String message;

    /**
     * 签名
     */
    private String signature;
}
