package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.dto.*;
import com.sunyard.woopay.api.response.PrecreatePayOrderResponse;
import com.sunyard.woopay.api.response.PrecreateStaticPayOrderResponse;
import lombok.Data;

import java.util.List;

/**
 * @ClassName PrecreatePayOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 静态码订单预创建
 * @Company: 杭州信雅达科技有限公司
 *@Author: hwx
 * @Date: 2022/01/10
 * @Version: V1.0
 */
@Data
public class PrecreateStaticPayOrderRequest implements WoopayRequestContent<PrecreateStaticPayOrderResponse> {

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
    private DevcInfo devcInfo;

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
    private PrecreatePayOrderReqOrderInfoDto orderInfo;

    /**
     * 商品信息
     */
    private List<GoodInfo> goodInfoList;

    /**
     * 商户备用字段
     */
    private MerchantRemarkDto merchantRemark;

    /**
     * 场景信息
     */
    private ScenesInfoDto scenesInfo;


	private PromotionInfoDto promotionInfo;

    @Override
    public String getTxnCode() {
        return "2105";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/static/precreate";
    }

    @Override
    public Class<PrecreateStaticPayOrderResponse> getResponseClass() {
        return PrecreateStaticPayOrderResponse.class;
    }

    @Override
    public void validateParam() {

    }
}
