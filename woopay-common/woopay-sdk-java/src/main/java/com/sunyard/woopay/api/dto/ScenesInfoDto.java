package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @Description 场景信息
 * @Author : zyf
 * @Date : 2021/11/22 10:51:00
 * @Version : 1.0
 */
@Data
public class ScenesInfoDto {

    /**
     * 门店编号
     */
    private String storeId;

    /**
     * 门店名称
     */
    private String storeName;
}
