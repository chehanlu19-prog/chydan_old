package com.sunyard.woopay.service.order.dto.req;

import com.sunyard.woopay.service.order.dto.req.OrderInfoDto;
import com.sunyard.woopay.service.order.dto.req.notice.CustomerNoticeDto;
import com.sunyard.woopay.service.order.dto.req.notice.OrderNoticeDto;
import com.sunyard.woopay.service.order.sendMerchant.FunderRequestContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/17 11:24
 * @description：支付结果http通知dto
 * @modified By：
 * @version: 1.0
 */
@Data
@ApiModel
public class NotifyMchPayReqDto implements FunderRequestContent {

    @ApiModelProperty("外部订单号")
    private String outOrderId;

    @ApiModelProperty("平台订单号")
    private String orderId;

    @ApiModelProperty("客户信息")
    private CustomerNoticeDto customerInfo;

    @ApiModelProperty("订单信息")
    private OrderNoticeDto orderInfo;

    @ApiModelProperty("订单状态:1 待支付 2 支付中 3 支付成功 4 支付失败 5 已关闭 6 已退款")
    private String orderStatus;

    @ApiModelProperty("对账单日期 yyyyMMdd")
    private String billDate;

    @ApiModelProperty("订单创建时间")
    private String createdTime;

    @ApiModelProperty("订单支付时间")
    private String orderPayTime;

    @ApiModelProperty("通知地址")
    private String notifyUrl;


    @Override
    public String getTxnCode() {
        return "2003";
    }

    @Override
    public String getUrl() {
        return null;
    }

    @Override
    public Class getResponseClass() {
        return null;
    }

    @Override
    public void validateParam() {
    }
}
