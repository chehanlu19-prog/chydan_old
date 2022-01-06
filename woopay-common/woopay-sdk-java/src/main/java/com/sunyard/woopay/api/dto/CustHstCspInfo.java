package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @author Nemo
 * @description 用户历史消费行为
 * @createTime 2021/12/7 20:00
 */
@Data
public class CustHstCspInfo {

    /**
     * 是否存在历史消费
     */
    private String isExistHisTrans;

    /**
     * 上次消费时间
     */
    private String lastCspTime;

    /**
     * 上次消费方式
     */
    private String lastCspMode;

    /**
     * 年消费频次
     */
    private String annCspCnt;
}
