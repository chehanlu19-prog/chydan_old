package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName OrderColseResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:55
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "订单关闭响应参数")
public class OrderColseResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "订单关闭交易流水号")
    private String txSN;
    @ApiModelProperty(value = "原支付交易流水号")
    private String paymentTxSN;
    @ApiModelProperty(value = "关单状态，10=关单成功，20=关单失败")
    private String status;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
