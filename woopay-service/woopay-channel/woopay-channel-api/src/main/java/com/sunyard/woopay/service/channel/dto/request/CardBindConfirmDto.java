package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CardBindConfirmDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 绑卡确认
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 9:36
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "绑卡确认")
public class CardBindConfirmDto {

    @ApiModelProperty(value = "银行账户绑定流水号")
    private String txSN;
    @ApiModelProperty(value = "验证方式，10=短信验证，20=小额打款验证")
    private String verifyWay;
    @ApiModelProperty(value = "短信验证码")
    private String sMSCode;
    @ApiModelProperty(value = "打款金额 单位：元")
    private String amount;
}
