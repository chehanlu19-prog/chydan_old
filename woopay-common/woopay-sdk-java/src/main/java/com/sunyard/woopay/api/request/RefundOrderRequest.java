package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.RefundOrderResponse;
import lombok.Data;

/**
 * @ClassName RefundOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 订单退款申请请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 18:26
 * @Version: V1.0
 */
@Data
public class RefundOrderRequest implements WoopayRequestContent<RefundOrderResponse> {

    /**
     * 来源
     */
    private String source;

    /**
     * 操作者编号
     */
    private String operatorId;

    /**
     * 操作者名称
     */
    private String operatorName;

    /**
     * 原支付订单号
     */
    private String orderId;

    /**
     * 原外部支付订单号
     */
    private String outOrderId;

    /**
     * 外部退款订单号
     */
    private String outRfndOrdId;


    /**
     * 通知地址
     */
    private String notifyUrl;


    /**
     * 退款原因
     */
    private String reason;


    @Override
    public String getTxnCode() {
        return "2007";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/refund";
    }

    @Override
    public Class<RefundOrderResponse> getResponseClass() {
        return RefundOrderResponse.class;
    }

    @Override
    public void validateParam() {
        //必输性校验
    }
}
