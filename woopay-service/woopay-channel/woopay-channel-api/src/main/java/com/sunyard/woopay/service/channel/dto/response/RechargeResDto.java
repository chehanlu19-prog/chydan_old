package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName RechargeResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:15
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "充值响应参数")
public class RechargeResDto {

    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    @ApiModelProperty(value = "支付金额")
    private String amount;
    /**
     * 交易状态；
     * 10=未支付
     * 20=处理中
     * 30=支付成功
     * 40=支付失败
     * 50=订单关闭
     */
    @ApiModelProperty(value = "交易状态")
    private String status;
    @ApiModelProperty(value = "支付 URL")
    private String eBankPayURL;
    @ApiModelProperty(value = "支付宝微信二维码")
    private String qRCodeURL;
    @ApiModelProperty(value = "支付宝微信二维码图片 URL")
    private String qRImageURL;
    @ApiModelProperty(value = "授权码")
    private String qRAuthCode;
    @ApiModelProperty(value = "支付成功时间")
    private String responseTime;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
    /**
     * 实际支付卡类型：
     * 10=余额
     * 20=借记卡
     * 40=未知
     */
    @ApiModelProperty(value = "实际支付卡类型")
    private String cardType;
}
