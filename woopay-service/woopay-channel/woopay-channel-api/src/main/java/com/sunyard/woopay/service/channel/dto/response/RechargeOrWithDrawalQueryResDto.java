package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName RechargeOrWithDrawalQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:24
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "提现查询响应参数")
public class RechargeOrWithDrawalQueryResDto {

    @ApiModelProperty(value = "原交易流水号")
    private String txSN;
    @ApiModelProperty(value = "金额 单位：元")
    private String amount;
    @ApiModelProperty(value = "交易状态，10=未支付，20=处理中，30=成功，40=失败")
    private String status;
    @ApiModelProperty(value = "响应时间")
    private String responseTime;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
    @ApiModelProperty(value = "绑卡流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "提现方式，0-接口提现，1-商户服务系统提现，2-自动提现")
    private String withdrawalType;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "实际支付卡类型，10=余额，20=借记卡，40=未知")
    private String cardType;

}
