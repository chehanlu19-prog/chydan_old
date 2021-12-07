package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @Description 商户备用字段
 * @Author : zyf
 * @Date : 2021/12/06 14:22
 * @Version : 1.0
 */
@Data
public class MerchantRemarkDto {

    /**
     * 用户消费行为信息
     */
    private CustHstCspInfo custHstCspInfo;

    /**
     * 会员信息
     */
    private MbrInfo mbrInfo;
}
