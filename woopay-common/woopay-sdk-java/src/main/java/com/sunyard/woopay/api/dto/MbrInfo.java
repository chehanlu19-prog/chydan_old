package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @author Nemo
 * @description 会员信息
 * @createTime 2021/12/7 20:02
 */
@Data
public class MbrInfo {

    /**
     * 会员编号
     */
    private String mbrId;

    /**
     * 会员手机号
     */
    private String mbrPhn;

    /**
     * 会员注册时间
     */
    private String mbrRegTime;

    /**
     * 会员最后活跃时间
     */
    private String mbrLastActTime;
}
