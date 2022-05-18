package com.sunyard.woopay.api.dto;

import lombok.Data;

/**
 * @Description 商品信息
 * @Author : zyf
 * @Date : 2021/12/06 14:13
 * @Version : 1.0
 */
@Data
public class GoodInfo {

    /**
     * 品牌名称
     */
    private String mrchntName;

    /**
     * 商品名称
     */
    private String goodName;

    /**
     * 商品图片
     */
    private String goodImage;

    /**
     * 商品描述
     */
    private String goodDesc;

    /**
     * 商品价格
     */
    private String goodPrice;

    /**
     * 商品数量
     */
    private String quantity ;
}
