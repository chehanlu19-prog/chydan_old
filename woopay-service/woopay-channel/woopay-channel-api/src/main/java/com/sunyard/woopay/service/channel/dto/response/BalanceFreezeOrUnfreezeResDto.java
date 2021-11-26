package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName BalanceFreezeOrUnfreezeResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:29
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "余额冻结/解冻响应参数")
public class BalanceFreezeOrUnfreezeResDto {

    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "金额")
    private String amount;
    /**
     * 交易状态：
     * 20=处理中
     * 30=成功
     * 40=失败
     */
    @ApiModelProperty(value = "交易状态")
    private String status;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
