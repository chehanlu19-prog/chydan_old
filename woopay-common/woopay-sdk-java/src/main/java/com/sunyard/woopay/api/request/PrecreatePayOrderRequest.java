package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.dto.*;
import com.sunyard.woopay.api.response.PrecreatePayOrderResponse;
import lombok.Data;

import java.util.List;

/**
 * @ClassName PrecreatePayOrderRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 支付订单预创建
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/1 15:52
 * @Version: V1.0
 */
@Data
public class PrecreatePayOrderRequest implements WoopayRequestContent<PrecreatePayOrderResponse> {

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

	/**
	 * 商品数量
	 */
	private String quantity;

    @Override
    public String getTxnCode() {
        return "2001";
    }

    @Override
    public String getUrl() {
        return "/exchange/order/pay/precreate";
    }

    @Override
    public Class<PrecreatePayOrderResponse> getResponseClass() {
        return PrecreatePayOrderResponse.class;
    }

    @Override
    public void validateParam() {

    }
}
