package com.sunyard.woopay.service.account.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 电子账簿查询
 * @author daoq.c
 * @date 2022-01-10 14:41:04
 */
@Data
@ApiModel(value = "电子账簿查询响应DTO")
public class BookQueryRespDto {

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

    @ApiModelProperty(value="电子账簿可用余额")
    private BigDecimal usableAmt;

    @ApiModelProperty(value="币种")
    private String currency;

    @ApiModelProperty(value="电子账簿状态")
    private String status;

    /**
     * 电子账簿冻结余额
     */
    @ApiModelProperty(value="电子账簿冻结余额")
    private BigDecimal freezeAmt;

    /**
     * 电子账簿冻结余额
     */
    @ApiModelProperty(value="不可提现余额")
    private BigDecimal nonWithdrawAmt;
}
