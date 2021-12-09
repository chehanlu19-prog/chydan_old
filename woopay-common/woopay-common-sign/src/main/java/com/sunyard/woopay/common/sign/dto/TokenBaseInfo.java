package com.sunyard.woopay.common.sign.dto;

import lombok.Data;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/4 15:01
 */
@Data
public class TokenBaseInfo {
    /**
     * 超时时间
     */
    private int activeTime;
}
