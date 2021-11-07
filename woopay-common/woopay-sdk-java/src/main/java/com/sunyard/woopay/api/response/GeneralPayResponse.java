package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @Description
 * @Author : diao.w
 * @Date : 2021/1/19 15:58
 * @Version : 1.0
 */
@Data
public class GeneralPayResponse extends WoopayResponseContent {

    /**
     * 请求订单号
     */
    private String reqOrdId;
    /**
     * 支付订单号
     */
    private String payOrdId;
    /**
     * 收银台链接
     */
    private String cashierUrl;
}
