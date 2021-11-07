package com.sunyard.woopay.service.message.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/4/15 10:24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageNotifyResult implements Serializable{

    /**
     * 结果
     */
    private boolean result;

    /**
     * 返回信息
     */
    private String returnMessage;
}
