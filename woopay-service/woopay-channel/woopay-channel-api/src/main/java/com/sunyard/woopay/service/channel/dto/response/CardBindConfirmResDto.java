package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CardBindConfirmResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 绑卡确认响应参数
 * @Author: guangw.dang
 * @Date: 2021/11/25 13:57
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "绑卡确认响应参数")
public class CardBindConfirmResDto {

    @ApiModelProperty(value = "打款截止日期")
    private String deadLine;
    @ApiModelProperty(value = "剩余可验证次数")
    private String availableVeriCount;
    /**
     * 状态:
     * 17=待被动打款验证
     * 18=被动已打款待验证
     * 20=处理中
     * 30=成功
     * 40=失败
     */
    @ApiModelProperty(value = "状态")
    private String status;
    /**
     * 线下转账充值开通状态：
     * 10=处理中
     * 20=成功
     * 30=失败
     */
    @ApiModelProperty(value = "线下转账充值开通状态")
    private String transferChargeStatus;
    @ApiModelProperty(value = "响应码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
