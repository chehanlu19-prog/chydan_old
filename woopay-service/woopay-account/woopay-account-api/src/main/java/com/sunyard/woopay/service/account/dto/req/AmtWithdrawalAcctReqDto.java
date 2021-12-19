package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 资金提现
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "资金提现请求DTO")
public class AmtWithdrawalAcctReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="付款电子账簿号")
    private String payElecBookNo;

    @NotNull
    @ApiModelProperty(value="收款电子账簿号")
    private String recvElecBookNo;

    @NotNull
    @ApiModelProperty(value="分账金额")
    private String acctAmount;

    @ApiModelProperty(value="订单编号")
    private String orderId;

    @ApiModelProperty(value="备注")
    private String remark;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}