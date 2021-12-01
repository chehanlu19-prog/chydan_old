package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

/**
 * @ClassName RefundDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 退款请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:12
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "退款请求参数")
public class RefundDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "退款交易流水号")
    private String txSN;
    @ApiModelProperty(value = "原支付交易流水号")
    private String paymentTxSN;
    @ApiModelProperty(value = "原支付交易时间，格式：yyyyMMdd")
    private String sourceTxTime;
    @ApiModelProperty(value = "退款方式,10=退款到用户账户,20=原路退款")
    private String refundWay;
    @ApiModelProperty(value = "退款金额，单位：分，不能大于可退款金额")
    private String amount;
    @ApiModelProperty(value = "撤销金额，单位：分，不能大于可用分账金额")
    private String cancelAmount;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "分账退款结算域")
    private ArrayList<SplitItem> splitItemsList;
	//private String orderNo;
}
