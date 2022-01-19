package com.sunyard.woopay.service.account.dto.resp;

import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 资金分账
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "资金分账响应DTO")
public class AmtSplitAcctRespDto {

    @ApiModelProperty(value="分账指令串")
    private List<SplitInfo> splitInfos;

    @Data
    public static class SplitInfo{

        @ApiModelProperty(value="分账流水号")
        private String splitId;

        @ApiModelProperty(value="交易场景")
        private String trxScenes;

        @ApiModelProperty(value="付款电子账簿号")
        private String payBookNo;

        @ApiModelProperty(value="收款电子账簿号")
        private String recvBookNo;

        @ApiModelProperty(value="分账金额")
        private String splitAmount;

        @ApiModelProperty(value="分账状态：S-成功 F-失败")
        private String splitStatus;

        @ApiModelProperty(value="分账描述")
        private String description;
    }

    /*@ApiModelProperty(value = "分账结果, S-成功 F-失败")
    private String result;

    @ApiModelProperty(value = "分账结果描述")
    private String resultMsg;*/
}
