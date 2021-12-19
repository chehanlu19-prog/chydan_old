package com.sunyard.woopay.data.po;

import com.baomidou.mybatisplus.annotation.TableId;
import com.sunyard.woopay.data.entity.OrderLogFund;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Nemo
 * @description 资金操作订单扩展po
 * @createTime 2021/12/19 10:00
 */
@Data
public class OrderLogFundPo extends OrderLogFund {

    /**
     * 支付通道流水号
     */
    @TableId
    @ApiModelProperty(value = "支付通道流水号")
    private String galleryOrderId;


    /**
     * 订单类别
     */
    @ApiModelProperty(value = "订单类别")
    private String orderType;


    /**
     * 交易状态
     */
    @ApiModelProperty(value = "交易状态")
    private String trxStatus;

    /**
     * 返回码
     */
    @ApiModelProperty(value = "返回码")
    private String respCode;

    /**
     * 返回描述
     */
    @ApiModelProperty(value = "返回描述")
    private String respMsg;

}
