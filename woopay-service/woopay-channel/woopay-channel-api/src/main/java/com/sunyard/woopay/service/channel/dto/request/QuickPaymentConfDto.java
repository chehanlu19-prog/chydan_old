package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName QuickPaymentConfDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 快捷支付确认（短信验证）请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 11:07
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "快捷支付确认（短信验证）请求参数")
public class QuickPaymentConfDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "支付流水号")
    private String txSN;
    @ApiModelProperty(value = "卡背面三位数字")
    private String cVN2;
    @ApiModelProperty(value = "有效期")
    private String validateDate;
    @ApiModelProperty(value = "短信验证码")
    private String smsValidationCode;
}
