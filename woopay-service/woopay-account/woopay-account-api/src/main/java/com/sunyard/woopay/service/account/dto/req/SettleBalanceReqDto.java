package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 资金结算
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "资金结算请求DTO")
public class SettleBalanceReqDto implements Serializable,Validate {

    @ApiModelProperty(value="结算编号")
    private String settleId;

    @ApiModelProperty(value="付款电子账簿号")
    private String payBookNo;

    @ApiModelProperty(value="收款电子账簿号")
    private String recvBookNo;

    @ApiModelProperty(value="应结金额")
    private String shouldSettleAmount;

    @ApiModelProperty(value="结算描述")
    private String description;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}