package com.sunyard.woopay.service.core.dto.req;

import com.sunyard.woopay.common.core.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Description 平台/资方/商户管理端提现
 * @Author : hwx
 * @Date : 2022/05/24 16：18
 * @Version : 1.0
 */
@Data
@ApiModel(value = "平台/资方/商户管理端提现请求业务参数")
public class WithdrawReqDto {

    /**
     * 外部提现订单号
     */
    @MaxLength(64)
    @NotContainChinese
    @NotContainSpecialChar
    @ApiModelProperty(value = "外部提现订单号")
    private String outWithdrawId;

    /**
     * 所属源类型
     */
    @NotNull
    @RangeValues({"P", "M", "F"})
    @ApiModelProperty(value = "所属源类型")
    private String organType;

    /**
     * 所属源编号
     */
    @NotNull
    @MaxLength(64)
    @NotContainChinese
    @NotContainSpecialChar
    @ApiModelProperty(value = "所属源编号")
    private String organId;

    /**
     * 账户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "账户编号")
    private String acctNo;

    /**
     * 账户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "账簿编号")
    private String bookNo;

    /**
     * 账户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "账簿类型")
    private String bookType;

    /**
     * 提现金额
     */
    @NotNull
    @Amount
    @ApiModelProperty(value = "提现金额")
    private String amount;

    /**
     * 银行收款账户编号
     */
    @NotNull
    @MaxLength(64)
    @ApiModelProperty(value = "银行账户绑定编号")
    private String bindLogId;

    /**
     * 操作者编号
     */
    @MaxLength(64)
    @NotContainChinese
    @ApiModelProperty(value = "操作者编号")
    private String operatorId;

    /**
     * 操作者名称
     */
    @MaxLength(32)
    @ApiModelProperty(value = "操作者名称")
    private String operatorName;

    /**
     * 提现方式
     */
    @RangeValues({"0", "1"})
    @ApiModelProperty(value = "提现方式:0-快速到账 1-普通到账")
    private String withdrawType;


    @ApiModelProperty(value = "短信验证码")
    private String smsCode;

    @ApiModelProperty(value = "备注")
    private String remark;

}
