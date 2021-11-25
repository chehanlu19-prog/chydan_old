package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

/**
 * @ClassName DelayAccountDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 延迟分账请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:15
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "延迟分账请求参数")
public class DelayAccountDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "延迟分账交易流水号")
    private String txSN;
    @ApiModelProperty(value = "原支付交易流水号")
    private String paymentTxSN;
    @ApiModelProperty(value = "本次分账后剩余资金处理方式：1=结算给收款人，2=等待后续分账")
    private String remainFundsProcess;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "分账结算域")
    private ArrayList<SplitItem> splitItemsList;
}
