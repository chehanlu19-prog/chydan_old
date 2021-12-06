package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.PrecreateRepayOrderResponse;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @ClassName PrecreateRepayOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 还款订单预创建请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/3 16:59
 * @Version: V1.0
 */
@Data
public class PrecreateRepayOrderRequest implements WoopayRequestContent<PrecreateRepayOrderResponse> {

    /**
     * 外部订单号
     */
    private String outOrderId;

    /**
     * 业务渠道
     */
    private String bizChannel;

    /**
     * 支付场景
     */
    private String bizScenes;

    /**
     * ip及其他设备信息
     */
    private String devcInfo;

    /**
     * 返回地址
     */
    private String returnUrl;

    /**
     * 中断地址
     */
    private String quitUrl;

    /**
     * 通知地址
     */
    private String notifyUrl;

    /**
     * 支付超时时间
     */
    private String overTime;

    /**
     * 客户编号
     */
    private String customerId;

    /**
     * 订单信息
     */
    private PrecreateRepayOrderReqOrderInfoDto orderInfo;


    @Override
    public void validateParam() {
        //必输性校验
    }

    @Override
    public String getTxnCode() {
        return "2004";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/repayment/precreate";
    }

    @Override
    public Class<PrecreateRepayOrderResponse> getResponseClass() {
        return PrecreateRepayOrderResponse.class;
    }

    @Data
    public static class PrecreateRepayOrderReqOrderInfoDto {
        /**
         * 订单标题
         */
        private String subject;

        /**
         * 订单总金额
         */
        private BigDecimal sumAmt;

        /**
         * 子订单条数
         */
        private int num;

        /**
         * 子订单列表
         */
        private List<SubRrecreateRepayOrderInfoDto> subOrderList;
    }

    @Data
    public static class SubRrecreateRepayOrderInfoDto {
        /**
         * 外部子订单号
         */
        private String subOutOrdId;

        /**
         * 资方编号
         */
        private String funderId;

        /**
         * 订单金额
         */
        private BigDecimal amt;

        /**
         * 商品描述
         */
        private String description;

        /**
         * 还款原订单号
         */
        private String oriOrderId;

        /**
         * 借据号
         */
        private String iouId;

        /**
         * 还款计划编号
         */
        private String repayPlanId;
    }
}
