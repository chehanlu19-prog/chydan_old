package com.sunyard.woopay.data.builder;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.data.entity.OrderLogFund;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Nemo
 * @description 资金操作订单构造器
 * @createTime 2021/12/18 8:43
 */
public class OrderLogFundBuilder extends OrderLogFund {

    private OrderLogFundBuilder() {
        super();
    }

    /**
     * 实例化构造器
     *
     * @return
     */
    private static OrderLogFundBuilder instance() {
        return new OrderLogFundBuilder();
    }

    /**
     * 实例化构造器并初始化数据
     *
     * @return
     */
    public static OrderLogFundBuilder init() {
        return instance().currency("CNY").orderStatus("0").orderStatusDesc("已下单")
                .fundStatus("0").reconStatus("0").deletedFlag("0").createdTime(LocalDateTime.now()).acctStatus("0");
    }

    /**
     * 订单号
     *
     * @param orderId
     * @return
     */
    public OrderLogFundBuilder orderId(String orderId) {
        this.setOrderId(orderId);
        return this;
    }

    /**
     * 外部订单号
     *
     * @param outOrderId
     * @return
     */
    public OrderLogFundBuilder outOrderId(String outOrderId) {
        this.setOutOrderId(outOrderId);
        return this;
    }

    /**
     * 操作类型
     *
     * @param actionType
     * @return
     */
    public OrderLogFundBuilder actionType(String actionType) {
        this.setActionType(actionType);
        return this;
    }

    /**
     * 请求日期
     *
     * @param requestDate
     * @return
     */
    public OrderLogFundBuilder requestDate(String requestDate) {
        this.setRequestDate(requestDate);
        return this;
    }

    /**
     * 请求时间
     *
     * @param requestTime
     * @return
     */
    public OrderLogFundBuilder requestTime(String requestTime) {
        this.setRequestTime(requestTime);
        return this;
    }

    /**
     * 所属源类型
     *
     * @param blngSrcTp
     * @return
     */
    public OrderLogFundBuilder blngSrcTp(String blngSrcTp) {
        this.setBlngSrcTp(blngSrcTp);
        return this;
    }

    /**
     * 所属源编号
     *
     * @param blngSrcId
     * @return
     */
    public OrderLogFundBuilder blngSrcId(String blngSrcId) {
        this.setBlngSrcId(blngSrcId);
        return this;
    }

    /**
     * 账户号
     *
     * @param acctNo
     * @return
     */
    public OrderLogFundBuilder acctNo(String acctNo) {
        this.setAcctNo(acctNo);
        return this;
    }

    /**
     * 账簿类型
     *
     * @param bookType
     * @return
     */
    public OrderLogFundBuilder bookType(String bookType) {
        this.setBookType(bookType);
        return this;
    }

    /**
     * 账簿号
     *
     * @param bookNo
     * @return
     */
    public OrderLogFundBuilder bookNo(String bookNo) {
        this.setBookNo(bookNo);
        return this;
    }

    /**
     * 操作金额
     *
     * @param actionAmt
     * @return
     */
    public OrderLogFundBuilder actionAmt(BigDecimal actionAmt) {
        this.setActionAmt(actionAmt);
        return this;
    }

    /**
     * 手续费金额
     *
     * @param feeAmt
     * @return
     */
    public OrderLogFundBuilder feeAmt(BigDecimal feeAmt) {
        this.setFeeAmt(feeAmt);
        return this;
    }

    /**
     * 绑定银行账户编号
     *
     * @param bkAcctId
     * @return
     */
    public OrderLogFundBuilder bkAcctId(String bkAcctId) {
        this.setBkAcctId(bkAcctId);
        return this;
    }

    /**
     * 银行账户号
     *
     * @param bkAcctNo
     * @return
     */
    public OrderLogFundBuilder bkAcctNo(String bkAcctNo) {
        this.setBkAcctNo(bkAcctNo);
        return this;
    }

    /**
     * 币种
     *
     * @param currency
     * @return
     */
    public OrderLogFundBuilder currency(String currency) {
        this.setCurrency(currency);
        return this;
    }

    /**
     * 订单状态
     *
     * @param orderStatus
     * @return
     */
    public OrderLogFundBuilder orderStatus(String orderStatus) {
        this.setOrderStatus(orderStatus);
        return this;
    }

    /**
     * 订单状态描述
     *
     * @param orderStatusDesc
     * @return
     */
    public OrderLogFundBuilder orderStatusDesc(String orderStatusDesc) {
        this.setOrderStatusDesc(orderStatusDesc);
        return this;
    }

    /**
     * 资金状态 0-默认未冻结  1-已冻结  该字段用于提现
     *
     * @param fundStatus
     * @return
     */
    public OrderLogFundBuilder fundStatus(String fundStatus) {
        this.setFundStatus(fundStatus);
        return this;
    }

    /**
     * 操作来源
     *
     * @param operatorSource
     * @return
     */
    public OrderLogFundBuilder operatorSource(String operatorSource) {
        this.setOperatorSource(operatorSource);
        return this;
    }

    /**
     * 操作者编号
     *
     * @param operatorId
     * @return
     */
    public OrderLogFundBuilder operatorId(String operatorId) {
        this.setOperatorId(operatorId);
        return this;
    }

    /**
     * 操作者名称
     *
     * @param operatorName
     * @return
     */
    public OrderLogFundBuilder operatorName(String operatorName) {
        this.setOperatorName(operatorName);
        return this;
    }

    /**
     * 对账状态
     *
     * @param reconStatus
     * @return
     */
    public OrderLogFundBuilder reconStatus(String reconStatus) {
        this.setReconStatus(reconStatus);
        return this;
    }

    /**
     * 对账日期
     *
     * @param reconDate
     * @return
     */
    public OrderLogFundBuilder reconDate(String reconDate) {
        this.setReconDate(reconDate);
        return this;
    }

    /**
     * 创建时间
     *
     * @param createdTime
     * @return
     */
    public OrderLogFundBuilder createdTime(LocalDateTime createdTime) {
        this.setCreatedTime(createdTime);
        this.setUpdatedTime(createdTime);
        return this;
    }

    /**
     * 更新时间
     *
     * @param updatedTime
     * @return
     */
    public OrderLogFundBuilder updatedTime(LocalDateTime updatedTime) {
        this.setUpdatedTime(updatedTime);
        return this;
    }

    /**
     * 删除标识
     *
     * @param deletedFlag
     * @return
     */
    public OrderLogFundBuilder deletedFlag(String deletedFlag) {
        this.setDeletedFlag(deletedFlag);
        return this;
    }

    /**
     * 备注
     *
     * @param remark
     * @return
     */
    public OrderLogFundBuilder remark(String remark) {
        this.setRemark(remark);
        return this;
    }

    /**
     * 提现方式
     *
     * @param withdrawType
     * @return
     */
    public OrderLogFundBuilder reserve1(String withdrawType) {
        this.setReserve1(withdrawType);
        return this;
    }

    /**
     * 记账状态
     *
     * @param acctStatus
     * @return
     */
    public OrderLogFundBuilder acctStatus(String acctStatus) {
        this.setAcctStatus(acctStatus);
        return this;
    }

    public OrderLogFundBuilder bankId(String bankId) {
        this.setBankId(bankId);
        return this;
    }

    public OrderLogFundBuilder bankAccountType(String bankAccountType) {
        this.setBankAccountType(bankAccountType);
        return this;
    }

    public OrderLogFundBuilder payerId(String payerId) {
        this.setPayerId(payerId);
        return this;
    }

    public OrderLogFundBuilder payerName(String payerName) {
        this.setPayerName(payerName);
        return this;
    }

    public OrderLogFundBuilder cashierId(String cashierId) {
        this.setCashierId(cashierId);
        return this;
    }

    public OrderLogFundBuilder cashierName(String cashierName) {
        this.setCashierName(cashierName);
        return this;
    }


    /**
     * 构造函数
     *
     * @return
     */
    public OrderLogFund build() {
        return BeanUtils.copyProperties(this, OrderLogFund.class);
    }
}
