package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName RechargeDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 充值请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:00
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "充值请求参数")
public class RechargeDto {

    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "交易金额 单位：元")
    private String amount;
    @ApiModelProperty(value = "交易失效时间")
    private String expirePeriod;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "回调 URL 地址")
    private String pageURL;
    @ApiModelProperty(value = "备注")
    private String remark;
    /**
     * 网银支付方式选择域
     */
    @ApiModelProperty(value = "银行 ID")
    private String bankID;
    @ApiModelProperty(value = "账户类型：11=个人账户,12=企业账户")
    private String bankAccountType;
}
