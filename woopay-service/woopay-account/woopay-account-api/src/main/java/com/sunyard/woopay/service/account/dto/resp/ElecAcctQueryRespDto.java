package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电子账户查询
 * @author daoq.c
 * @date 2021-12-01 14:41:04
 */
@Data
@ApiModel(value = "电子账户查询响应DTO")
public class ElecAcctQueryRespDto {

    @ApiModelProperty(value="通道编号")
    private String galleryId;

    @ApiModelProperty(value="所属源类型")
    private String blngSrcTp;

    @ApiModelProperty(value="所属源编号")
    private String blngSrcId;

    @ApiModelProperty(value="账户号")
    private String acctNo;

    @ApiModelProperty(value="账户名称")
    private String acctName;

    @ApiModelProperty(value="账户类型")
    private String acctType;

    @ApiModelProperty(value="外部通道用户号")
    private String outUserId;

    @ApiModelProperty(value="外部通道电子账户号")
    private String outAcctNo;

    @ApiModelProperty(value="账户金额")
    private BigDecimal totalAmt;

    @ApiModelProperty(value="电子账簿在途余额")
    private BigDecimal pendAmt;

    @ApiModelProperty(value="账户冻结余额")
    private BigDecimal freezeAmt;

    @ApiModelProperty(value="账户可用余额")
    private BigDecimal usableAmt;

    @ApiModelProperty(value="币种")
    private String currency;

    @ApiModelProperty(value="账户生效时间")
    private LocalDateTime effectTime;

    @ApiModelProperty(value="账户失效时间")
    private LocalDateTime invalidTime;

    @ApiModelProperty(value="账户状态")
    private String status;
}
