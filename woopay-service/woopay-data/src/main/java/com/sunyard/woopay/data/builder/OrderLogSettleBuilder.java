package com.sunyard.woopay.data.builder;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.data.entity.OrderLogSettle;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Nemo
 * @description 结算单构造器
 * @createTime 2021/12/23 0:14
 */
public class OrderLogSettleBuilder extends OrderLogSettle {
    private OrderLogSettleBuilder() {
        super();
    }

    public static OrderLogSettleBuilder instance() {
        OrderLogSettleBuilder builder = new OrderLogSettleBuilder();
        LocalDateTime now = LocalDateTime.now();
        builder.setCreatedTime(now);
        builder.setUpdatedTime(now);
        builder.setSettleStatus("1");
        builder.setStatusMsg("结算中");
        return builder;
    }

    public OrderLogSettle build() {
        return BeanUtils.copyProperties(this, OrderLogSettle.class);
    }

    /**
     * 日志编号
     */
    public OrderLogSettleBuilder logId(String logId) {
        this.setLogId(logId);
        return this;
    }

    /**
     * 账单日期：yyyyMMdd
     */
    public OrderLogSettleBuilder billDate(String billDate) {
        this.setBillDate(billDate);
        return this;
    }

    /**
     * 机构编号
     */
    public OrderLogSettleBuilder organId(String organId) {
        this.setOrganId(organId);
        return this;
    }

    /**
     * 应结金额
     */
    public OrderLogSettleBuilder shouldSettleAmt(BigDecimal shouldSettleAmt) {
        this.setShouldSettleAmt(shouldSettleAmt);
        return this;
    }

    /**
     * 实结金额
     */
    public OrderLogSettleBuilder actualSettleAmt(BigDecimal actualSettleAmt) {
        this.setActualSettleAmt(actualSettleAmt);
        return this;
    }

    /**
     * 结算日期：yyyyMMdd
     */
    public OrderLogSettleBuilder settleDate(String settleDate) {
        this.setSettleDate(settleDate);
        return this;
    }

    /**
     * 结算时间：HHmmss
     */
    public OrderLogSettleBuilder settleTime(String settleTime) {
        this.setSettleTime(settleTime);
        return this;
    }
}
