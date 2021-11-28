package com.sunyard.woopay.service.channel.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName BalanceFreezeOrUnfreezeDto
 * @PACKAGE_NAME: com.sunyard.woopay.service.channel.dto.request
 * @Description: 余额冻结/解冻请求参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/11/24 10:08
 * @Version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "余额冻结/解冻请求参数")
public class BalanceFreezeOrUnfreezeDto {

    @ApiModelProperty(value = "机构编号")
    private String institutionID;
    @ApiModelProperty(value = "用户 ID")
    private String userID;
    @ApiModelProperty(value = "确权方式")
    private String acceptanceConfirmType;
    @ApiModelProperty(value = "机构编号")
    private String operationType;
    @ApiModelProperty(value = "冻结/解冻交易流水号")
    private String txSN;
    @ApiModelProperty(value = "原冻结流水号/冻结业务的交易流水号")
    private String freezeTxSN;
    @ApiModelProperty(value = "原支付订单号")
    private String sourceTxSN;
    @ApiModelProperty(value = "金额")
    private String amount;
    @ApiModelProperty(value = "备注")
    private String remark;
}
