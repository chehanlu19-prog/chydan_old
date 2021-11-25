package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName QuickPaymentConfResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:58
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "快捷支付确认（短信验证）响应参数")
public class QuickPaymentConfResDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "支付流水号")
    private String txSN;
    @ApiModelProperty(value = "统一订单号")
    private String orderNo;
    @ApiModelProperty(value = "支付金额，单位：分")
    private String amount;
    @ApiModelProperty(value = "可用分账金额，单位：分")
    private String availableSplitAmount;
    /**
     * 交易状态
     * 20=处理中
     * 30=支付成功
     * 40=支付失败
     * 50=订单关闭
     */
    @ApiModelProperty(value = "交易状态")
    private String status;
    /**
     * 短信验证状态
     * 15=处理中
     * 20=验证码超时
     * 30=验证未通过
     * 40=验证通过
     */
    @ApiModelProperty(value = "短信验证状态")
    private String verifyStatus;
    /**
     * 实际支付银行卡类型：
     * 10=余额
     * 20=借记卡
     * 30=贷记卡
     * 40=其他
     */
    @ApiModelProperty(value = "实际支付银行卡类型")
    private String actualCardType;
    @ApiModelProperty(value = "失效时间")
    private String expireTime;
    @ApiModelProperty(value = "支付成功时间")
    private String responseTime;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
