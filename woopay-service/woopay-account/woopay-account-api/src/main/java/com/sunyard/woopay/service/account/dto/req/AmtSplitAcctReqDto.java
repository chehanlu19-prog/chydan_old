package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 资金分账
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@ApiModel(value = "资金分账请求DTO")
public class AmtSplitAcctReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="分账指令串")
    private List<SplitInfo> splitInfos;

    @Data
    public static class SplitInfo{

        @ApiModelProperty(value="分账流水号")
        private String splitId;

        @ApiModelProperty(value="交易场景：05-支付分账 06-退款分账")
        private String trxScenes;

        @ApiModelProperty(value="付款电子账簿号")
        private String payBookNo;

        @ApiModelProperty(value="收款电子账簿号")
        private String recvBookNo;

        @ApiModelProperty(value="分账金额")
        private String splitAmount;

        @ApiModelProperty(value="分账描述")
        private String description;
    }

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}