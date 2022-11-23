package com.sunyard.woopay.exchange.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/22 14:56
 * @description：还款订单信息dto
 * @modified By：
 * @version: 1.0
 */
@Data
public class RepayOrderInfoDto {
    /**
     * 外部订单号
     */
    @ApiModelProperty(value="外部订单号")
    private String outOrderId;

    /**
     * 平台订单号
     */
    @ApiModelProperty(value="平台订单号")
    private String orderId;

    /**
     * 订单标题
     */
    @ApiModelProperty(value="支付类型")
    private String bizType;

    /**
     * 业务渠道
     */
    @ApiModelProperty(value="业务渠道")
    private String bizChannel;

    /**
     * 业务渠道
     */
    @ApiModelProperty(value="订单总金额")
    private BigDecimal paySumAmt;

	/**
	 * 订单实付金额
	 */
	@ApiModelProperty(value="订单实付金额")
	private BigDecimal actualPayAmt;

    /**
     * 订单总金额
     */
    @ApiModelProperty(value="订单第一次支付金额")
    private BigDecimal payAmt;

    /**
     * 订单应付金额
     */
    @ApiModelProperty(value="订单支付时间")
    private String orderPayTime;

    /**
     * 订单状态
     */
    @ApiModelProperty(value = "订单状态")
    private String orderStatus;

    /**
     * 子订单条数
     */
    @ApiModelProperty(value = "还款状态")
    private String repayStatus;

    /**
     * 商户编号
     */
    @ApiModelProperty(value="商户编号")
    private String merchantId;

    private List<GoodInfo> goodInfoList;

    @ApiModelProperty(value = "还款计划列表")
    private List<RepayPlanDtoList> repayPlanList;

    @Data
    public static class RepayPlanDtoList{
        /**
         * 还款计划编号
         */
        @ApiModelProperty(value="还款计划编号")
        private String repayPlanId;
        /**
         * 支付订单编号
         */
        @ApiModelProperty(value="支付订单编号")
        private String payOrderId;
        /**
         * 客户编号
         */
        @ApiModelProperty(value="客户编号")
        private String customerId;
        /**
         * 资方编号
         */
        @ApiModelProperty(value="资方编号")
        private String funderId;
        /**
         * 币种
         */
        @ApiModelProperty(value="币种")
        private String currency;
        /**
         * 计划还款日期
         */
        @ApiModelProperty(value="计划还款日期")
        private String planRepayDate;
        /**
         * 计划还款金额
         */
        @ApiModelProperty(value="计划还款金额")
        private String planRepayAmt;
        /**
         * 当前期数
         */
        @ApiModelProperty(value="当前期数")
        private String currentDay;
        /**
         * 逾期天数
         */
        @ApiModelProperty(value="逾期天数")
        private String overdueDay;
        /**
         * 逾期金额
         */
        @ApiModelProperty(value="逾期金额")
        private String overdueAmt;
        /**
         * 实际还款日期
         */
        @ApiModelProperty(value="实际还款日期")
        private String actualRepayDate;
        /**
         * 实际还款金额
         */
        @ApiModelProperty(value="实际还款金额")
        private String actualRepayAmt;
        /**
         * 还款状态
         */
        @ApiModelProperty(value="还款状态")
        private String repayStatus;
        /**
         * 借款日期
         */
        @ApiModelProperty(value="借款日期")
        private String borrowDate;

        /**
         * 客户名称
         */
        @ApiModelProperty(value="客户名称")
        private String customerName;

        /**
         * 资方名称
         */
        @ApiModelProperty(value="资方名称")
        private String funderName;

        /**
         * 资方名称
         */
        @ApiModelProperty(value="用户实际还款金额")
        private String customerRepayAmt;
    }
}
