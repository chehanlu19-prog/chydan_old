package com.sunyard.woopay.data.po;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Nemo
 * @description 汇总po
 * @createTime 2021/12/22 23:51
 */
@Data
public class CollectionPo {

    /**
     * 汇总笔数
     */
    private int count;

    /**
     * 汇总金额
     */
    private BigDecimal sumAmt;
}
