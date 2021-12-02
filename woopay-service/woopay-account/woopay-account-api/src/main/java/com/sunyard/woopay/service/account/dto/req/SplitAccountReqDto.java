package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.service.account.dto.data.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 开户申请
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "开户申请请求DTO")
public class SplitAccountReqDto implements Serializable,Validate {

    @ApiModelProperty(value="付款电子账簿号")
    private String payElecBookNo;

    @ApiModelProperty(value="收款电子账簿号")
    private String recvElecBookNo;

    @ApiModelProperty(value="分账金额")
    private String acctAmount;

    @ApiModelProperty(value="订单编号")
    private String orderId;

    @ApiModelProperty(value="备注")
    private String remark;

    @Override
    public void validateParam() {
        // TODO 参数校验

    }
}