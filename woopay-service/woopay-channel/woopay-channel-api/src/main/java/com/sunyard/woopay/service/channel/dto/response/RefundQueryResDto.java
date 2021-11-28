package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName RefundQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 15:22
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "退款查询响应参数")
public class RefundQueryResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "退款流水号")
    private String txSN;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "退款金额，单位：分")
    private String amount;
    @ApiModelProperty(value = "撤销金额,单位：分")
    private String cancelAmount;
    @ApiModelProperty(value = "退款回单流水号")
    private String refundTraceNo;
    @ApiModelProperty(value = "退款结果补充域")
    private String supplementRegion;
    @ApiModelProperty(value = "返还收款用户手续费总金额,单位：分")
    private String returnPayeeUserFee;
    /**
     * 退款状态
     * 10=受理成功
     * 20=退款成功
     * 30=退款失败
     * 40=退票
     */
    @ApiModelProperty(value = "退款状态")
    private String status;
    @ApiModelProperty(value = "退款时间")
    private String responseTime;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
