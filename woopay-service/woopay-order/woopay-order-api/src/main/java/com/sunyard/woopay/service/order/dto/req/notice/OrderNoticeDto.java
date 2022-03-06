package com.sunyard.woopay.service.order.dto.req.notice;

import com.sunyard.woopay.common.core.dto.BaseReqContentDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author ：hwx
 * @date ：Created in 2022/2/17 14:07
 * @description：
 * @modified By：
 * @version:
 */

@Data
public class OrderNoticeDto  implements BaseReqContentDto {
    @ApiModelProperty("订单标题")
    private String subject;

    @ApiModelProperty("订单总金额")
    private BigDecimal sumAmt;

    @ApiModelProperty("订单应付金额")
    private BigDecimal orderPayAmt;

    @ApiModelProperty("商户号")
    private String merchantId;

    @ApiModelProperty("收款账簿号")
    private String inAcctno;

    @ApiModelProperty("商户名称")
    private String merchantName;

    @ApiModelProperty("禁用分期标识")
    private String disableStg;

    @Override
    public void validateParam() {
        OrderException.isEmpty("订单标题",subject);
        OrderException.isEmpty("商户号",merchantId);
        OrderException.isEmpty("商户名称",merchantName);
        OrderException.isEmpty("禁用分期标识",disableStg);
        if(this.sumAmt.compareTo(new BigDecimal(0))<=0){
            throw OrderException.ORDER_SUN_AMT_ILLEGAL;
        }
        if(this.orderPayAmt.compareTo(new BigDecimal(0))<=0){
            throw OrderException.ORDER_PAY_AMT_ILLEGAL;
        }
    }
}
