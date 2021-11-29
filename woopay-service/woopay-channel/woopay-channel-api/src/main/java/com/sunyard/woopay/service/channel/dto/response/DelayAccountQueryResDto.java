package com.sunyard.woopay.service.channel.dto.response;

import com.sunyard.woopay.service.channel.dto.request.SplitItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

/**
 * @ClassName DelayAccountQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 15:30
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "延迟分账查询响应参数")
public class DelayAccountQueryResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "延迟分账交易流水号")
    private String txSN;
    @ApiModelProperty(value = "")
    private String paymentTxSN;
    @ApiModelProperty(value = "支付总金额，单位：分")
    private String amount;
    @ApiModelProperty(value = "机构编号")
    private String availableSplitAmount;
    @ApiModelProperty(value = "分账状态:10=处理中 20=成功 30=失败")
    private String status;
    @ApiModelProperty(value = "收款用户手续费总金额，单位：分")
    private String sumPayeeFee;
    @ApiModelProperty(value = "分账响应代码")
    private String responseCode;
    @ApiModelProperty(value = "分账响应消息")
    private String responseMessage;
    @ApiModelProperty(value = "分账结算域")
    private ArrayList<SplitItem> sourceSplitItems;

}
