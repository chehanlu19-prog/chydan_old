package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName CardBindResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 13:49
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "绑卡响应参数")
public class CardBindResDto {

    @ApiModelProperty(value = "打款截止日期；yyyyMMdd")
    private String deadLine;
    @ApiModelProperty(value = "银行账户绑定流水号")
    private String bindingTxSN;
    /**
     * ,10=处理中,15=待短信验证,
     * 17=待被动打款验证,18=被动已打款验证
     * 30=成功,40=失败
     */
    @ApiModelProperty(value = "状态")
    private String status;
    @ApiModelProperty(value = "线下转账充值开通状态：10=处理中,20=成功,30=失败")
    private String transferChargeStatus;
    @ApiModelProperty(value = "响应码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
    @ApiModelProperty(value = "一键绑卡行方跳转地址")
    private String bankRedirctForm;
}
