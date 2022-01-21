package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 批量资金记账
 * @author daoq.c
 * @date 2021-11-23 20:41:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "批量资金记账响应DTO")
public class AmtTradeAcctBatchRespDto {

    @ApiModelProperty(value = "资金记账结果, S-成功 F-失败")
    private String result;

    @ApiModelProperty(value = "资金记账结果描述")
    private String resultMsg;

    @ApiModelProperty(value="记账指令串")
    private List<AmtTradeAcctBatchRespDto.TradeInfo> tradeInfos;

    @Data
    public static class TradeInfo{

        @ApiModelProperty(value="所属源类型")
        private String blngSrcTp;

        @ApiModelProperty(value="所属源编号")
        private String blngSrcId;

        @ApiModelProperty(value="通道编号")
        private String galleryId;

        @ApiModelProperty(value="电子账簿类型")
        private String bookType;

        @ApiModelProperty(value="交易场景")
        private String trxScenes;

        @ApiModelProperty(value="订单编号")
        private String orderId;

        @ApiModelProperty(value="记账金额")
        private String acctAmt;

        @ApiModelProperty(value="记账描述")
        private String description;
    }
}
