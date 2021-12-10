package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 电子账簿批量查询
 * @author daoq.c
 * @date 2021-12-01 14:41:04
 */
@Data
@ApiModel(value = "电子账簿批量查询响应DTO")
public class BookBatchQueryRespDto {

    @ApiModelProperty(value="电子账簿集合")
    private List<ElecBookRespDto> elecBookRespDtos;

    @Data
    public static class ElecBookRespDto{

        @ApiModelProperty(value="主体账户号")
        private String acctNo;

        @ApiModelProperty(value="账户名称")
        private String acctName;

        @ApiModelProperty(value="账户类型")
        private String acctType;

        @ApiModelProperty(value="外部通道用户号")
        private String outUserId;

        @ApiModelProperty(value="外部通道电子账户号")
        private String outAcctNo;

        @ApiModelProperty(value="通道编号")
        private String galleryId;

        @ApiModelProperty(value="所属源类型")
        private String blngSrcTp;

        @ApiModelProperty(value="所属源编号")
        private String blngSrcId;

        @ApiModelProperty(value="电子账簿号")
        private String bookNo;

        @ApiModelProperty(value="电子账簿名称")
        private String bookName;

        @ApiModelProperty(value="电子账簿类型")
        private String bookType;

        @ApiModelProperty(value="电子账簿总额")
        private BigDecimal totalAmt;

        @ApiModelProperty(value="电子账簿在途余额")
        private BigDecimal pendAmt;

        @ApiModelProperty(value="电子账簿冻结余额")
        private BigDecimal freezeAmt;

        @ApiModelProperty(value="电子账簿可用余额")
        private BigDecimal usableAmt;

        @ApiModelProperty(value="币种")
        private String currency;

        @ApiModelProperty(value="电子账簿生效时间")
        private LocalDateTime effectTime;

        @ApiModelProperty(value="电子账簿失效时间")
        private LocalDateTime invalidTime;

        @ApiModelProperty(value="电子账簿状态")
        private String status;
    }
}
