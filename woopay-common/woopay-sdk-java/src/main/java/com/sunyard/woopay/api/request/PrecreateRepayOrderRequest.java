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
     * ip及其他设备信息
     */
    private String devcInfo;

    /**
     * 支付超时时间
     */
    private String overTime;

    /**
     * 客户编号
     */
    private String customerId;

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
    public static class SubRrecreateRepayOrderInfoDto {

        /**
         * 还款计划编号
         */
        private String repayPlanId;
    }
}
