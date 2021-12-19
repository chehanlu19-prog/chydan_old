package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 资金记账
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "资金记账请求DTO")
public class AmtTradeAcctReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @NotNull
    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @NotNull
    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @NotNull
    @ApiModelProperty(value="电子账簿类型")
    private String bookType;

    @NotNull
    @ApiModelProperty(value="账务类型：01-支付 02-退款 03-分账 04-提现 05-充值")
    private String acctType;

    @ApiModelProperty(value="交易场景")
    private String trxScenes;

    @NotNull
    @ApiModelProperty(value="订单编号")
    private String orderId;

    @NotNull
    @ApiModelProperty(value="记账金额")
    private String acctAmt;

    @ApiModelProperty(value="备注")
    private String remark;

    @ApiModelProperty(value="备用1")
    private String reserve1;

    @ApiModelProperty(value="备用2")
    private String reserve2;

    @ApiModelProperty(value="备用3")
    private String reserve3;

    @ApiModelProperty(value="备用4")
    private Object reserve4;

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}