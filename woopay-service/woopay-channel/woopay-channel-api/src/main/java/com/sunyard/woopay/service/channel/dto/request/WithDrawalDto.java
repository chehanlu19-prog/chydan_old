package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName WithDrawalDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 提现请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:03
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "提现请求参数")
public class WithDrawalDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "交易流水号")
    private String txSN;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "确权方式")
    private String acceptanceConfirmType;
    @ApiModelProperty(value = "已绑定银行账户流水号")
    private String bindingTxSN;
    @ApiModelProperty(value = "提现金额")
    private String amount;
    @ApiModelProperty(value = "到账类型，10：T+1(下一个工作日到),20:D0")
    private String arrivalType;
    @ApiModelProperty(value = "后台通知地址")
    private String noticeURL;
    @ApiModelProperty(value = "备注")
    private String remark;
}
