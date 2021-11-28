package com.sunyard.woopay.service.channel.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName BalanceFreezeOrUnfreezeQueryResDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.response
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/25 14:32
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "余额冻结/解冻查询响应参数")
public class BalanceFreezeOrUnfreezeQueryResDto {

    @ApiModelProperty(value = "用户 ID")
    private String userID;
    /**
     * 交易状态：
     * 20=处理中
     * 30=成功
     * 40=失败
     */
    @ApiModelProperty(value = "交易状态")
    private String status;
    @ApiModelProperty(value = "冻结/解冻金额")
    private String amount;
    @ApiModelProperty(value = "原冻结流水号")
    private String freezeTxSN;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "响应代码")
    private String responseCode;
    @ApiModelProperty(value = "响应消息")
    private String responseMessage;
}
